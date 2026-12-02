import request from './request'

/**
 * 公告相关接口（免登录）
 */

/** 最新一条已发布公告（首页播报条），无则 null */
export function getLatestNotice() {
  return request({ url: '/api/notice/latest' })
}

/** 公告分页（type 可选：1系统公告 2版本更新 3活动 0其他；仅已发布） */
export function getNoticePage(pageNum, pageSize, type) {
  return request({
    url: '/api/notice/page',
    params: { pageNum, pageSize, type: type ?? undefined }
  })
}

/** 公告详情（仅已发布可见） */
export function getNoticeDetail(id) {
  return request({ url: `/api/notice/${id}` })
}
