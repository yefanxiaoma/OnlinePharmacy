package com.online_pharmacies.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.online_pharmacies.common.QueryPageParam;
import com.online_pharmacies.common.Result;
import com.online_pharmacies.entity.userDomain.User;
import com.online_pharmacies.entity.userDomain.UserAddress;
import com.online_pharmacies.service.UserAddressService;
import com.online_pharmacies.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Wang
 * @since 2024-09-24
 */
@Slf4j
@RestController
@RequestMapping("/userAddress")
@RequiredArgsConstructor
public class UserAddressController {
    private final UserAddressService userAddressService;
    private final UserService userService;

    @PostMapping("/saveAddress")
    public Result doSave(@RequestBody UserAddress userAddress){
        // 1.获取当前用户的id
        Integer userId = userAddress.getUserId();
        // 2.如果传来的地址设置为默认地址 (isDefault == true)
        if (userAddress.getIsDefault() != null && userAddress.getIsDefault()) {
            // 将该用户的所有其他地址的 isDefault 设置为 false
            userAddressService.updateAllAddressesToNotDefault(userId);
        }
        // 3.保存新地址
       return userAddressService.save(userAddress)?Result.success():Result.fail();
 }
    @PostMapping("/updateAddress")
    public Result doMod(@RequestBody UserAddress userAddress){
        // 1.获取当前用户的id
        Integer userId = userAddress.getUserId();
        // 2.如果传来的地址设置为默认地址 (isDefault == true)
        if (userAddress.getIsDefault() != null && userAddress.getIsDefault()) {
            // 将该用户的所有其他地址的 isDefault 设置为 false
            userAddressService.updateAllAddressesToNotDefault(userId);
        }
        // 3.保存新地址
        return userAddressService.updateById(userAddress)?Result.success():Result.fail();
    }
    @GetMapping("/deleteAddress")
    public Result delete(@RequestParam String id){
        // 1. 校验地址是否存在且属于当前用户
        UserAddress address = userAddressService.getById(id);
        if (address == null || address.getDeleted().equals(Boolean.TRUE)) {
            return Result.fail("地址不存在或已被删除");
        }

        // 2. 执行逻辑删除
        boolean success = userAddressService.lambdaUpdate()
                .set(UserAddress::getDeleted, 1)
                .set(UserAddress::getIsDefault,0)
                .set(UserAddress::getUpdateTime, LocalDateTime.now())
                .eq(UserAddress::getId, id)
                .update();
        return success ? Result.success() : Result.fail("删除失败");

    }
    @PostMapping("/list")
    public Result list(@RequestBody Map<String, Integer> params) {
        Integer userId = params.get("id");
        List<UserAddress> list = userAddressService.listById(userId);
        // 返回结果
        return Result.success(list);
    }
    /*
    * 检查手机号是否被绑定*/
    @GetMapping("/findByPhone")
    public Result findByPhone(@RequestParam String phone){
        List<User> list = userService.lambdaQuery().eq(User::getPhone,phone).list();
        return !list.isEmpty() ?Result.success(list):Result.fail();
    }
    /*
     * 分页+模糊查询
     * */
    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query){
        HashMap<Object,Object> param = query.getParam();
        String name = (String)param.get("name");
        //分页
        Page<UserAddress> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        //模糊查询
        LambdaQueryWrapper<UserAddress> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(StringUtils.isNotBlank(name) && !"null".equals(name)) {
            lambdaQueryWrapper.like(UserAddress::getUsername, name);
        }
        IPage<UserAddress> result = userAddressService.pageC(page,lambdaQueryWrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }
}
