package com.online_pharmacies.mapper;

import com.online_pharmacies.entity.favoritesDomain.Favorites;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 药品收藏表 Mapper 接口
 * </p>
 *
 * @author Wang
 * @since 2025-04-05
 */
@Mapper
public interface FavoritesMapper extends BaseMapper<Favorites> {

}
