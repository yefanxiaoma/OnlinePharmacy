package com.online_pharmacies.common;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.online_pharmacies.entity.medicationDomian.Medication;
import com.online_pharmacies.entity.orderDomain.OrderItems;
import com.online_pharmacies.mapper.MedicationMapper;
import com.online_pharmacies.mapper.OrderItemsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Wang
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockRollbackService {
    private final OrderItemsMapper orderItemsMapper;
    private final MedicationMapper medicationMapper;
    @Transactional(rollbackFor = Exception.class)
    public void rollbackStock(Integer id) {
        // 1. 查询订单项获取药品ID和数量
        List<OrderItems> orderItems = orderItemsMapper.selectList(
                new QueryWrapper<OrderItems>().eq("order_id", id)
        );

        if (CollectionUtils.isEmpty(orderItems)) {
            log.warn("订单"+id+"无商品项，无需恢复库存");
            return;
        }

        // 2. 遍历订单项，逐个恢复库存
        for (OrderItems item : orderItems) {
            boolean updated = false;
            int retryCount = 0;
            // 最大重试次数
            final int MAX_RETRY = 3;

            while (!updated && retryCount < MAX_RETRY) {
                try {
                    // 2.1 查询当前药品信息（包含版本号）
                    Medication medication = medicationMapper.selectById(item.getMedicationId());
                    if (medication == null) {
                        log.error("药品不存在，无法恢复库存");
                        break;
                    }
                    // 2.2 计算新库存量
                    Integer newStock = medication.getStockQuantity() + item.getQuantity();

                    // 2.3 使用乐观锁更新
                    int affectedRows = medicationMapper.update(null,
                            new UpdateWrapper<Medication>()
                                    .set("stock_quantity", newStock)
                                    .eq("id", item.getMedicationId())
                                    // 乐观锁条件
                                    .eq("version", medication.getVersion())
                    );

                    if (affectedRows > 0) {
                        updated = true;
                    } else {
                        retryCount++;
                        // 短暂等待后重试
                        Thread.sleep(50);
                    }
                } catch (Exception e) {
                    log.error("订单"+id+"恢复药品库存失败:"+ e.getMessage());
                    break;
                }
            }
            if (!updated) {
                log.error("订单恢复药品库存失败: 超过最大重试次数"+item.getMedicationId());
            }
        }
    }
}
