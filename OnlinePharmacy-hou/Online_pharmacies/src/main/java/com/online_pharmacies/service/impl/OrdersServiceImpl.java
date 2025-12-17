package com.online_pharmacies.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.online_pharmacies.common.BadRequestException;
import com.online_pharmacies.common.StockRollbackService;
import com.online_pharmacies.entity.medicationDomian.Medication;
import com.online_pharmacies.entity.orderDomain.*;
import com.online_pharmacies.mapper.MedicationMapper;
import com.online_pharmacies.mapper.OrdersMapper;
import com.online_pharmacies.service.OrdersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Wang
 * @since 2024-10-05
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {
    private final OrdersMapper ordersMapper;
    private final MedicationMapper medicationMapper;
    private final StockRollbackService stockRollbackService;
    // 订单超时时间（分钟）
    private static final long ORDER_TIMEOUT_MINUTES = 1;
    @Override
    @Transactional(rollbackFor =  Exception.class)
    public Integer createOrder(OrderDTO orderDTO) {
        // 1.1查询商品
       List<OrderDetailDTO> list = orderDTO.getOrderDetails();
        // 1.2.获取商品id和数量的Map
        // 返回例示结果{id=number}
        Map<Long,Integer> itemNumMap = list.stream()
                .collect(Collectors.toMap(OrderDetailDTO::getMedicationId,OrderDetailDTO::getQuantity));
        Set<Long> itemIds = itemNumMap.keySet();
        // 1.3 商品不存在
        List<Medication> medications = medicationMapper.selectMedicationsByIds(new ArrayList<>(itemIds));
        if (medications == null || medications.size() < itemIds.size()) {
            System.out.println(itemIds.size());
            throw new BadRequestException("商品不存在");
        }
        // 1.4 超出库存，检查库存是否足够
        for (Medication medication : medications) {
            Integer medicationId = medication.getId();
            Integer requiredQuantity = itemNumMap.get(Long.valueOf(medicationId));
            Integer availableStock = medication.getStockQuantity();
            if (requiredQuantity > availableStock) {
                // 如果购买数量大于库存，抛出异常
                throw new BadRequestException("商品 " + medication.getName() + " 库存不足，当前库存为 " + availableStock + "，购买数量为 " + requiredQuantity);
            }
        }
        // 1.5创建订单并保存
        Orders orders = new Orders();
        orders.setUserId(orderDTO.getUserId());
        orders.setStatus(orderDTO.getStatus());
        orders.setTotalPrice(orderDTO.getTotalPrice());
        orders.setUseraddressId(orderDTO.getUseraddressId());
        orders.setExpireTime(new Date(System.currentTimeMillis() + ORDER_TIMEOUT_MINUTES * 60 * 1000));
        orders.setNumber(orderDTO.getNumber());
        // 1.6将Order写入数据库order表中
        ordersMapper.insert(orders);
        // 1.7 更新库存
        for (Medication medication : medications) {
            Integer medicationId = medication.getId();
            Integer quantityRequested = itemNumMap.get(Long.valueOf(medicationId));
            if (quantityRequested != null) {
                //更新库存
                int updatedRows = medicationMapper.deductStock(medicationId, quantityRequested);

                if (updatedRows == 0) {
                    // 库存更新失败，可能是并发冲突或库存不足
                    throw new RuntimeException("库存更新失败，药品ID: " + medicationId);
                }

                log.info("✅ 库存更新成功 - medicineId: {}, 扣减数量: {}, 更新行数: {}",
                        medicationId, quantityRequested, updatedRows);
            }
        }
        // 1.8返回订单ID
        return orders.getOrderId();
    }
    @Override
    public List<Orders> listById(Integer userId) {
        return ordersMapper.listById(userId);
    }

    @Override
    public List<Orders> listType(Orders orders) {
        return ordersMapper.listType(orders);
    }

    @Override
    public List<Orders> listAddress(Orders orders) {
        return ordersMapper.listAddress(orders);
    }

    @Override
    public IPage<Orders> pageC(Page<Orders> page, LambdaQueryWrapper<Orders> lambdaQueryWrapper) {
        return ordersMapper.pageC(page, lambdaQueryWrapper);
    }
    @Override
    public List<Orders> listNumber(Orders orders) {
        return ordersMapper.listNumber(orders);
    }

    @Override
    public Orders findUserId(Integer orderId) {
        return ordersMapper.findUserId(orderId);
    }
    /**
     * 检查订单超时状态
     */
    @Scheduled(fixedRate = 120000) // 每两分钟检查一次
    public void checkOrderTimeout() {
        List<Orders> unpaidOrders = ordersMapper.selectList(new QueryWrapper<Orders>()
                .eq("status", Orders.OrderStatus.UNPAID.getCode())
                .lt("expire_time", new Date())
                        .gt("expire_time", DateUtils.addHours(new Date(), -24)));// 检查过去48小时内的订单
        unpaidOrders.forEach(order -> {
            order.setStatus(Orders.OrderStatus.TIMEOUT.getCode());
            ordersMapper.updateById(order);
            // 如果超时，执行库存回滚
            stockRollbackService.rollbackStock(order.getOrderId());
        });
    }

    @Override
    public boolean payOrder(String id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null || order.getStatus() != Orders.OrderStatus.UNPAID.getCode()) {
            return false;
        }

        if (new Date().after(order.getExpireTime())) {
            order.setStatus(Orders.OrderStatus.TIMEOUT.getCode());
            ordersMapper.updateById(order);
            return false;
        }
        order.setStatus(Orders.OrderStatus.PAID.getCode());
        order.setPayTime(new Date());
        ordersMapper.updateById(order);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(OrderStatusDTO orderStatusDTO) {
        // 1.查找订单
        Orders orders = ordersMapper.selectById(orderStatusDTO.getId());
        // 2. 验证订单是否存在
        if (orders == null) {
            return false;
        }
        // 3.更新订单状态
        orders.setStatus(orderStatusDTO.getStatus());
        // 根据状态设置时间戳
        Date now = new Date();
        // 商家发货时间
        if (orderStatusDTO.getStatus() == Orders.OrderStatus.SHIPPED.getCode()) {
            orders.setDeliverTime(now);
        } else if (orderStatusDTO.getStatus() == Orders.OrderStatus.COMPLETED.getCode()) {
            // 用户收货时间，订单完成
            orders.setCompleteTime(now);
        }
        // 4.如果订单超时，执行库存回滚
        if(orderStatusDTO.getStatus() == Orders.OrderStatus.TIMEOUT.getCode()){
            stockRollbackService.rollbackStock(orderStatusDTO.getId());
        }
        // 5.保存更新
        UpdateWrapper<Orders> wrapper = new UpdateWrapper<>();
        wrapper.eq("order_id", orderStatusDTO.getId());
        update(orders,wrapper);
        return true;
    }
}
