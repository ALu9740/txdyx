package com.txdyx.order.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建订单 DTO
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class OrderCreateDTO {

    @NotNull(message = "取件驿站不能为空")
    private Long stationId;

    @NotBlank(message = "快递取件码不能为空")
    @Size(max = 64, message = "取件码不能超过 64 字")
    private String pickupCode;

    /**
     * 快递描述（大小/类型），选填
     */
    @Size(max = 512, message = "快递描述不能超过 512 字")
    private String expressDesc;

    @NotNull(message = "收货宿舍不能为空")
    private Long dormRoomId;

    @NotNull(message = "赏金金额不能为空")
    @DecimalMin(value = "0.01", message = "赏金金额必须在 0.01 ~ 100.00 元之间")
    @DecimalMax(value = "100.00", message = "赏金金额必须在 0.01 ~ 100.00 元之间")
    private BigDecimal bounty;

    /**
     * 期望送达时间
     */
    @NotNull(message = "期望送达时间不能为空")
    @Future(message = "期望送达时间必须晚于当前时间")
    private LocalDateTime expectTime;
}