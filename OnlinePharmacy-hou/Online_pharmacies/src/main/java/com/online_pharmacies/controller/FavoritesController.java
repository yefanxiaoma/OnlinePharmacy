package com.online_pharmacies.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.online_pharmacies.common.Result;
import com.online_pharmacies.entity.favoritesDomain.Favorites;
import com.online_pharmacies.entity.medicationDomian.Medication;
import com.online_pharmacies.service.FavoritesService;
import com.online_pharmacies.service.MedicationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 药品收藏表 前端控制器
 * </p>
 *
 * @author Wang
 * @since 2025-04-05
 */
@Api(tags = "收藏药品相关接口")
@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoritesController {
  private final FavoritesService favoritesService;
  private final MedicationService medicationService;

  @ApiOperation("添加/取消收藏")
  @PostMapping("/toggle")
  public Result toggleFavorite(@RequestBody Favorites favorites){
    return favoritesService.toggleFavorite(favorites)?Result.success():Result.fail();
  }
  @ApiOperation("取消收藏药品")
  @DeleteMapping("/remove/{id}")
  public Result removeFavorite(@PathVariable Integer id){
    return favoritesService.removeById(id)?Result.success():Result.fail();
  }
  @ApiOperation("获取用户收藏列表")
  @GetMapping("/list")
  public Result getFavoriteList(@RequestParam Integer userId) {
    // 1. 查询收藏记录
    LambdaQueryWrapper<Favorites> queryWrapper = new LambdaQueryWrapper<>();
    queryWrapper.eq(Favorites::getUserId, userId)
            .orderByDesc(Favorites::getCreateTime);

    List<Favorites> favorites = favoritesService.list(queryWrapper);

    if (favorites.isEmpty()) {
      return Result.success(Collections.emptyList());
    }

    // 2. 获取药品ID列表
    List<Integer> medicationIds = favorites.stream()
            .map(Favorites::getMedicationId)
            .collect(Collectors.toList());

    // 3. 查询药品详细信息
    List<Medication> medications = medicationService.listByIds(medicationIds);

    // 4. 组合数据
    List<Map<String, Object>> result = favorites.stream().map(fav -> {
      Medication med = medications.stream()
              .filter(m -> m.getId().equals(fav.getMedicationId()))
              .findFirst()
              .orElse(null);

      Map<String, Object> item = new HashMap<>();
      item.put("id", fav.getId());
      item.put("medicationId", fav.getMedicationId());
      item.put("createTime", fav.getCreateTime());

      if (med != null) {
        item.put("medicationName", med.getName());
        item.put("genericName", med.getGenericName());
        item.put("image", med.getImage());
        item.put("price", med.getPrice());
        item.put("status",med.getStatus());
        item.put("specification", med.getSpecification());
        item.put("deleted", med.getDeleted());
      }

      return item;
    }).collect(Collectors.toList());

    return Result.success(result);
  }
  @ApiOperation("检查是否已收藏")
  @GetMapping("/check")
  public Result checkFavorite(@RequestParam Integer userId, @RequestParam Integer medicationId){
    // 使用 LambdaQueryWrapper 构建查询条件
    LambdaQueryWrapper<Favorites> queryWrapper = new LambdaQueryWrapper<>();
    queryWrapper.eq(Favorites::getUserId, userId)
            .eq(Favorites::getMedicationId, medicationId);

    // 使用 selectCount 方法查询符合条件的记录数
    int count = (int) favoritesService.count(queryWrapper);
    return Result.success(count>0);
  }
}
