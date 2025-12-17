package com.online_pharmacies.entity.orderDomain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 
 * </p>
 *
 * @author Wang
 * @since 2024-10-05
 */
@Getter
@Setter
@TableName("orders")
@ApiModel(value = "Orders对象")
public class Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "order_id", type = IdType.AUTO)
    private Integer orderId;

    @TableField("user_id")
    private Integer userId;

    @TableField("order_date")
    private Date orderDate;

    @TableField("status")
    // 0-待付款 1-待发货 2-待收货 3-已完成 4-已取消 5-已超时
    private int status;

    @TableField("total_price")
    private BigDecimal totalPrice;

    @TableField("useraddress_id")
    private Integer useraddressId;

    @TableField("number")
    private Integer number;

    @TableField("expire_time")
    // 订单超时时间
    private Date expireTime;

    @TableField("pay_time")
    // 付款时间
    private Date payTime;

    @TableField("deliver_time")
    // 发货时间
    private Date deliverTime;

    @TableField("complete_time")
    // 完成时间
    private Date completeTime;
    // 订单状态枚举
    @Getter
    public enum OrderStatus {
        UNPAID(0, "待付款"),
        PAID(1, "待发货"),
        SHIPPED(2, "待收货"),
        COMPLETED(3, "已完成"),
        CANCELLED(4, "已取消"),
        TIMEOUT(5, "已超时");

        private final int code;
        private final String desc;

        OrderStatus(int code, String desc) {
            this.code = code;
            this.desc = desc;
        }

    }
}
