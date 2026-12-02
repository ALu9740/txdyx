package com.txdyx.order.controller;

import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.order.dto.AdminOrderPageDTO;
import com.txdyx.order.dto.OrderCancelDTO;
import com.txdyx.order.service.OrderService;
import com.txdyx.order.vo.AdminOrderVO;
import com.txdyx.order.vo.DashboardStatsVO;
import com.txdyx.order.vo.OrderDetailVO;
import com.txdyx.order.vo.OrderStatsVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单管理 控制器
 *
 * @author Alu
 * @date 2026-10-17
 */
@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * 订单分页
     */
    @GetMapping("/page")
    public Result<PageResult<AdminOrderVO>> page(@Valid AdminOrderPageDTO adminOrderPageDTO) {
        return Result.success(orderService.adminPage(adminOrderPageDTO));
    }

    /**
     * 数据看板统计
     */
    @GetMapping("/stats")
    public Result<OrderStatsVO> stats() {
        return Result.success(orderService.stats());
    }

    /**
     * 数据看板图表统计
     */
    @GetMapping("/stats/dashboard")
    public Result<DashboardStatsVO> dashboardStats() {
        return Result.success(orderService.dashboardStats());
    }

    /**
     * 强制取消
     */
    @OperLog(module = "订单管理", type = OperType.OTHER, desc = "强制取消订单")
    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancel(@PathVariable String orderNo, @Valid @RequestBody OrderCancelDTO orderCancelDTO) {
        if (orderCancelDTO.getReason() == null || orderCancelDTO.getReason().isBlank()) {
            orderCancelDTO.setReason("管理员强制取消");
        }
        orderService.adminCancel(orderNo, orderCancelDTO);
        return Result.success();
    }

    /**
     * 订单详情
     */
    @GetMapping("/{orderNo}/detail")
    public Result<OrderDetailVO> detail(@PathVariable String orderNo) {
        return Result.success(orderService.adminDetail(orderNo));
    }
}