package com.txdyx.system.task;

import com.txdyx.system.service.SysOperLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 操作日志定时清理：每天凌晨 3 点逻辑删除超期记录
 * 留底策略：网络安全法要求网络日志留存不少于六个月，超期记录打 is_deleted 标记下线
 *
 * @author Alu
 * @date 2026-12-02
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperLogCleanTask {

    private final SysOperLogService sysOperLogService;

    /**
     * 每天凌晨 3 点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanExpired() {
        Long cleaned = sysOperLogService.cleanExpired();
        log.info("[定时任务] 操作日志留底清理完成，本次逻辑删除 {} 条", cleaned);
    }
}
