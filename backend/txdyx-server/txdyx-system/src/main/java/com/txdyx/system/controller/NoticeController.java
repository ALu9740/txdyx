package com.txdyx.system.controller;

import com.txdyx.common.core.Result;
import com.txdyx.system.service.NoticeService;
import com.txdyx.system.vo.NoticeDetailVO;
import com.txdyx.system.vo.NoticeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * C 端公告 控制器（免登录）
 *
 * @author Alu
 * @date 2026-11-16
 */
@RestController
@RequestMapping("/api/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    /**
     * 最新一条已发布公告（首页播报条），无则 data 为 null
     */
    @GetMapping("/latest")
    public Result<NoticeVO> latest() {
        return Result.success(noticeService.latest());
    }

    /**
     * 公告分页（仅已发布；type 可选：1系统公告 2版本更新 3活动 0其他）
     */
    @GetMapping("/page")
    public Result<List<NoticeVO>> page(@RequestParam(defaultValue = "1") Long pageNum,
                                       @RequestParam(defaultValue = "10") Long pageSize,
                                       @RequestParam(required = false) Integer type) {
        return Result.success(noticeService.page(pageNum, pageSize, type));
    }

    /**
     * 公告详情（仅已发布可见）
     */
    @GetMapping("/{id}")
    public Result<NoticeDetailVO> detail(@PathVariable Long id) {
        return Result.success(noticeService.detail(id));
    }
}