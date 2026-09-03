package com.finance.controller;

import com.finance.common.Result;
import com.finance.entity.Equipment;
import com.finance.service.EquipmentService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/equipment")
public class EquipmentController {
    @Resource
    EquipmentService equipmentService;
    //更新equipment信息
    @PutMapping("/updateEquipment")
    public Result updateEquipment(@RequestBody Equipment equipment) {
        equipmentService.updateEquipment(equipment);
        return Result.success("设备信息更新成功");
    }
    //添加equipment信息
    @PostMapping("/addEquipment")
    public Result addEquipment(@RequestBody Equipment equipment) {
        equipmentService.addEquipment(equipment);
        return Result.success("设备添加成功");
    }

    //删除equipment信息
    @DeleteMapping("/deleteEquipment/{equipmentId}")
    public Result deleteEquipment(@PathVariable Integer equipmentId) {
        equipmentService.deleteEquipment(equipmentId);
        return Result.success("用户删除成功");
    }
    //批量删除equipment信息
    @DeleteMapping("/deleteEquipmentBatch")
    public Result deleteEquipmentBatch(@RequestBody List<Equipment> equipments) {
        equipmentService.deleteEquipmentBatch(equipments);
        return Result.success("用户删除成功");
    }
    @GetMapping("/selectById/{equipmentId}")
    public Result selectById(@PathVariable Integer equipmentId) {
        Equipment equipment = equipmentService.selectByEquipmentId(equipmentId);
        return Result.success(equipment);
    }

    //分页查询设备
    @GetMapping("/selectEquipmentPage")
    public Result selectEquipmentPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                 Equipment equipment) {
        PageInfo<Equipment> pageInfo = equipmentService.selectEquipmentPage(pageNum, pageSize, equipment);
        return Result.success(pageInfo);  // 返回的是分页的对象
    }

}
