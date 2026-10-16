package com.txdyx.rider.controller;

import com.txdyx.common.core.Result;
import com.txdyx.rider.dto.RiderApplyDTO;
import com.txdyx.rider.service.RiderService;
import com.txdyx.rider.vo.RiderInfoVO;
import com.txdyx.rider.vo.RiderUploadVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 骑手 控制器
 *
 * @author Alu
 * @date 2026-10-16
 */
@RestController
@RequestMapping("/api/rider")
@RequiredArgsConstructor
public class RiderController {

    private final RiderService riderService;

    /**
     * 提交骑手申请
     *
     * @param riderApplyDTO 申请材料
     * @return 提交结果
     */
    @PostMapping("/apply")
    public Result<Void> apply(@Valid @RequestBody RiderApplyDTO riderApplyDTO) {
        riderService.apply(riderApplyDTO);
        return Result.success();
    }

    /**
     * 我的骑手状态（未申请过返回 null）
     *
     * @return 骑手信息
     */
    @GetMapping("/me")
    public Result<RiderInfoVO> myRiderInfo() {
        return Result.success(riderService.myRiderInfo());
    }

    /**
     * 上传学生证照片
     *
     * @param file 图片文件
     * @return objectName + 预览URL
     */
    @PostMapping("/idcard/upload")
    public Result<RiderUploadVO> uploadIdCardPhoto(@RequestParam("file") MultipartFile file) {
        return Result.success(riderService.uploadIdCardPhoto(file));
    }
}