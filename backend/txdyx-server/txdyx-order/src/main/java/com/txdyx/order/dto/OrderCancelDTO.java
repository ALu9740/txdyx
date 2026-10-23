package com.txdyx.order.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 取消订单 DTO（用户取消选填原因，管理员强制取消必填）
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class OrderCancelDTO {

    @Size(max = 256, message = "取消原因不能超过 256 字")
    private String reason;
}