package com.txdyx.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.BigExcelWriter;
import cn.hutool.poi.excel.ExcelUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.txdyx.common.core.PageResult;
import com.txdyx.common.enums.OperType;
import com.txdyx.common.exception.BusinessException;
import com.txdyx.system.dto.SysOperLogPageDTO;
import com.txdyx.system.entity.SysOperLog;
import com.txdyx.system.enums.SystemErrorCode;
import com.txdyx.system.mapper.SysOperLogMapper;
import com.txdyx.system.service.SysOperLogService;
import com.txdyx.system.vo.SysOperLogVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统操作日志 服务实现
 *
 * @author Alu
 * @date 2026-12-02
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements SysOperLogService {

    /**
     * 日志留底天数：网络安全法要求网络日志留存不少于六个月
     */
    private static final int RETENTION_DAYS = 180;

    /**
     * 单次导出上限
     */
    private static final long EXPORT_LIMIT = 50000L;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysOperLogMapper sysOperLogMapper;

    @Override
    public PageResult<SysOperLogVO> page(SysOperLogPageDTO sysOperLogPageDTO) {
        Page<SysOperLogVO> sysOperLogPage = new Page<>(sysOperLogPageDTO.getPageNum(), sysOperLogPageDTO.getPageSize());
        IPage<SysOperLogVO> result = sysOperLogMapper.selectOperLogPage(sysOperLogPage, sysOperLogPageDTO);
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public void export(SysOperLogPageDTO sysOperLogPageDTO, HttpServletResponse response) {
        // 先查总数，超上限直接拒绝
        Page<SysOperLogVO> countPage = new Page<>(1, 1);
        Long total = sysOperLogMapper.selectOperLogPage(countPage, sysOperLogPageDTO).getTotal();
        if (total != null && total > EXPORT_LIMIT) {
            throw new BusinessException(SystemErrorCode.OPER_LOG_EXPORT_LIMIT);
        }
        // 一次性拉取全量（不触发 count 查询）
        Page<SysOperLogVO> exportPage = new Page<>(1, Math.toIntExact(Math.max(total == null ? 1 : total, 1)), false);
        List<SysOperLogVO> records = sysOperLogMapper.selectOperLogPage(exportPage, sysOperLogPageDTO).getRecords();

        BigExcelWriter writer = ExcelUtil.getBigWriter();
        try {
            List<Map<String, Object>> rows = new ArrayList<>(records.size());
            for (SysOperLogVO record : records) {
                rows.add(buildRow(record));
            }
            writer.write(rows, true);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            String fileName = URLEncoder.encode("操作日志-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")),
                    StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
            writer.flush(response.getOutputStream(), true);
        } catch (IOException e) {
            log.error("操作日志导出失败", e);
            throw new BusinessException("操作日志导出失败，请稍后重试");
        } finally {
            writer.close();
        }
    }

    @Override
    public String getUsernameSnapshot(Long userId) {
        if (userId == null) {
            return null;
        }
        return sysOperLogMapper.selectUsernameById(userId);
    }

    @Override
    public Long cleanExpired() {
        LocalDateTime deadline = LocalDateTime.now().minusDays(RETENTION_DAYS);
        // BaseMapper.update 返回影响行数；@TableLogic 自动追加 is_deleted=0 条件
        int cleaned = sysOperLogMapper.update(null, new LambdaUpdateWrapper<SysOperLog>()
                .set(SysOperLog::getIsDeleted, 1)
                .lt(SysOperLog::getCreatedAt, deadline));
        log.info("操作日志留底清理完成：逻辑删除 {} 条超期（>{}天）记录", cleaned, RETENTION_DAYS);
        return (long) cleaned;
    }

    /**
     * 构造导出行（LinkedHashMap 保证列顺序，key 集合即表头）
     */
    private Map<String, Object> buildRow(SysOperLogVO record) {
        OperType type = OperType.of(record.getType());
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("操作时间", record.getCreatedAt() == null ? "" : TIME_FORMATTER.format(record.getCreatedAt()));
        row.put("操作人账号", StrUtil.nullToEmpty(record.getOperUsername()));
        row.put("操作人昵称", StrUtil.nullToEmpty(record.getNickname()));
        row.put("模块", StrUtil.nullToEmpty(record.getModule()));
        row.put("类型", type == null ? String.valueOf(record.getType()) : type.getLabel());
        row.put("描述", StrUtil.nullToEmpty(record.getDescription()));
        row.put("请求方式", StrUtil.nullToEmpty(record.getRequestMethod()));
        row.put("请求URL", StrUtil.nullToEmpty(record.getRequestUrl()));
        row.put("请求参数", StrUtil.nullToEmpty(record.getRequestParams()));
        row.put("结果", record.getStatus() != null && record.getStatus() == 1 ? "成功" : "失败");
        row.put("耗时(ms)", record.getCostTime() == null ? 0 : record.getCostTime());
        row.put("IP", StrUtil.nullToEmpty(record.getIp()));
        row.put("异常信息", StrUtil.nullToEmpty(record.getErrorMsg()));
        return row;
    }
}
