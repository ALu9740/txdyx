import request from './request'

// 分页查询操作日志
export function pageOperLogs(params) {
  return request.get('/admin/sys/oper-log/page', { params })
}

// 按当前筛选条件导出 Excel
export function exportOperLogs(params) {
  return request.get('/admin/sys/oper-log/export', { params, responseType: 'blob' })
}
