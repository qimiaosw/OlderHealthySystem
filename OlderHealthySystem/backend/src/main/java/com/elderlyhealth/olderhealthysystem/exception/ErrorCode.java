package com.elderlyhealth.olderhealthysystem.exception;

public enum ErrorCode {
    // 用户相关错误
    USER_NOT_FOUND("USER_001", "用户不存在"),
    USERNAME_EXISTS("USER_002", "用户名已存在"),
    EMAIL_EXISTS("USER_003", "邮箱已存在"),
    PHONE_EXISTS("USER_004", "手机号已存在"),
    INVALID_CREDENTIALS("USER_005", "用户名或密码错误"),
    INVALID_PASSWORD("USER_006", "密码错误"),
    USER_DISABLED("USER_007", "用户已被禁用"),
    INVALID_ROLE("USER_008", "无效的用户角色"),
    INVALID_PHONE_FORMAT("USER_009", "手机号码格式不正确"),
    INVALID_EMAIL_FORMAT("USER_010", "邮箱格式不正确"),

    // 验证相关错误
    VALIDATION_ERROR("VALID_001", "参数验证失败"),
    REQUIRED_FIELD_MISSING("VALID_002", "必填字段缺失"),
    INVALID_FORMAT("VALID_003", "格式不正确"),

    // 权限相关错误
    UNAUTHORIZED("AUTH_001", "未授权访问"),
    FORBIDDEN("AUTH_002", "禁止访问"),
    TOKEN_EXPIRED("AUTH_003", "令牌已过期"),
    INVALID_TOKEN("AUTH_004", "无效的令牌"),

    // 系统错误
    INTERNAL_ERROR("SYS_001", "系统内部错误"),
    DATABASE_ERROR("SYS_002", "数据库错误"),
    NETWORK_ERROR("SYS_003", "网络错误"),
    SERVICE_UNAVAILABLE("SYS_004", "服务不可用"),
    UNKNOWN_ERROR("SYS_005", "未知错误");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}