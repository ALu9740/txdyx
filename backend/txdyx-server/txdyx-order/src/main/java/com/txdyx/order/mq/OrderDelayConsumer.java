package com.txdyx.order.mq;

import com.rabbitmq.client.Channel;
import com.txdyx.order.entity.Orders;
import com.txdyx.order.enums.OrderStatusEnum;
import com.txdyx.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;

/**
 * 订单延迟消息 消费者（消费死信队列）
 * 手动 ack：成功 basicAck；异常 basicNack 且不重回队列（防死循环），
 * 异常消息由兜底轮询定时任务补偿
 *
 * @author Alu
 * @date 2026-12-02
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "txdyx.mq.enabled", havingValue = "true")
public class OrderDelayConsumer {

    private final OrderService orderService;
    private final TransactionTemplate transactionTemplate;

    /**
     * 超时未支付自动取消（15 分钟死信到达）
     * cancelExpiredByNo 条件更新幂等：rows=0 说明订单已支付/已取消，直接确认
     */
    @RabbitListener(queues = RabbitMqConfig.CANCEL_DEAD_QUEUE)
    public void onCancelTimeout(String orderNo, Message message, Channel channel) throws IOException {
        long tag = message.getMessageProperties().getDeliveryTag();
        try {
            boolean cancelled = orderService.cancelExpiredByNo(orderNo);
            if (cancelled) {
                log.info("订单 {} 超时未支付，MQ 自动取消", orderNo);
            } else {
                log.info("订单 {} 状态已流转（已支付/已取消），跳过自动取消", orderNo);
            }
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("订单 {} MQ 自动取消消费失败: {}", orderNo, e.getMessage());
            // requeue=false：不重回队列防死循环，靠兜底轮询补偿
            channel.basicNack(tag, false, false);
        }
    }

    /**
     * 送达超时自动完成（24 小时死信到达）
     * 复用定时任务同款结算逻辑 settleCompletePublic（内部条件更新幂等）
     */
    @RabbitListener(queues = RabbitMqConfig.COMPLETE_DEAD_QUEUE)
    public void onCompleteTimeout(String orderNo, Message message, Channel channel) throws IOException {
        long tag = message.getMessageProperties().getDeliveryTag();
        try {
            Orders order = orderService.getByOrderNo(orderNo);
            if (order == null) {
                log.warn("订单 {} 不存在，跳过 MQ 自动完成", orderNo);
                channel.basicAck(tag, false);
                return;
            }
            if (!OrderStatusEnum.DELIVERED.getCode().equals(order.getStatus())) {
                // 已被发单人确认/管理员取消等，幂等跳过
                log.info("订单 {} 状态已流转（非送达待确认），跳过自动完成", orderNo);
                channel.basicAck(tag, false);
                return;
            }
            // 逐单独立事务，与 OrderTimeoutTask.autoComplete 同款调用方式
            transactionTemplate.executeWithoutResult(tx -> orderService.settleCompletePublic(order));
            log.info("订单 {} 送达超时，MQ 自动完成", orderNo);
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("订单 {} MQ 自动完成消费失败: {}", orderNo, e.getMessage());
            // requeue=false：不重回队列防死循环，靠兜底轮询补偿
            channel.basicNack(tag, false, false);
        }
    }
}
