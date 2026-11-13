package com.txdyx.ai.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 风控告警类型 枚举
 *
 * @author Alu
 * @date 2026-11-04
 */
@Getter
@AllArgsConstructor
public enum RiskTypeEnum {

    /**
     *  同一宿舍短时间内注册大量账号
     */
    BATCH_REGISTER("批量注册"),
    /**
     *  发单人短时间内高频取消订单
     */
    HIGH_CANCEL("高频取消"),
    /**
     *  同一发单人与同一骑手高频互完成订单
     */
    FAKE_ORDER("互接刷单"),
    /**
     *  两个用户双向互完成订单且金额接近，形成资金闭环
     */
    WALLET_LOOP("资金闭环"),
    ;

    private final String text;

    public static RiskTypeEnum of(String name) {
        for (RiskTypeEnum type : values()) {
            if (type.name().equals(name)) {
                return type;
            }
        }
        return null;
    }
}