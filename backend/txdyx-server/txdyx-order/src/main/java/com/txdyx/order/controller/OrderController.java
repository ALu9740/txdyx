package com.txdyx.order.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.order.dto.MyOrderPageDTO;
import com.txdyx.order.dto.OrderCancelDTO;
import com.txdyx.order.dto.OrderCreateDTO;
import com.txdyx.order.dto.OrderPhotoDTO;
import com.txdyx.order.service.OrderService;
import com.txdyx.order.vo.MyOrderVO;
import com.txdyx.order.vo.OrderDetailVO;
import com.txdyx.order.vo.OrderPoolVO;
import com.txdyx.order.vo.OrderUploadVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 订单 控制器
 *
 * @author Alu
 * @date 2026-10-17
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping
    public Result<Map<String, String>> create(@Valid @RequestBody OrderCreateDTO orderCreateDTO) {
        String orderNo = orderService.create(orderCreateDTO);
        return Result.success(Map.of("orderNo", orderNo));
    }

    /**
     * 支付订单
     */
    @PostMapping("/{orderNo}/pay")
    public Result<Void> pay(@PathVariable String orderNo) {
        orderService.pay(orderNo);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @PutMapping("/{orderNo}/cancel")
    public Result<Void> cancel(@PathVariable String orderNo, @RequestBody(required = false) OrderCancelDTO orderCancelDTO) {
        orderService.cancel(orderNo, orderCancelDTO != null ? orderCancelDTO : new OrderCancelDTO());
        return Result.success();
    }

    /**
     * 接单大厅
     */
    @GetMapping("/pool")
    public Result<PageResult<OrderPoolVO>> pool(@Valid MyOrderPageDTO myOrderPageDTO) {
        return Result.success(orderService.pool(myOrderPageDTO));
    }

    /**
     * 骑手接单
     */
    @PutMapping("/{orderNo}/accept")
    public Result<Void> accept(@PathVariable String orderNo) {
        orderService.accept(orderNo);
        return Result.success();
    }

    /**
     * 骑手放弃接单
     */
    @PutMapping("/{orderNo}/abandon")
    public Result<Void> abandon(@PathVariable String orderNo) {
        orderService.abandon(orderNo);
        return Result.success();
    }

    /**
     * 上传取件照
     */
    @PutMapping("/{orderNo}/pickup")
    public Result<Void> pickup(@PathVariable String orderNo, @Valid @RequestBody OrderPhotoDTO orderPhotoDTO) {
        orderService.pickup(orderNo, orderPhotoDTO);
        return Result.success();
    }

    /**
     * 上传送达照
     */
    @PutMapping("/{orderNo}/deliver")
    public Result<Void> deliver(@PathVariable String orderNo, @Valid @RequestBody OrderPhotoDTO orderPhotoDTO) {
        orderService.deliver(orderNo, orderPhotoDTO);
        return Result.success();
    }

    /**
     * 确认完成
     */
    @PutMapping("/{orderNo}/confirm")
    public Result<Void> confirm(@PathVariable String orderNo) {
        orderService.confirm(orderNo);
        return Result.success();
    }

    /**
     * 我的订单
     */
    @GetMapping("/my")
    public Result<PageResult<MyOrderVO>> myOrders(@Valid MyOrderPageDTO myOrderPageDTO) {
        return Result.success(orderService.myOrders(myOrderPageDTO));
    }

    /**
     * 我的接单
     */
    @GetMapping("/rider")
    public Result<PageResult<MyOrderVO>> riderOrders(@Valid MyOrderPageDTO myOrderPageDTO) {
        return Result.success(orderService.riderOrders(myOrderPageDTO));
    }

    /**
     * 订单详情
     */
    @GetMapping("/{orderNo}")
    public Result<OrderDetailVO> detail(@PathVariable String orderNo) {
        return Result.success(orderService.detail(orderNo));
    }

    /**
     * 订单照片上传（MinIO）
     */
    @PostMapping("/photo/upload")
    public Result<OrderUploadVO> uploadPhoto(@RequestParam("file") MultipartFile file) {
        return Result.success(orderService.uploadPhoto(file));
    }
}