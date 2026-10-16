package com.txdyx.user.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 个人信息更新 DTO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class ProfileUpdateDTO {

    @Size(min = 1,max = 64,message = "昵称长度必须在1-64位之间")
    private String nickname;

    @Min(value = 0, message = "性别不能小于0")
    @Max(value = 2, message = "性别不能大于2")
    private Integer gender;

    private Long dormRoomId;
}
