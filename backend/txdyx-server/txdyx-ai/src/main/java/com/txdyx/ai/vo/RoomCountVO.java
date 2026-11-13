package com.txdyx.ai.vo;

import lombok.Data;

/**
 * 宿舍统计 VO
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class RoomCountVO {

    /**
     * 宿舍房间ID（XML 中 SELECT 了该列，补齐对齐）
     */
    private Long roomId;

    /**
     * 该宿舍首个新注册用户ID（告警主体）
     */
    private Long firstUserId;

    /**
     * 宿舍路径
     */
    private String dormPath;

    /**
     * 新注册账号数
     */
    private Integer cnt;

}
