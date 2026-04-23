import request from './request'

// 获取预约列表
export const getAppointments = (params) => {
    return request.get('/appointments', { params })
}

// 创建预约
export const createAppointment = (data) => {
    return request.post('/appointments', data)
}

// 更新预约状态
export const updateAppointmentStatus = (id, status) => {
    return request.put(`/appointments/${id}/status`, { status })
}

// 获取医生可用时间段
export const getAvailableSlots = (doctorId, date) => {
    return request.get('/appointments/available-slots', {
        params: { doctorId, date }
    })
}