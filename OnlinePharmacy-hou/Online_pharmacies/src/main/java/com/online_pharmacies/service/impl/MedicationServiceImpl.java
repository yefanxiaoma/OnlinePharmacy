package com.online_pharmacies.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.online_pharmacies.entity.medicationDomian.Medication;
import com.online_pharmacies.mapper.MedicationMapper;
import com.online_pharmacies.service.MedicationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Wang
 * @since 2024-09-05
 */
@Service
public class MedicationServiceImpl extends ServiceImpl<MedicationMapper, Medication> implements MedicationService {
    @Autowired
    private MedicationMapper medicationMapper;

    @Override
    public IPage<Medication> pageC(Page<Medication> page, LambdaQueryWrapper<Medication> lambdaQueryWrapper) {
        return medicationMapper.pageC(page, lambdaQueryWrapper);
    }

    @Override
    public List<Medication> listById(Integer medicationId) {
        return medicationMapper.listById(medicationId);
    }

    @Override
    public IPage<Medication> hotPage(Page<Medication> page) {
        return medicationMapper.hotPage(page);
    }

    @Override
    public Map<Long, Integer> checkStock(List<Long> ids) {
        // 调用 Mapper 查询库存
        List<Medication> stockList = medicationMapper.getStockByIds(ids);

        // 将 List<Medication> 转换成 Map<Long, Integer>
        Map<Long, Integer> stockMap = new HashMap<>();
        for (Medication medication : stockList) {
            stockMap.put(Long.valueOf(medication.getId()), medication.getStockQuantity());
        }

        return stockMap;
    }

}
