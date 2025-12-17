package com.online_pharmacies.seckill;

import java.util.Objects;

public class SeckillResult {
    private boolean success;
    private String message;
    private String token;
    private String status;

    // 默认构造方法
    public SeckillResult() {
    }

    // 全参数构造方法
    public SeckillResult(boolean success, String message, String token, String status) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.status = status;
    }

    // 静态工厂方法 - 秒杀成功
    public static SeckillResult success(String token, String message) {
        return new SeckillResult(true, message, token, "PENDING");
    }

    // 静态工厂方法 - 支付成功
    public static SeckillResult paid(String message) {
        return new SeckillResult(true, message, null, "PAID");
    }

    // 静态工厂方法 - 秒杀失败
    public static SeckillResult failed(String message) {
        return new SeckillResult(false, message, null, "FAILED");
    }

    // 静态工厂方法 - 已经参与过
    public static SeckillResult alreadyParticipated(String message) {
        return new SeckillResult(false, message, null, "ALREADY_PARTICIPATED");
    }

    // 静态工厂方法 - 库存不足
    public static SeckillResult soldOut(String message) {
        return new SeckillResult(false, message, null, "SOLD_OUT");
    }

    // 静态工厂方法 - 商品不存在
    public static SeckillResult notFound(String message) {
        return new SeckillResult(false, message, null, "NOT_FOUND");
    }

    // 静态工厂方法 - 系统异常
    public static SeckillResult error(String message) {
        return new SeckillResult(false, message, null, "ERROR");
    }

    // Getter 和 Setter 方法
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "SeckillResult{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", token='" + (token != null ? token : "null") + '\'' +
                ", status='" + status + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        SeckillResult that = (SeckillResult) o;

        if (success != that.success) return false;
        if (!Objects.equals(message, that.message)) return false;
        if (!Objects.equals(token, that.token)) return false;
        return Objects.equals(status, that.status);
    }

    @Override
    public int hashCode() {
        int result = (success ? 1 : 0);
        result = 31 * result + (message != null ? message.hashCode() : 0);
        result = 31 * result + (token != null ? token.hashCode() : 0);
        result = 31 * result + (status != null ? status.hashCode() : 0);
        return result;
    }
}