package com.finance.mapper;

import com.finance.entity.Equipment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface EquipmentMapper {
     List<Equipment>selectAll(Equipment equipment);
     List<Equipment> selectEquipments(Equipment equipment);
     void insertEquipment(Equipment equipment);
     void updateByEquipmentId(Equipment equipment);
     @Select("select * from `equipment` where equipment_id = #{equipmentId}")
     Equipment selectByEquipmentId(Integer equipmentId);

     @Delete("delete from `equipment` where equipment_id = #{equipmentId}")
     void deleteByEquipmentId(Integer equipmentId);
}
