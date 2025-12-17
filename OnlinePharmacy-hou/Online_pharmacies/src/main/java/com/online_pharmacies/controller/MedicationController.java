package com.online_pharmacies.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.online_pharmacies.common.HotPageParam;
import com.online_pharmacies.common.QueryPageParam;
import com.online_pharmacies.common.Result;
import com.online_pharmacies.entity.medicationDomian.Medication;
import com.online_pharmacies.entity.userDomain.User;
import com.online_pharmacies.service.MedicationService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Wang
 * @since 2024-09-05
 */
@RestController
@RequestMapping("/medication")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;
    private final RedisTemplate<String, Object> redisTemplate;

    /*
     * 分页+模糊查询
     * */
    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query) {
        HashMap<Object, Object> param = query.getParam();
        String name = (String) param.get("name");

        // 构建Redis缓存key，包含查询条件和分页参数
        String cacheKey = buildCacheKey(query, name);

        // 尝试从Redis获取缓存数据
        Result cachedResult = (Result) redisTemplate.opsForValue().get(cacheKey);
        if (cachedResult != null) {
            return cachedResult;
        }

        // 分页
        Page<Medication> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());

        // 模糊查询
        LambdaQueryWrapper<Medication> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(name) && !"null".equals(name)) {
            lambdaQueryWrapper.like(Medication::getName, name);
        }

        // 手动过滤 deleted = 1 的数据（只查询未删除的）
        lambdaQueryWrapper.eq(Medication::getDeleted, 0);

        IPage<Medication> result = medicationService.pageC(page, lambdaQueryWrapper);

        // 构建返回结果
        Result finalResult = Result.success(result.getRecords(), result.getTotal());

        // 将结果存入Redis，设置过期时间（例如5分钟）
        redisTemplate.opsForValue().set(cacheKey, finalResult, 5, TimeUnit.MINUTES);

        return finalResult;
    }

    // 构建Redis缓存key的方法
    private String buildCacheKey(QueryPageParam query, String name) {
        StringBuilder keyBuilder = new StringBuilder("medication:list:");
        keyBuilder.append("pageNum=").append(query.getPageNum())
                .append(":pageSize=").append(query.getPageSize());

        if (StringUtils.isNotBlank(name) && !"null".equals(name)) {
            keyBuilder.append(":name=").append(name);
        }

        return keyBuilder.toString();
    }
    @PostMapping("/list")
    public Result list(@RequestBody Map<String, Integer> params) {
        Integer medicationId = params.get("id");
        List<Medication> list = medicationService.listById(medicationId);
        // 返回结果
        return Result.success(list);
    }
    @PostMapping("/save")
    public Result save(@RequestBody Medication medication){

         boolean result = medicationService.save(medication);
        if (result) {
            // 2. 再删除相关的缓存
            clearRelatedCache();

            // 3. 延迟双删，防止并发问题
            delayClearCache();
        }
        return result ? Result.success() : Result.fail();
    }
    @PostMapping("/update")
    public Result update(@RequestBody Medication medication){
        //1.先更新数据库
        boolean res = medicationService.updateById(medication);
        System.out.println(res);
        //2.再更新缓存
        if (res){
            // 2. 再删除相关的缓存
            clearRelatedCache();
            // 4. 可选：延迟双删
            delayClearCache();
        }
        return res ? Result.success() : Result.fail();
    }
    @GetMapping("/delete")
    public Result delete(@RequestParam String id){
        // 1. 先删除数据库记录
        boolean result = medicationService.removeById(id);

        if (result) {
            // 2. 再删除相关的缓存
            clearRelatedCache();
            // 4. 可选：延迟双删
            delayClearCache();
        }

        return result ? Result.success() : Result.fail();
    }
    /**
     * 清除所有相关的列表缓存
     */
    private void clearRelatedCache() {
        // 清除所有以 "medication:list:" 开头的缓存
        Set<String> keys = redisTemplate.keys("medication:list:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
    /**
     * 延迟双删 - 通用的延迟清除方法
     */
    private void delayClearCache() {
        new Thread(() -> {
            try {
                // 延迟500毫秒
                Thread.sleep(500);
                clearRelatedCache();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    @ApiOperation("热门商品")
    @PostMapping("/hotPage")
    public Result hotPage(@RequestBody HotPageParam hotPageParam){
        //分页
        Page<Medication> page = new Page<>();
        page.setCurrent(hotPageParam.getHotNum());
        page.setSize(hotPageParam.getHotSize());
        IPage<Medication> result = medicationService.hotPage(page);
        return Result.success(result.getRecords(), result.getTotal());
    }
    @GetMapping("/listall")
    public Result listall(){
        List<Medication> list = medicationService.list();
        return Result.success(list);
    }
    @ApiOperation("库存检查")
    @PostMapping("/checkquantity")
    public Result checkQuantity(@RequestBody List<Long> ids){
        // 调用服务层检查库存
        Map<Long, Integer> stockMap = medicationService.checkStock(ids);

        // 返回库存信息
        return Result.success(stockMap);
    }
}
