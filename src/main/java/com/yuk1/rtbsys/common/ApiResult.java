package com.yuk1.rtbsys.common;

import lombok.Data;

@Data
public class ApiResult<T> {
    /**
     * 状态码，200表示成功，其他表示失败
     */
    private int code;
    /**
     * 提示信息
     */
    private String message;
    /**
     * 业务数据
     */
    private T data;

    public static <T> ApiResult<T> success(T data) {
        ApiResult<T> result = new ApiResult<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> ApiResult<T> success() {
        return success(null);
    }

    public static <T> ApiResult<T> error(int code, String message) {
        ApiResult<T> result = new ApiResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
