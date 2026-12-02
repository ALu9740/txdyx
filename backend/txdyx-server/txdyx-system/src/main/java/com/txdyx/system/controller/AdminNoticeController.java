package com.txdyx.system.controller;

import com.txdyx.common.annotation.OperLog;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.core.Result;
import com.txdyx.common.enums.OperType;
import com.txdyx.system.dto.AdminNoticePageDTO;
import com.txdyx.system.dto.NoticeSaveDTO;
import com.txdyx.system.service.NoticeService;
import com.txdyx.system.vo.AdminNoticeVO;
import com.txdyx.system.vo.NoticeDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * B 端公告管理 控制器
 *
 * @author Alu
 * @date 2026-11-16
 */
@RestController
@RequestMapping("/api/admin/notice")
@RequiredArgsConstructor
public class AdminNoticeController {

    private final NoticeService noticeService;

    /**
     * 管理分页
     */
    @GetMapping("/page")
    public Result<PageResult<AdminNoticeVO>> page(@Valid AdminNoticePageDTO adminNoticePageDTO) {
        return Result.success(noticeService.adminPage(adminNoticePageDTO));
    }

    /**
     * 管理详情
     */
    @GetMapping("/{id}")
    public Result<NoticeDetailVO> adminDetail(@PathVariable Long id) {
        return Result.success(noticeService.adminDetail(id));
    }

    /**
     * 新建草稿
     */
    @OperLog(module = "公告管理", type = OperType.CREATE, desc = "新建公告草稿")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody NoticeSaveDTO noticeSaveDTO) {
        noticeService.save(noticeSaveDTO);
        return Result.success();
    }

    /**
     * 编辑（仅草稿）
     */
    @OperLog(module = "公告管理", type = OperType.UPDATE, desc = "编辑公告")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody NoticeSaveDTO noticeSaveDTO) {
        noticeSaveDTO.setId(id);
        noticeService.update(noticeSaveDTO);
        return Result.success();
    }

    /**
     * 发布（已发布幂等；已下线可重新发布）
     */
    @OperLog(module = "公告管理", type = OperType.STATUS, desc = "发布公告")
    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        noticeService.publish(id);
        return Result.success();
    }

    /**
     * 下线
     */
    @OperLog(module = "公告管理", type = OperType.STATUS, desc = "下线公告")
    @PutMapping("/{id}/offline")
    public Result<Void> offline(@PathVariable Long id) {
        noticeService.offline(id);
        return Result.success();
    }

    /**
     * 置顶开关
     */
    @OperLog(module = "公告管理", type = OperType.STATUS, desc = "切换公告置顶")
    @PutMapping("/{id}/top")
    public Result<Void> toggleTop(@PathVariable Long id, @RequestParam Boolean top) {
        noticeService.toggleTop(id, top);
        return Result.success();
    }

    /**
     * 删除（仅草稿）
     */
    @OperLog(module = "公告管理", type = OperType.DELETE, desc = "删除公告")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success();
    }
}