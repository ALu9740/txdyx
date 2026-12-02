package com.txdyx.system.service;

import com.txdyx.common.core.PageResult;
import com.txdyx.system.dto.AdminNoticePageDTO;
import com.txdyx.system.dto.NoticeSaveDTO;
import com.txdyx.system.vo.AdminNoticeVO;
import com.txdyx.system.vo.NoticeDetailVO;
import com.txdyx.system.vo.NoticeVO;

import java.util.List;

/**
 * 平台公告 服务
 *
 * @author Alu
 * @date 2026-11-17
 */
public interface NoticeService {

    /**
     * 最新一条已发布公告（首页播报条），无则 null
     *
     * @return 最新一条已发布公告（首页播报条），无则 null
     */
    NoticeVO latest();

    /**
     * C 端分页：仅已发布；type 可选；置顶优先，其次发布时间倒序
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param type 公告类型
     * @return 分页结果
     */
    List<NoticeVO> page(Long pageNum, Long pageSize, Integer type);

    /**
     * C 端详情：仅已发布可见
     *
     * @param id 公告 ID
     * @return 公告详情
     */
    NoticeDetailVO detail(Long id);

    /**
     * B 端管理分页：全状态，标题模糊 + 类型/状态筛选
     *
     * @param adminNoticePageDTO 分页查询参数
     * @return 分页结果
     */
    PageResult<AdminNoticeVO> adminPage(AdminNoticePageDTO adminNoticePageDTO);

    /**
     * B 端管理详情：任意状态可查
     *
     * @param id 公告 ID
     * @return 公告详情
     */
    NoticeDetailVO adminDetail(Long id);

    /**
     * 新建草稿
     *
     * @param noticeSaveDTO 新建草稿参数
     */
    void save(NoticeSaveDTO noticeSaveDTO);

    /**
     * 编辑（仅草稿）
     *
     * @param noticeSaveDTO 编辑参数
     */
    void update(NoticeSaveDTO noticeSaveDTO);

    /**
     * 发布：首次发布写入 publishTime；已下线可重新发布
     *
     * @param id 公告 ID
     */
    void publish(Long id);

    /**
     * 下线
     *
     * @param id 公告 ID
     */
    void offline(Long id);

    /**
     * 置顶开关
     *
     * @param id 公告 ID
     * @param top 是否置顶
     */
    void toggleTop(Long id, Boolean top);

    /**
     * 删除（仅草稿）
     *
     * @param id 公告 ID
     */
    void delete(Long id);
}