package com.txdyx.order.task;

import com.txdyx.order.entity.Orders;
import com.txdyx.order.enums.OrderStatusEnum;
import com.txdyx.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * 订单超时处理 定时任务
 * V1 用 @Scheduled 轮询；RabbitMQ 就绪后可替换为 TTL+死信队列精确定时
 *
 * @author Alu
 * @date 2026-10-17
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutTask {

    private final OrderService orderService;
    private final TransactionTemplate transactionTemplate;

    /**
     * 每 60 秒：超时未支付订单批量取消
     */
    @Scheduled(fixedDelay = 60_000)
    public void cancelUnpaid() {
        int count = orderService.cancelTimeoutUnpaid();
        if (count > 0) {
            log.info("超时未支付自动取消 {} 单", count);
        }
    }

    /**
     * 每 5 分钟：送达超 24 小时未确认的订单自动完成（逐单独立事务）
     */
    @Scheduled(fixedDelay = 300_000)
    public void autoComplete() {
        List<Orders> expired = orderService.findTimeoutDelivered();
        for (Orders order : expired) {
            try {
                transactionTemplate.executeWithoutResult(tx ->
                        orderService.settleCompletePublic(order));
                log.info("订单 {} 送达超时自动完成", order.getOrderNo());
            } catch (Exception e) {
                log.warn("订单 {} 自动完成失败: {}", order.getOrderNo(), e.getMessage());
            }
        }
    }
}