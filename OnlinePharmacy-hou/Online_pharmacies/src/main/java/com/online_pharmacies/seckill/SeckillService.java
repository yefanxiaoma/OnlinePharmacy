package com.online_pharmacies.seckill;

import com.online_pharmacies.entity.SeckillResult;
import com.online_pharmacies.entity.medicationDomian.Medication;
import com.online_pharmacies.entity.orderDomain.OrderDTO;
import com.online_pharmacies.entity.orderDomain.OrderDetailDTO;
import com.online_pharmacies.entity.orderDomain.OrderItems;
import com.online_pharmacies.service.MedicationService;
import com.online_pharmacies.service.OrderItemsService;
import com.online_pharmacies.service.OrdersService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author Wang
 */
@Slf4j
@Service
public class SeckillService {

    private static final String SECKILL_STOCK_PREFIX = "seckill:stock:";
    private static final String SECKILL_USER_PREFIX = "seckill:user:";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private OrdersService ordersService;
    @Autowired
    private OrderItemsService orderItemsService;

    // Lua脚本 - 保证原子性操作
    private static final String SECKILL_LUA_SCRIPT =
            "local stockKey = KEYS[1]\n" +
                    "local userKey = KEYS[2]\n" +
                    "\n" +
                    "-- 检查用户是否已经秒杀过\n" +
                    "if redis.call('EXISTS', userKey) == 1 then\n" +
                    "    return 'ALREADY_PARTICIPATED'\n" +
                    "end\n" +
                    "\n" +
                    "-- 检查商品是否存在\n" +
                    "local stock = redis.call('GET', stockKey)\n" +
                    "if not stock then\n" +
                    "    return 'NOT_FOUND'\n" +
                    "end\n" +
                    "\n" +
                    "-- 转换为数字并检查库存\n" +
                    "stock = tonumber(stock)\n" +
                    "if stock <= 0 then\n" +
                    "    return 'SOLD_OUT'\n" +
                    "end\n" +
                    "\n" +
                    "-- 原子操作减少库存\n" +
                    "local newStock = redis.call('DECR', stockKey)\n" +
                    "\n" +
                    "-- 再次检查库存，防止并发超卖\n" +
                    "if newStock < 0 then\n" +
                    "    -- 恢复库存\n" +
                    "    redis.call('INCR', stockKey)\n" +
                    "    return 'SOLD_OUT'\n" +
                    "end\n" +
                    "\n" +
                    "-- 记录用户秒杀成功\n" +
                    "redis.call('SET', userKey, '1', 'EX', 1800)\n" +
                    "\n" +
                    "return 'SUCCESS'";

    private RedisScript<String> redisScript;
    @Autowired
    private MedicationService medicationService;

    /**
     * 初始化Lua脚本
     */
    @PostConstruct
    public void init() {
        redisScript = new DefaultRedisScript<>(SECKILL_LUA_SCRIPT, String.class);
    }
    public void initSeckillStock(Long medicineId, Integer stock) {
        if (medicineId == null || stock == null || stock < 0) {
            throw new IllegalArgumentException("参数错误: medicineId和stock不能为空，且stock不能为负数");
        }

        String stockKey = SECKILL_STOCK_PREFIX + medicineId;

        try {
            // 设置库存，如果key已存在会覆盖
            stringRedisTemplate.opsForValue().set(stockKey, String.valueOf(stock));

        } catch (Exception e) {
            System.err.println("初始化秒杀库存失败 - 药品ID: " + medicineId + ", 错误: " + e.getMessage());
            throw new RuntimeException("初始化秒杀库存失败: " + e.getMessage());
        }
    }

