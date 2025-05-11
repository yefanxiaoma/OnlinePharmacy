package com.online_pharmacies.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.online_pharmacies.common.QueryPageParam;
import com.online_pharmacies.common.Result;
import com.online_pharmacies.entity.orderDomain.OrderDTO;
import com.online_pharmacies.entity.orderDomain.OrderStatusDTO;
import com.online_pharmacies.entity.orderDomain.Orders;
import com.online_pharmacies.service.OrderItemsService;
import com.online_pharmacies.service.OrdersService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Wang
 * @since 2024-10-05
 */
@Api(tags = "订单管理接口")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController {
    private final OrdersService ordersService;

    @ApiOperation("创建订单")
    @PostMapping("/submit")
    public Result submit(@RequestBody OrderDTO orderDTO) throws InterruptedException {
        Integer orderId = ordersService.createOrder(orderDTO);
        if (orderId != null) {
            return Result.success(orderId);
        } else {
            return Result.fail("创建订单失败");
        }
    }
    @ApiOperation("支付订单")
    @PostMapping("/pay")
    public Result pay(@RequestParam String id) {
        return ordersService.payOrder(id) ? Result.success() : Result.fail("订单支付失败或已超时");
    }
    @ApiOperation("更新订单状态")
    @PutMapping("/updateStatus")
    public Result updates(@RequestBody OrderStatusDTO orderStatusDTO) {
      return  ordersService.updateStatus(orderStatusDTO)?Result.success("订单状态更新成功"):Result.fail();
    }

    @ApiOperation("根据id查询订单")
    @PostMapping("/list")
    public Result list(@RequestBody Map<String, Integer> params) {
        Integer userId = params.get("id");
        List<Orders> list = ordersService.listById(userId);
        // 倒序排序，最新的订单在第一位
        list.sort(Comparator.comparing(Orders::getOrderDate).reversed());
        // 返回结果
        return Result.success(list);
    }
    @ApiOperation("药品分类")
    @PostMapping("/listType")
    public Result listType(@RequestBody Orders orders) {

        List<Orders> list = ordersService.listType(orders);
        // 返回结果
        return Result.success(list);
    }

    @ApiOperation("查询地址")
    @PostMapping("/listAddress")
    public Result listAddress(@RequestBody Orders orders) {

        List<Orders> list = ordersService.listAddress(orders);
        // 返回结果
        return Result.success(list);
    }
    @ApiOperation("地址修改次数")
    @PostMapping("/listnumber")
    public Result listnumber(@RequestBody Orders orders) {

        List<Orders> list = ordersService.listNumber(orders);
        // 返回结果
        return Result.success(list);
    }
    @ApiOperation("修改地址")
    @PostMapping("changeAddress")
    public Result changeAddress(@RequestBody Orders orders) {
        // 修改地址前判断该订单是否超时
        // 1.获取当前时间
        LocalDateTime now = LocalDateTime.now();
        // 2.根据订单Id查询超时时间
        Orders orders1 = ordersService.getById(orders.getOrderId());
        Date expireTime =  orders1.getExpireTime();
        LocalDateTime expireDateTime = expireTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        // 3. 判断是否超时
        if (now.isAfter(expireDateTime)) {
            // 订单已经超时，返回失败信息
            return Result.fail("订单已超时，无法修改地址");
        }
        // 4. 订单未超时，执行修改地址操作
        boolean updateSuccess = ordersService.updateById(orders);
        return updateSuccess ? Result.success() : Result.fail("修改地址失败");
    }

    /*
     * 分页+模糊查询
     * */
    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query) {
        HashMap<Object, Object> param = query.getParam();
        String status = (String) param.get("status");
        String orderId = (String) param.get("orderId");
        //分页
        Page<Orders> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        //模糊查询
        LambdaQueryWrapper<Orders> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(status) && !"null".equals(status)) {
            lambdaQueryWrapper.like(Orders::getStatus, status);
        }
        if (StringUtils.isNotBlank(orderId) && !"null".equals(orderId)) {
            lambdaQueryWrapper.like(Orders::getOrderId, orderId);
        }
        // 获取最新的订单
        lambdaQueryWrapper.orderByDesc(Orders::getOrderDate);
        IPage<Orders> result = ordersService.pageC(page, lambdaQueryWrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }

    @ApiOperation("防止查询别人订单")
    @GetMapping("/orderdetail")
    public Result getOrderDetail(
            @RequestParam Integer orderId,
            @RequestParam int status,
            @RequestParam int userId){
        // 2. 查询订单用户Id
        Orders orders= ordersService.findUserId(orderId);
       if(orders == null){
           return Result.fail("订单不存在");
       }
        // 2. 验证权限（先验证用户ID，再验证状态）
        if (orders.getUserId() != userId) {
            return Result.fail("无权查看此订单");
        }
        // 3. 状态验证（如果需要）
        if (orders.getStatus() != status) {
            return Result.fail("订单状态不匹配");
        }
      return Result.success();
    }
}
