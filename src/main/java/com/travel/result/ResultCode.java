package com.travel.result;

/**
 * 返回状态码常量类
 * 定义系统中所有的状态码
 */
public class ResultCode {
    /**
     * 操作成功
     */
    public static final Integer SUCCESS = 200;

    /**
     * 服务器错误
     */
    public static final Integer ERROR = 500;

    /**
     * 未认证（未登录）
     */
    public static final Integer UNAUTHORIZED = 401;

    /**
     * 无权限（权限不足）
     */
    public static final Integer FORBIDDEN = 403;

    /**
     * 请求的资源不存在
     */
    public static final Integer NOT_FOUND = 404;
} 