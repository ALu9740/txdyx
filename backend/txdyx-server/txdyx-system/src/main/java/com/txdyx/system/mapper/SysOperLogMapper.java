package com.txdyx.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.txdyx.system.dto.SysOperLogPageDTO;
import com.txdyx.system.entity.SysOperLog;
import com.txdyx.system.vo.SysOperLogVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 系统操作日志 Mapper
 *
 * @author Alu
 * @date 2026-12-02
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {

    /**
     * 联表分页查询操作日志（关联 user 表补昵称）
     *
     * @param page  分页参数
     * @param query 筛选条件
     * @return 日志分页
     */
    IPage<SysOperLogVO> selectOperLogPage(Page<SysOperLogVO> page, @Param("query") SysOperLogPageDTO query);

    /**
     * 查询用户账号快照（学号），跨模块查 user 表统一走 XML
     *
     * @param userId 用户ID
     * @return 学号，不存在返回 null
     */
    String selectUsernameById(@Param("userId") Long userId);
}
