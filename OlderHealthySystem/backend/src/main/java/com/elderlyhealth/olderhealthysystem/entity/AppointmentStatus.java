package com.elderlyhealth.olderhealthysystem.entity;

// 预约状态枚举
public enum AppointmentStatus {
    PENDING,    // 待确认
    CONFIRMED,  // 已确认
    CANCELLED,  // 已取消
    COMPLETED,  // 已完成
    NO_SHOW     // 未就诊
}
