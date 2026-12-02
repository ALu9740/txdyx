package com.txdyx.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.txdyx.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统操作日志（仅B端写操作）
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_oper_log")
public class SysOperLog extends BaseEntity {

    /**
     * 操作人用户ID
     */
    private Long operUserId;

    /**
     * 操作人账号快照（学号）
     */
    private String operUsername;

    /**
     * 操作模块，如 角色管理
     */
    private String module;

    /**
     * 操作类型：0其他 1新增 2修改 3删除 4审核 5状态流转 6权限分配 7导出
     */
    private Integer type;

    /**
     * 操作描述
     */
    private String description;

    /**
     * 请求方式：GET/POST/PUT/DELETE
     */
    private String requestMethod;

    /**
     * 请求URL
     */
    private String requestUrl;

    /**
     * 请求参数（脱敏后JSON）
     */
    private String requestParams;

    /**
     * 执行结果：1成功 0失败
     */
    private Integer status;

    /**
     * 异常信息（失败时记录）
     */
    private String errorMsg;

    /**
     * 接口耗时，毫秒
     */
    private Integer costTime;

    /**
     * 操作IP
     */
    private String ip;
}
