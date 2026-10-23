package com.txdyx.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据看板图表统计 VO
 *
 * @author Alu
 * @date 2026-10-17
 */
@Data
public class DashboardStatsVO {

    /**
     * 近 7 日订单趋势
     */
    private List<TrendItem> trend = new ArrayList<>();

    /**
     * 订单状态分布（全量非删除订单）
     */
    private List<StatusCount> statusDistribution = new ArrayList<>();

    /**
     * 驿站单量 TOP5
     */
    private List<StationCount> stationRank = new ArrayList<>();

    /**
     * 骑手完成排行 TOP5
     */
    private List<RiderCount> riderRank = new ArrayList<>();

    @Data
    public static class TrendItem {
        /**
         * 日期（MM-dd）
         */
        private String date;
        /**
         * 当日新增订单数
         */
        private Long created;
        /**
         * 当日完成订单数
         */
        private Long completed;
        /**
         * 当日完成成交额
         */
        private BigDecimal amount;
    }

    @Data
    public static class StatusCount {
        private Integer status;
        private String statusName;
        private Long count;
    }

    @Data
    public static class StationCount {
        private String stationName;
        private Long count;
    }

    @Data
    public static class RiderCount {
        private String nickname;
        private Long count;
    }
}