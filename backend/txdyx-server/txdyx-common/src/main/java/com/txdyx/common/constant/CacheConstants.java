package com.txdyx.common.constant;

import java.time.Duration;

/**
 * 缓存 Key 与 TTL 常量
 *
 * @author Alu
 * @date 2026-12-02
 */
public interface CacheConstants {

    String PREFIX = "txdyx:cache:";

    /** 驿站下拉列表 */
    String STATION_OPTIONS = PREFIX + "station:options";

    /** 宿舍四级版本号（areas/tree/path/chain 等数据 key 见各业务拼接） */
    String DORM_VER = PREFIX + "dorm:ver";

    /** 协议发布版版本号（数据 key：PREFIX + "agreement:pub:" + code + ":v" + ver） */
    String AGREEMENT_VER = PREFIX + "agreement:ver";

    /** 最新公告 */
    String NOTICE_LATEST = PREFIX + "notice:latest";

    /** 数据看板统计 */
    String DASHBOARD_STATS = PREFIX + "dashboard:stats";

    /** AI 默认模型配置 */
    String AI_DEFAULT_CONFIG = PREFIX + "ai:default-config";

    /** 鉴权缓存版本号（角色/权限变更时 bump，旧 key 整体失效） */
    String AUTH_VER = PREFIX + "auth:ver";

    /** 字典类 TTL：30 分钟 */
    Duration DICT_TTL = Duration.ofMinutes(30);

    /** 公告 TTL：5 分钟 */
    Duration NOTICE_TTL = Duration.ofMinutes(5);

    /** 看板 TTL：30 秒（接受秒级不一致） */
    Duration DASHBOARD_TTL = Duration.ofSeconds(30);

    /** AI 配置 TTL：5 分钟 */
    Duration AI_TTL = Duration.ofMinutes(5);

    /** 鉴权 TTL：10 分钟（正常变更靠 bump，TTL 兜底） */
    Duration AUTH_TTL = Duration.ofMinutes(10);
}