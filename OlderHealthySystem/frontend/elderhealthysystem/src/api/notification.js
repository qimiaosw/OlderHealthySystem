import request from './request'

/**
 * 通知管理API
 */

// 获取通知列表
export const getNotifications = (params = {}) => {
    return request.get('/notifications', { params })
}

// 获取未读通知数量
export const getUnreadCount = () => {
    return request.get('/notifications/unread-count')
}

// 标记通知为已读
export const markAsRead = (notificationId) => {
    return request.put(`/notifications/${notificationId}/read`)
}

// 标记所有通知为已读
export const markAllAsRead = () => {
    return request.put('/notifications/mark-all-read')
}

// 删除通知
export const deleteNotification = (notificationId) => {
    return request.delete(`/notifications/${notificationId}`)
}

// 批量删除通知
export const deleteNotifications = (notificationIds) => {
    return request.post('/notifications/batch-delete', { ids: notificationIds })
}

// 创建通知（系统管理员或医生使用）
export const createNotification = (data) => {
    return request.post('/notifications', data)
}

// 获取通知详情
export const getNotificationDetail = (notificationId) => {
    return request.get(`/notifications/${notificationId}`)
}

// 根据类型获取通知
export const getNotificationsByType = (type, params = {}) => {
    return request.get(`/notifications/type/${type}`, { params })
}

// 获取通知统计信息
export const getNotificationStats = () => {
    return request.get('/notifications/stats')
}