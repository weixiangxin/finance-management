package com.finance.service;

import com.finance.entity.Equipment;
import com.finance.exception.CustomerException;
import com.finance.mapper.EquipmentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentService {
    @Resource
    EquipmentMapper equipmentMapper;

    public PageInfo<Equipment> selectEquipmentPage(Integer pageNum, Integer pageSize, Equipment equipment) {
        PageHelper.startPage(pageNum, pageSize);
        List<Equipment> equipments = equipmentMapper.selectEquipments(equipment);
        return new PageInfo<>(equipments);
    }

    public void addEquipment(Equipment equipment) {
        Equipment dbEquipment =equipmentMapper.selectByEquipmentId(equipment.getEquipmentId());
        if (dbEquipment!=null){
            throw new CustomerException("设备已存在，添加失败");
        }
        equipmentMapper.insertEquipment(equipment);
    }

    public void updateEquipment(Equipment equipment) {
        equipmentMapper.updateByEquipmentId(equipment);
    }

    public void deleteEquipment(Integer equipmentId) {
        equipmentMapper.deleteByEquipmentId(equipmentId);
    }

    public void deleteEquipmentBatch(List<Equipment> equipments) {
        for (Equipment equipment : equipments) {
            this.deleteEquipment(equipment.getEquipmentId());
        }
    }

    public List<Equipment> selectAll(Equipment equipment) {
        return equipmentMapper.selectAll(equipment);
    }


    public Equipment selectByEquipmentId(Integer id) {
        return equipmentMapper.selectByEquipmentId(id);
    }
}