package com.txdyx.ai.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.ai.vo.DormOptionVO;
import com.txdyx.ai.vo.OrderBriefVO;
import com.txdyx.ai.vo.PairStatVO;
import com.txdyx.ai.vo.RiskAlertVO;
import com.txdyx.ai.vo.RoomCountVO;
import com.txdyx.ai.vo.StationBriefVO;
import com.txdyx.ai.vo.UserBriefVO;
import com.txdyx.ai.vo.ManualTicketVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI 支持 Mapper
 *
 * @author Alu
 * @date 2026-11-04
 */
@Mapper
public interface AiSupportMapper {

    /**
     * 全部启用中的驿站（发单助手候选）
     *
     * @return 驿站选项列表
     */
    List<StationBriefVO> selectStationOptions();

    /**
     * 全量宿舍四级选项（发单助手对齐用，校园数据量为百级）
     *
     * @return 宿舍选项列表
     */
    List<DormOptionVO> selectDormOptions();

    /**
     * 用户简要信息 + 宿舍路径（客服上下文）
     *
     * @param userId 用户ID
     * @return 用户简要信息
     */
    UserBriefVO selectUserBrief(@Param("userId") Long userId);

    /**
     * 用户最近订单（客服上下文）
     *
     * @param userId 用户ID
     * @param limit 最近订单数量
     * @return 用户最近订单列表
     */
    List<OrderBriefVO> selectUserRecentOrders(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 同宿舍 N 天内注册账号数 >= minCount 的宿舍（批量注册检测）
     *
     * @param days 天数
     * @param minCount 最小账号数
     * @return 批量注册宿舍列表
     */
    List<RoomCountVO> selectBatchRegisterRooms(@Param("days") Integer days, @Param("minCount") Integer minCount);

    /**
     * 近 N 天 发单取消统计（高频取消检测：HAVING 中判定阈值）
     *
     * @param days 天数
     * @return 发单取消统计列表
     */
    List<PairStatVO> selectCancelStats(@Param("days") Integer days);

    /**
     * 近 N 天 完成订单按（发单人,骑手）分组统计（刷单/资金闭环检测）
     *
     * @param days 天数
     * @return 完成订单分组统计列表
     */
    List<PairStatVO> selectCompletePairs(@Param("days") Integer days);

    /**
     * 告警分页（JOIN 用户取学号昵称）
     *
     * @param page 分页参数
     * @param riskType 告警类型
     * @param status 告警状态
     * @return 分页结果集
     */
    IPage<RiskAlertVO> selectRiskPage(Page<RiskAlertVO> page, @Param("riskType") String riskType, @Param("status") Integer status);

    /**
     * 工单分页（JOIN 用户取昵称学号 + JOIN 处理人，待介入优先）
     *
     * @param keyword 用户昵称/学号 模糊查询，可选
     * @param handler 处理人昵称/学号 模糊查询，可选
     */
    IPage<ManualTicketVO> selectTicketPage(Page<ManualTicketVO> page, @Param("status") Integer status, @Param("keyword") String keyword, @Param("handler") String handler);
}