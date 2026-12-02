package com.txdyx.order.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 订单延迟队列配置（TTL + 死信队列）
 * 两个独立延迟场景，各自独立队列避免队头阻塞：
 *   1. 订单超时未支付 15 分钟自动取消：order.delay.cancel.queue（TTL 15 分钟）
 *   2. 订单送达后 24 小时未确认自动完成：order.delay.complete.queue（TTL 24 小时）
 * 延迟队列消息到期后经死信交换机 order.dead.exchange 转入对应死信消费队列
 *
 * @author Alu
 * @date 2026-12-02
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "txdyx.mq.enabled", havingValue = "true")
public class RabbitMqConfig {

    /**
     * 死信交换机（direct，两个延迟场景共用）
     */
    public static final String DEAD_EXCHANGE = "order.dead.exchange";

    /**
     * 取消场景：延迟队列（TTL 到期死信投递）
     */
    public static final String DELAY_CANCEL_QUEUE = "order.delay.cancel.queue";

    /**
     * 取消场景：死信消费队列
     */
    public static final String CANCEL_DEAD_QUEUE = "order.cancel.dead.queue";

    /**
     * 取消场景：死信路由键
     */
    public static final String CANCEL_DEAD_ROUTING_KEY = "order.cancel.dead";

    /**
     * 完成场景：延迟队列
     */
    public static final String DELAY_COMPLETE_QUEUE = "order.delay.complete.queue";

    /**
     * 完成场景：死信消费队列
     */
    public static final String COMPLETE_DEAD_QUEUE = "order.complete.dead.queue";

    /**
     * 完成场景：死信路由键
     */
    public static final String COMPLETE_DEAD_ROUTING_KEY = "order.complete.dead";

    /**
     * 取消延迟 TTL（毫秒）：15 分钟，与 OrderServiceImpl.UNPAID_TIMEOUT_MINUTES 一致
     */
    private static final int CANCEL_TTL_MS = 15 * 60 * 1000;

    /**
     * 完成延迟 TTL（毫秒）：24 小时，与 OrderServiceImpl.CONFIRM_TIMEOUT_HOURS 一致
     */
    private static final int COMPLETE_TTL_MS = 24 * 60 * 60 * 1000;

    /**
     * 死信交换机：消息到期后按路由键转入对应消费队列
     */
    @Bean
    public DirectExchange orderDeadExchange() {
        return new DirectExchange(DEAD_EXCHANGE, true, false);
    }

    /**
     * 取消：延迟队列，TTL 15 分钟 + 死信指向 order.cancel.dead
     */
    @Bean
    public Queue orderDelayCancelQueue() {
        return QueueBuilder.durable(DELAY_CANCEL_QUEUE)
                .ttl(CANCEL_TTL_MS)
                .deadLetterExchange(DEAD_EXCHANGE)
                .deadLetterRoutingKey(CANCEL_DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 取消：死信消费队列
     */
    @Bean
    public Queue orderCancelDeadQueue() {
        return QueueBuilder.durable(CANCEL_DEAD_QUEUE).build();
    }

    /**
     * 取消：死信交换机与消费队列绑定
     */
    @Bean
    public Binding orderCancelDeadBinding() {
        return BindingBuilder.bind(orderCancelDeadQueue())
                .to(orderDeadExchange())
                .with(CANCEL_DEAD_ROUTING_KEY);
    }

    /**
     * 完成：延迟队列，TTL 24 小时 + 死信指向 order.complete.dead
     */
    @Bean
    public Queue orderDelayCompleteQueue() {
        return QueueBuilder.durable(DELAY_COMPLETE_QUEUE)
                .ttl(COMPLETE_TTL_MS)
                .deadLetterExchange(DEAD_EXCHANGE)
                .deadLetterRoutingKey(COMPLETE_DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 完成：死信消费队列
     */
    @Bean
    public Queue orderCompleteDeadQueue() {
        return QueueBuilder.durable(COMPLETE_DEAD_QUEUE).build();
    }

    /**
     * 完成：死信交换机与消费队列绑定
     */
    @Bean
    public Binding orderCompleteDeadBinding() {
        return BindingBuilder.bind(orderCompleteDeadQueue())
                .to(orderDeadExchange())
                .with(COMPLETE_DEAD_ROUTING_KEY);
    }

    /**
     * 消息体 JSON 序列化（生产端 RabbitTemplate 与消费端监听容器共用）
     */
    @Bean
    public MessageConverter orderJacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * 生产者确认回调：仅记日志，失败由兜底轮询任务补偿
     */
    @Bean
    public RabbitTemplateCustomizer orderRabbitTemplateCustomizer() {
        return template -> {
            // publisher-confirm：broker 未确认时告警
            template.setConfirmCallback((correlationData, ack, cause) -> {
                if (!Boolean.TRUE.equals(ack)) {
                    log.warn("MQ 消息 broker 未确认: correlationData={}, cause={}", correlationData, cause);
                }
            });
            // publisher-return：消息无法路由到队列时告警
            template.setReturnsCallback(returned ->
                    log.warn("MQ 消息路由失败: exchange={}, routingKey={}, replyText={}",
                            returned.getExchange(), returned.getRoutingKey(), returned.getReplyText()));
        };
    }
}
