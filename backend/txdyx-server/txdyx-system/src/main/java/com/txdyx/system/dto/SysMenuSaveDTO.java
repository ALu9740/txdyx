package com.txdyx.system.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 系统菜单/权限 保存 DTO
 *
 * @author Alu
 * @date 2026-10-10
 */
@Data
public class SysMenuSaveDTO {
    private Long id;

    @NotNull(message = "父菜单ID不能为空")
    private Long parentId = 0L;

    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 64, message = "菜单名称最多64个字符")
    private String menuName;

    @Size(max = 255, message = "前端路由路径最多255个字符")
    private String menuPath;

    @Size(max = 128, message = "权限标识最多128个字符")
    private String permsCode;

    @NotNull(message = "类型不能为空")
    @Min(value = 1, message = "类型必须大于等于 1")
    @Max(value = 2, message = "类型必须小于等于 2")
    private Integer menuType;

    @Size(max = 128, message = "菜单图标最多128个字符")
    private String icon;

    private Integer sortOrder = 0;

    @NotNull(message = "是否可见不能为空")
    @Min(value = 0, message = "是否可见必须大于等于 0")
    @Max(value = 1, message = "是否可见必须小于等于 1")
    private Integer visibility;

    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态必须大于等于 0")
    @Max(value = 1, message = "状态必须小于等于 1")
    private Integer status;
}
