package com.txdyx.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员头像封禁 DTO
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
public class AvatarBanDTO {
    @NotNull(message = "userId 不能为空")
    private Long userId;

    @NotBlank(message = "封禁原因不能为空")
    @Size(max = 255, message = "封禁原因过长")
    private String reason;
}
