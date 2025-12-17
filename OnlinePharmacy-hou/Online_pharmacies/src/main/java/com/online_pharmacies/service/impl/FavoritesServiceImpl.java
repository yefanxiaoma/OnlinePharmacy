package com.online_pharmacies.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.online_pharmacies.common.Result;
import com.online_pharmacies.entity.favoritesDomain.Favorites;
import com.online_pharmacies.mapper.FavoritesMapper;
import com.online_pharmacies.service.FavoritesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 药品收藏表 服务实现类
 * </p>
 *
 * @author Wang
 * @since 2025-04-05
 */
@Service
public class FavoritesServiceImpl extends ServiceImpl<FavoritesMapper, Favorites> implements FavoritesService {

    @Override
    public boolean toggleFavorite(Favorites favorites) {
        LambdaQueryWrapper<Favorites> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Favorites::getUserId, favorites.getUserId())
                .eq(Favorites::getMedicationId, favorites.getMedicationId());

        // 检查是否已收藏
        boolean exists = this.count(queryWrapper) > 0;

        if (exists) {
            // 取消收藏
            this.remove(queryWrapper);
        } else {
            // 添加收藏
            Favorites favorite = new Favorites();
            favorite.setUserId(favorites.getUserId());
            favorite.setMedicationId(favorites.getMedicationId());
            this.save(favorite);
        }
        return true;
    }
}
