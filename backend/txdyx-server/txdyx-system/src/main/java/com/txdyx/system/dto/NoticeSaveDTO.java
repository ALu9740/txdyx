package com.txdyx.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 公告 新建/编辑 DTO
 *
 * @author Alu
 * @date 2026-11-17
 */
@Data
public class NoticeSaveDTO {

    /**
     * 编辑时必传，新建不传
     */
    private Long id;

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 128, message = "标题最长 128 字")
    private String title;

    @NotNull(message = "公告类型不能为空")
    private Integer type;

    @NotBlank(message = "公告正文不能为空")
    private String content;
}