package com.txdyx.dict.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 宿舍房间保存 DTO
 *
 * @author Alu
 * @date 2026-10-16
 */
@Data
public class DormRoomDTO {

    @NotNull(message = "所属楼层不能为空")
    private Long floorId;

    @NotBlank(message = "宿舍号不能为空")
    @Size(max = 32, message = "宿舍号不能超过 32 字")
    private String roomNum;
}