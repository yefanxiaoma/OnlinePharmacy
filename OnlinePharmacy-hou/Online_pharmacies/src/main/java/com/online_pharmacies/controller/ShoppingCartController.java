package com.online_pharmacies.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.online_pharmacies.common.Result;
import com.online_pharmacies.entity.cartDomain.ShoppingCart;
import com.online_pharmacies.entity.medicationDomian.Medication;
import com.online_pharmacies.entity.userDomain.User;
import com.online_pharmacies.service.MedicationService;
import com.online_pharmacies.service.ShoppingCartService;
import com.online_pharmacies.utils.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Wang
 * @since 2024-10-02
 */
@RestController
@RequestMapping("/Cart")
@Api(tags = "购物车相关接口")
@RequiredArgsConstructor
public class ShoppingCartController {

   private final ShoppingCartService shoppingCartService;
   private final MedicationService medicationService;
   @Autowired
   private SecurityUtils securityUtils;

    @ApiOperation("添加商品到购物车")
    @PostMapping("/save")
    public Result saveCart(@RequestBody ShoppingCart shoppingcart){
        return shoppingCartService.save(shoppingcart)?Result.success():Result.fail();
    }
    @PostMapping("/findId")
    public Result findId(@RequestBody ShoppingCart shoppingcart){
        ShoppingCart currentCartItem = shoppingCartService.getByUserIdAndMedicationId(
                shoppingcart.getUserId().toString(), shoppingcart.getMedicationId().toString());
        if (currentCartItem != null) {
            return Result.success();
        }else {
            return Result.fail();
        }
    }
    @ApiOperation("更新购物车数据")
    @PostMapping("/update")
    public Result updateCart(@RequestBody ShoppingCart shoppingcart) {
        // 查询当前购物车中药品的数量
        ShoppingCart currentCartItem = shoppingCartService.getByUserIdAndMedicationId(
                shoppingcart.getUserId().toString(), shoppingcart.getMedicationId().toString());
        // 如果购物车中存在该药品
        if (currentCartItem != null) {
            // 获取当前数量和单价
            int currentQuantity = currentCartItem.getQuantity();
            BigDecimal totalPrice = currentCartItem.getPrice();
            // 计算新的数量和总价
            int newQuantity = currentQuantity + shoppingcart.getQuantity();
            BigDecimal newTotalPrice = totalPrice.multiply(BigDecimal.valueOf(newQuantity));
            // 更新数量和总价
            currentCartItem.setQuantity(newQuantity);
            currentCartItem.setTotalPrice(newTotalPrice);
            boolean updateSuccess = shoppingCartService.updateById(currentCartItem);
            return updateSuccess ? Result.success() : Result.fail();
        } else {
            return Result.fail();
        }
    }
    @ApiOperation("加载购物车数据")
    @GetMapping("/list")
    public Result list() {
        // 使用getCurrentUser获取用户信息
        User user = securityUtils.getCurrentUser();
        Integer userId = user.getId();

        LambdaQueryWrapper<ShoppingCart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShoppingCart::getUserId, userId);
        List<ShoppingCart> shoppingCarts = shoppingCartService.list(queryWrapper);
        if (shoppingCarts.isEmpty()) {
            return Result.success(Collections.emptyList());
        }
        // 获取药品ID列表
        List<Integer> medicationIds = shoppingCarts.stream()
                .map(ShoppingCart::getMedicationId)
                .collect(Collectors.toList());

        // 查询药品详细信息
        List<Medication> medications = medicationService.listByIds(medicationIds);
        // 4. 组合数据
        List<Map<String, Object>> result = shoppingCarts.stream()
                .filter(fav -> {
                    Medication med = medications.stream()
                            .filter(m -> m.getId().equals(fav.getMedicationId()))
                            .findFirst()
                            .orElse(null);
                    return med != null && !med.getDeleted();  // Only keep non-deleted medications
                })
                .map(fav -> {
                    Medication med = medications.stream()
                            .filter(m -> m.getId().equals(fav.getMedicationId()))
                            .findFirst()
                            .orElse(null);

                    Map<String, Object> item = new HashMap<>();
                    item.put("id", fav.getCartId());
                    item.put("quantity", fav.getQuantity());
                    item.put("totalPrice", fav.getTotalPrice());
                    item.put("medicationId", fav.getMedicationId());
                    item.put("medicationName", med.getName());
                    item.put("genericName", med.getGenericName());
                    item.put("image", med.getImage());
                    item.put("price", med.getPrice());
                    item.put("status", med.getStatus());
                    item.put("specification", med.getSpecification());
                    return item;
        }).collect(Collectors.toList());
        return Result.success(result);
    }
    @GetMapping("/delete")
    public Result delete(@RequestParam String id){
        return shoppingCartService.removeById(id)?Result.success():Result.fail();
    }
    @PostMapping("/deleteCarts")
    public Result deleteCart(@RequestBody List<String> ids){
        return shoppingCartService.removeBatchByIds(ids)?Result.success():Result.fail();
    }
}
