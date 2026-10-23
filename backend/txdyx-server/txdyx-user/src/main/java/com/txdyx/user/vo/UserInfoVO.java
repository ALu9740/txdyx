package com.txdyx.user.vo;

import com.txdyx.dict.vo.DormChainVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户信息 VO
 *
 * @author Alu
 * @date 2026-10-11
 */
@Data
public class UserInfoVO {
    /**
     * 主键ID
     */
    private Long id;
    /**
     * 学号
     */
    private String studentNo;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 头像URL
     */
    private String avatarUrl;
    /**
     * 性别
     */
    private Integer gender;
    /**
     * 宿舍房间ID
     */
    private Long dormRoomId;
    /**
     * 订单数量
     */
    private Integer orderCount;
    /**
     * 状态
     */
    private Integer status;

    /**
     * 宿舍完整路径，如：八区 九栋 1层 101
     */
    private String dormPath;

    /**
     * 宿舍层级链（1区/2楼栋/3楼层/4房间），下单页回填四级选择用
     */
    private List<DormChainVO> dormChain;
}
