package com.online_pharmacies.entity.orderDomain;

import lombok.Data;

/**
 * @author Wang
 */
@Data
public class OrderStatusDTO {
    // 订单ID
    private Integer id;
    // 新状态
    private Integer status;
}
