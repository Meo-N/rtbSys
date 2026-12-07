package com.yuk1.rtbsys.common;

import lombok.Data;

/**
 * 统一 HTTP 接口响应包装体。
 *
 * @param <T> 业务载荷类型
 */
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

    /**
     * 构造成功响应并携带业务数据。
     *
     * @param data 响应载荷，允许为 {@code null}
     * @return 状态码为 200 的统一响应
     */
    public static <T> ApiResult<T> success(T data) {
        ApiResult<T> result = new ApiResult<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    /**
     * 构造无载荷的成功响应。
     *
     * @return 状态码为 200、data 为 {@code null} 的统一响应
     */
    public static <T> ApiResult<T> success() {
        return success(null);
    }

    /**
     * 构造失败响应。
     *
     * @param code    业务/HTTP 错误码
     * @param message 错误描述信息
     * @return 失败响应对象
     */
    public static <T> ApiResult<T> error(int code, String message) {
        ApiResult<T> result = new ApiResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
