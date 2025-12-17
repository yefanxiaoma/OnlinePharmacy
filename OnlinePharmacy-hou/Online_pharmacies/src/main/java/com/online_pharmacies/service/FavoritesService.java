package com.online_pharmacies.service;

import com.online_pharmacies.entity.favoritesDomain.Favorites;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 药品收藏表 服务类
 * </p>
 *
 * @author Wang
 * @since 2025-04-05
 */
public interface FavoritesService extends IService<Favorites> {

    boolean toggleFavorite(Favorites favorites);
}
