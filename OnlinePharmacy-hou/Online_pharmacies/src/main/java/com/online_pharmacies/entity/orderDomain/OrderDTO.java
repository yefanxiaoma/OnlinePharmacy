package com.online_pharmacies.entity.orderDomain;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author Wang
 */
@Data
public class OrderDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        private Integer orderId;
        private Integer userId;
        private Date orderDate;
        private int status;
        private BigDecimal totalPrice;
        private Integer useraddressId;
        private Integer number;
        private List<OrderDetailDTO> orderDetails;

}
