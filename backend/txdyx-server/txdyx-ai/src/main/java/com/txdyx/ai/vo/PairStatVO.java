package com.txdyx.ai.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 风控扫描统计行 VO （宿舍计数 / 取消统计 / 成对统计复用）
 *
 * @author Alu
 * @date 2026-11-04
 */
@Data
public class PairStatVO {

    /**
     * BATCH_REGISTER: 宿舍房间ID
     */
    private Long roomId;

    /**
     * BATCH_REGISTER: 宿舍路径 / 其它: 主体用户ID
     */
    private Long userId;

    /**
     * BATCH_REGISTER: 该宿舍首个新注册用户ID
     */
    private Long firstUserId;

    /**
     * 主体学号
     */
    private String studentNo;

    /**
     * 主体昵称
     */
    private String nickname;

    /**
     * 成对场景：骑手用户ID
     */
    private Long riderId;

    /**
     * 骑手用户学号
     */
    private String riderStudentNo;

    /**
     * 骑手用户昵称
     */
    private String riderNickname;

    /**
     * 总单量 / 完成对数
     */
    private Integer cnt;

    /**
     * HIGH_CANCEL: 发单总数
     */
    private Integer total;

    /**
     * HIGH_CANCEL: 取消数
     */
    private Integer cancelled;

    /**
     * 完成订单总赏金
     */
    private BigDecimal totalAmount;

    /**
     * BATCH_REGISTER: 宿舍路径
     */
    private String dormPath;
}