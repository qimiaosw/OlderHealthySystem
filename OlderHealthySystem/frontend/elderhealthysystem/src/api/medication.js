import request from './request'

// 获取药品列表
export const getMedications = (params) => {
    return request.get('/medications', { params })
}

// 添加药品
export const addMedication = (data) => {
    return request.post('/medications', data)
}

// 更新药品
export const updateMedication = (id, data) => {
    return request.put(`/medications/${id}`, data)
}

// 删除药品
export const deleteMedication = (id) => {
    return request.delete(`/medications/${id}`)
}

// 记录用药
export const recordMedication = (data) => {
    return request.post('/medications/record', data)
}

// 获取今日用药提醒
export const getTodayMedications = () => {
    return request.get('/medications/today')
}

// 获取用药统计
export const getMedicationStats = () => {
    return request.get('/medications/stats')
}