    /**
     * 秒杀核心方法 - 使用Lua脚本保证原子性
     */
    public SeckillResult seckill(Integer medicineId, Integer userId, Integer addressId) {
        String stockKey = SECKILL_STOCK_PREFIX + medicineId;
        String userKey = SECKILL_USER_PREFIX + medicineId + ":" + userId;

        try {
            // 执行Lua脚本
            String result = stringRedisTemplate.execute(
                    redisScript,
                    Arrays.asList(stockKey, userKey)
            );

            // 根据Lua脚本返回结果处理
            switch (result) {
                case "SUCCESS":
                    try {
                        //根据medicineId 查找药品的价格
                        Medication medication = medicationService.getById(medicineId);
                        if (medication == null) {
                            recoverStock(medicineId);
                            throw new RuntimeException("药品不存在，medicineId: " + medicineId);
                        }
                        // 获取药品价格
                        BigDecimal medicinePrice = medication.getPrice();
                        if (medicinePrice == null || medicinePrice.compareTo(BigDecimal.ZERO) <= 0) {
                            // 恢复库存
                            recoverStock(medicineId);
                            throw new RuntimeException("药品价格异常，medicineId: " + medicineId);
                        }

                        //创建订单
                        OrderDTO orderDTO = new OrderDTO();
                        orderDTO.setUserId(userId);
                        orderDTO.setUseraddressId(addressId);
                        orderDTO.setStatus(0);
                        orderDTO.setOrderDate(new Date());
                        //将药品价格设置在总价格
                        orderDTO.setTotalPrice(medicinePrice);
                        orderDTO.setNumber(2);
                        //接收List<OrderDetailDTO> orderDetails;
                        List<OrderDetailDTO> orderDetails = new ArrayList<>();

                        OrderDetailDTO orderDetailDTO = new OrderDetailDTO();
                        orderDetailDTO.setMedicationId(Long.valueOf(medication.getId()));
                        orderDetailDTO.setQuantity(1);

                        orderDetails.add(orderDetailDTO);
                        orderDTO.setOrderDetails(orderDetails);

                        Integer orderId = ordersService.createOrder(orderDTO);
                        // 验证数据库库存是否真的扣减了
                        Medication updatedMedication = medicationService.getById(medicineId);
                        log.info("📦 库存验证 - medicineId: {}, 当前库存: {}", medicineId, updatedMedication.getStockQuantity());
                        if (orderId != null && orderId > 0) {
                            // 订单创建成功后提交子订单
                            OrderItems orderItems = new OrderItems();
                            orderItems.setOrderId(orderId);
                            orderItems.setMedicationId(medication.getId());
                            orderItems.setQuantity(1);
                            orderItems.setPrice(medicinePrice);
                            orderItems.setTotalPrice(medicinePrice);
                            boolean saveSuccess = orderItemsService.save(orderItems);
                            if (saveSuccess) {
                                return SeckillResult.success("创建订单成功","秒杀成功，订单号：" + orderId);
                            } else {
                                // 子订单保存失败，需要恢复库存和删除主订单
                                recoverStock(medicineId);
                                recoverDatabaseStock(medicineId, 1);
                                return SeckillResult.error("创建子订单失败");
                            }

                        } else {
                            // 订单创建失败
                            recoverStock(medicineId);
                            return SeckillResult.error("订单创建失败，请重试");
                        }
                    } catch (Exception e) {
                        // 订单创建异常
                        recoverStock(medicineId);
                        log.error("订单创建异常 - medicineId: {}, userId: {}, 异常类型: {}",
                                medicineId, userId, e.getClass().getName());
                        log.error("完整异常堆栈:", e);
                        return SeckillResult.error("系统繁忙，请重试");
                    }
                case "ALREADY_PARTICIPATED":
                    return SeckillResult.alreadyParticipated("您已经参与过本次秒杀");
                case "SOLD_OUT":
                    return SeckillResult.soldOut("商品已售罄");
                case "NOT_FOUND":
                    return SeckillResult.notFound("商品不存在");
                default:
                    return SeckillResult.error("未知错误: " + result);
            }
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw e;
            }
            throw new RuntimeException("秒杀系统异常: " + e.getMessage());
        }
    }

    /**
     * 恢复库存
     */
    private void recoverStock(Integer medicineId) {
        try {
            String stockKey = SECKILL_STOCK_PREFIX + medicineId;
            stringRedisTemplate.opsForValue().increment(stockKey);
            log.info("恢复库存成功 - medicineId: {}", medicineId);
        } catch (Exception e) {
            log.error("恢复库存失败 - medicineId: {}", medicineId, e);
        }
    }
    /**
     * 恢复数据库库存
     */
    private void recoverDatabaseStock(Integer medicineId, Integer quantity) {
        try {
            Medication medication = medicationService.getById(medicineId);
            if (medication != null) {
                medication.setStockQuantity(medication.getStockQuantity() + quantity);
                medicationService.updateById(medication);
                log.info("数据库库存恢复成功 - medicineId: {}, 恢复数量: {}", medicineId, quantity);
            }
        } catch (Exception e) {
            log.error("数据库库存恢复异常 - medicineId: {}", medicineId, e);
        }
    }
    /**
     * 获取剩余库存
     */
    public Integer getRemainStock(Long medicineId) {
        String key = SECKILL_STOCK_PREFIX + medicineId;
        String stock = stringRedisTemplate.opsForValue().get(key);
        return stock != null ? Integer.parseInt(stock) : 0;
    }
}
