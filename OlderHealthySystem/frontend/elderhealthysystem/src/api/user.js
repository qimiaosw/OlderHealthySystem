// src/api/user.js
import request from './request'

// 用户登录
export const login = (username, password) => {
    return request({
        url: '/users/login',
        method: 'POST',
        params: {
            username: username,
            password: password
        }
    })
}

// 用户注册
export const register = (data) => {
    return request({
        url: '/users/register',
        method: 'POST',
        data: data
    })
}

// 获取用户信息
export const getUserInfo = () => {
    return request({
        url: '/users/me',
        method: 'GET'
    })
}

// 更新用户信息
export const updateUser = (id, data) => {
    return request({
        url: `/users/${id}`,
        method: 'PUT',
        data: data
    })
}

// 获取医生列表
export const getDoctors = () => {
    return request({
        url: '/users/doctors',
        method: 'GET'
    })
}

// 获取老人列表
export const getElderly = () => {
    return request({
        url: '/users/elderly',
        method: 'GET'
    })
}