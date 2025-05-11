package com.online_pharmacies.entity.orderDomain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Wang
 */
@Data
public class OrderDetailDTO {
    @ApiModelProperty("商品id")
    private Long medicationId;
    @ApiModelProperty("商品购买数量")
    private Integer quantity;
}
