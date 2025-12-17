package com.online_pharmacies.service.impl;

import com.online_pharmacies.entity.medicationDomian.Medication;
import com.online_pharmacies.entity.cartDomain.ShoppingCart;
import com.online_pharmacies.mapper.ShoppingCartMapper;
import com.online_pharmacies.service.ShoppingCartService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Wang
 * @since 2024-10-02
 */
@Service
@RequiredArgsConstructor
public class ShoppingCartServiceImpl extends ServiceImpl<ShoppingCartMapper, ShoppingCart> implements ShoppingCartService {

    private final ShoppingCartMapper shoppingcartMapper;

    @Override
    public ShoppingCart getByUserIdAndMedicationId(String userId, String medicationId) {
        return shoppingcartMapper.findById(userId,medicationId);
    }
}
