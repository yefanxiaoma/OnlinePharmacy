package com.online_pharmacies.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.online_pharmacies.entity.userDomain.UserAddress;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Wang
 * @since 2024-09-24
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {

    List<UserAddress> listById(Integer userId);

    IPage<UserAddress> pageC(IPage<UserAddress> page, @Param(Constants.WRAPPER) Wrapper<UserAddress> wrapper);

    void updateIsDefaultFalseByUserId(Integer userId);
}
