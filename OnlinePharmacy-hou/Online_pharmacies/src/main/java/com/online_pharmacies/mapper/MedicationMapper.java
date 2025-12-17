package com.online_pharmacies.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.online_pharmacies.entity.medicationDomian.Medication;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author Wang
 * @since 2024-09-05
 */
@Mapper
public interface MedicationMapper extends BaseMapper<Medication> {

    IPage<Medication> pageC(IPage<Medication> page, @Param(Constants.WRAPPER) Wrapper<Medication> wrapper);

    List<Medication> listById(Integer medicationId);

    IPage<Medication> hotPage(IPage<Medication> page);

    List<Medication> getStockByIds(List<Long> ids);

    List<Medication> selectMedicationsByIds(@Param("ids") List<Long> ids);
    @Update("UPDATE medication SET stock_quantity = stock_quantity - #{quantity} " +
            "WHERE id = #{id} AND stock_quantity >= #{quantity}")
    int deductStock(@Param("id") Integer id, @Param("quantity") Integer quantity);
}
