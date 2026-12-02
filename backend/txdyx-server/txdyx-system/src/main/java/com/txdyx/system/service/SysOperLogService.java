package com.txdyx.system.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.txdyx.common.core.PageResult;
import com.txdyx.system.dto.SysOperLogPageDTO;
import com.txdyx.system.entity.SysOperLog;
import com.txdyx.system.vo.SysOperLogVO;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 系统操作日志 服务
 *
 * @author Alu
 * @date 2026-12-02
 */
public interface SysOperLogService extends IService<SysOperLog> {

    /**
     * 分页查询操作日志（联表补操作人昵称）
     *
     * @param sysOperLogPageDTO 筛选条件
     * @return 日志分页
     */
    PageResult<SysOperLogVO> page(SysOperLogPageDTO sysOperLogPageDTO);

    /**
     * 按当前筛选条件导出 Excel（xlsx 流式下载，单次上限 5 万行）
     *
     * @param sysOperLogPageDTO 筛选条件
     * @param response          响应
     */
    void export(SysOperLogPageDTO sysOperLogPageDTO, HttpServletResponse response);

    /**
     * 查询操作人账号快照（学号），供切面落库时冗余存储
     *
     * @param userId 用户ID
     * @return 学号，查不到返回 null
     */
    String getUsernameSnapshot(Long userId);

    /**
     * 逻辑删除超过 180 天的操作日志（网络安全法：日志留存不少于六个月）
     *
     * @return 清理条数
     */
    Long cleanExpired();
}
