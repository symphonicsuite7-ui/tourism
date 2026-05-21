package com.travel.exception;

/**
 * Author:Jasenon_ce
 * Date: 2025.04.24/下午10:29
 */
public class UserException extends RuntimeException {

    /**
     * 错误状态码
     * 与ResultCode中定义的状态码对应
     * 默认使用500（服务器错误）
     */
    private Integer code;

    /**
     *
     * @param code 状态
     * @param message 信息
     */
    public UserException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public UserException(String message){
        super(message);
    }

}
