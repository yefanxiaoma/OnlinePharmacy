package com.online_pharmacies.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.online_pharmacies.entity.orderDomain.OrderDTO;
import com.online_pharmacies.entity.orderDomain.OrderStatusDTO;
import com.online_pharmacies.entity.orderDomain.Orders;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Wang
 * @since 2024-10-05
 */

public interface OrdersService extends IService<Orders> {

    Integer createOrder(OrderDTO orderDTO) throws InterruptedException;

    List<Orders> listById(Integer userId);

    List<Orders> listType(Orders orders);

    List<Orders> listAddress(Orders orders);
    IPage<Orders> pageC(Page<Orders> page, LambdaQueryWrapper<Orders> lambdaQueryWrapper);

    List<Orders> listNumber(Orders orders);

    Orders findUserId(Integer orderId);

    boolean payOrder(String id);

    boolean updateStatus(OrderStatusDTO orderStatusDTO);
}
