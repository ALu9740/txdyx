package com.txdyx.system.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统操作日志 VO
 *
 * @author Alu
 * @date 2026-12-02
 */
@Data
public class SysOperLogVO implements Serializable {

    private Long id;

    /**
     * 操作人用户ID
     */
    private Long operUserId;

    /**
     * 操作人账号（学号）
     */
    private String operUsername;

    /**
     * 操作人昵称（联表user）
     */
    private String nickname;

    /**
     * 操作模块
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
     * 请求方式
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
     * 异常信息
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

    /**
     * 操作时间
     */
    private LocalDateTime createdAt;
}
