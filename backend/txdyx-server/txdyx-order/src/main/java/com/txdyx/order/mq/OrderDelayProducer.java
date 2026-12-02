package com.txdyx.order.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 订单延迟消息 生产者
 * 总开关 txdyx.mq.enabled=false 时静默跳过；发送失败仅告警不抛出，
 * 绝不阻塞下单/送达主流程（订单超时由兜底轮询定时任务兜住）
 *
 * @author Alu
 * @date 2026-12-02
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderDelayProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * MQ 总开关：未启用时所有发送降级为空操作
     */
    @Value("${txdyx.mq.enabled:false}")
    private boolean mqEnabled;

    /**
     * 发送"超时未支付自动取消"延迟消息（TTL 15 分钟）
     * 默认交换机直投延迟队列，消息到期后经死信交换机转入消费队列
     *
     * @param orderNo 订单号
     */
    public void sendCancelDelay(String orderNo) {
        if (!mqEnabled) {
            return;
        }
        try {
            rabbitTemplate.convertAndSend("", RabbitMqConfig.DELAY_CANCEL_QUEUE, orderNo);
            log.debug("订单 {} 延迟取消消息已发送", orderNo);
        } catch (Exception e) {
            log.warn("订单 {} 延迟取消消息发送失败，由兜底轮询任务处理: {}", orderNo, e.getMessage());
        }
    }

    /**
     * 发送"送达超时自动完成"延迟消息（TTL 24 小时）
     *
     * @param orderNo 订单号
     */
    public void sendCompleteDelay(String orderNo) {
        if (!mqEnabled) {
            return;
        }
        try {
            rabbitTemplate.convertAndSend("", RabbitMqConfig.DELAY_COMPLETE_QUEUE, orderNo);
            log.debug("订单 {} 延迟完成消息已发送", orderNo);
        } catch (Exception e) {
            log.warn("订单 {} 延迟完成消息发送失败，由兜底轮询任务处理: {}", orderNo, e.getMessage());
        }
    }
}
