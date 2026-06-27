package com.dorm.exception;

/**
 * 统一错误码枚举
 */
public enum ErrorCode {

    SUCCESS(0, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token无效"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "数据冲突"),
    LOCKED(423, "账户已锁定"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 认证相关错误
    AUTH_WRONG_PASSWORD(401, "用户名或密码错误"),
    AUTH_LOCKED(423, "账户已锁定，请5分钟后再试"),
    AUTH_DISABLED(403, "账户已禁用"),
    AUTH_TOKEN_EXPIRED(401, "Token已过期"),
    AUTH_OLD_PASSWORD_WRONG(400, "旧密码不正确"),
    AUTH_PASSWORD_NOT_MATCH(400, "新密码与确认不一致"),

    // 社員相关错误
    EMPLOYEE_DUPLICATE_ID(409, "社員IDが既に存在します"),
    EMPLOYEE_NOT_FOUND(404, "社員が存在しません"),

    // 宿舍相关错误
    DORM_NOT_FOUND(404, "寮が存在しません"),
    DORM_TYPE_REQUIRED(400, "宿舍类型不能为空"),
    DORM_TYPE_CANNOT_CHANGE(400, "宿舍类型不允许修改 (BR-01)"),
    DORM_DUPLICATE(409, "同一宿舍楼号已存在"),
    DORM_HAS_ROOMS(409, "宿舍存在房间，请先删除房间"),

    // 房间相关错误
    ROOM_NOT_FOUND(404, "部屋が存在しません"),
    ROOM_DUPLICATE_NAME(409, "同一宿舍存在相同房间号"),
    ROOM_HAS_HISTORY(409, "房间存在入住记录，请先处理记录"),

    // 入住相关错误
    GENDER_MISMATCH(409, "入住人员性别与宿舍类型不匹配 (BR-05)"),
    ROOM_CONFLICT(409, "该房间已有人员入住 (BR-03)"),
    EMPLOYEE_CONFLICT(409, "该员工已在其他宿舍入住 (BR-04)"),
    MOVE_OUT_DATE_INVALID(400, "退宿日期不能早于入住日期"),

    // 费用相关错误
    FEE_ALREADY_GENERATED(409, "该月费用已生成"),
    FEE_NOT_DRAFT(400, "只能编辑草稿状态的费用"),

    // 导入相关错误
    IMPORT_FILE_EMPTY(400, "导入文件为空"),
    IMPORT_FORMAT_ERROR(400, "导入文件格式不正确"),
    IMPORT_SIZE_EXCEED(400, "导入文件大小超过10MB");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() { return code; }
    public String getMessage() { return message; }
}
