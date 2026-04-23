import request from './request'

// 获取健康记录列表
export const getHealthRecords = (params) => {
    return request.get('/health-records', { params })
}

// 添加健康记录
export const addHealthRecord = (data) => {
    return request.post('/health-records', data)
}

// 更新健康记录
export const updateHealthRecord = (id, data) => {
    return request.put(`/health-records/${id}`, data)
}

// 删除健康记录
export const deleteHealthRecord = (id) => {
    return request.delete(`/health-records/${id}`)
}

// 获取健康统计
export const getHealthStats = (params) => {
    return request.get('/health-records/stats', { params })
}

// 获取最新健康记录
export const getLatestHealthRecord = () => {
    return request.get('/health-records/latest')
}