package com.finance.controller;

import com.finance.entity.Project;
import com.finance.entity.User;
import com.finance.entity.Equipment;
import com.finance.common.Result;
import com.finance.entity.Contract;
import com.finance.mapper.ProjectMapper;
import com.finance.mapper.ContractMapper;
import com.finance.service.EquipmentService;
import com.finance.service.LstmRentService;
import com.finance.service.ProjectService;
import com.finance.service.UserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Date;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/project")
public class ProjectController {

    @Resource
    private ProjectService projectService;

    @Resource
    private UserService userService;

    @Resource
    private EquipmentService equipmentService;

    @Resource
    private ProjectMapper projectMapper;

    @Resource
    private ContractMapper contractMapper;

    @Resource
    private LstmRentService lstmRentService;

    @Resource
    private com.finance.common.ProjectWebSocketHandler projectWebSocketHandler;

    @GetMapping("/selectProjectPage")
    public Result selectProjectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                     Project project) {
        PageInfo<Project> pageInfo = projectService.selectProjectPage(pageNum, pageSize, project);
        return Result.success(pageInfo);
    }

    // 这里可以根据需要添加 update 接口，因为审核逻辑需要更新项目状态
    @PutMapping("/update")
    public Result update(@RequestBody Project project) {
        projectService.updateById(project);

        // 如果状态更新为“已签订”，则自动生成合同，并锁定设备 & 扣减 condition
        if ("已签订".equals(project.getStatus())) {
            Project fullProject = projectMapper.selectProjects(new Project() {{ setProjectId(project.getProjectId()); }}).get(0);
            
            // 1. 获取设备并更新状态
            Equipment equipment = equipmentService.selectByEquipmentId(Integer.parseInt(fullProject.getEquipmentId()));
            if (equipment != null) {
                // 锁定设备 (flag=1 表示已租赁)
                equipment.setFlag(1);
                // 扣减 condition (按 term 期数扣减)
                int newCondition = (equipment.getCondition() != null ? equipment.getCondition() : 100) - fullProject.getTerm();
                equipment.setCondition(Math.max(0, newCondition)); // 确保不为负数
                equipmentService.updateEquipment(equipment);
            }

            // 2. 自动生成合同
            // 获取 LSTM 预测的租金
            Double predictedRent = lstmRentService.getPredictedRent(project.getProjectId());
            
            Contract contract = new Contract();
            contract.setProjectId(fullProject.getProjectId());
            contract.setTerm(fullProject.getTerm());
            contract.setRent(predictedRent); // 使用 LSTM 预测的租金
            
            // 计算利息: (rent * term - 项目价格) / 项目价格
            double rent = predictedRent;
            int term = fullProject.getTerm();
            double projectPrice = fullProject.getPrice();
            double interest = (rent * term - projectPrice) / projectPrice;
            
            contract.setInterest(interest);
            contract.setStatus("待放款");
            contract.setUserId(fullProject.getUserId());
            contract.setWorkerId(fullProject.getWorkerId());
            contract.setTime(new Date()); // 设置当前系统时间
            contract.setPaidTerm(0); // 初始化已还期数为0
            contract.setIsDefault(0); // 初始化违约标记为0
            
            contractMapper.insert(contract);

            // 3. 通知财务人员有新的待办放款
            projectWebSocketHandler.sendToAllWorkers("refreshTodo");
        }
        
        return Result.success();
    }

    @PutMapping("/approve")
    public Result approve(@RequestBody Project project) {
        // 1. 更新项目状态为已审核
        project.setStatus("已审核");
        projectService.updateById(project);

        // 2. 通知业务人员有新的待办项目
        projectWebSocketHandler.sendToAllWorkers("refreshTodo");
        return Result.success();
    }

    @PutMapping("/reject")
    public Result reject(@RequestBody Project project) {
        // 1. 更新项目状态为已驳回，并设置驳回原因
        project.setStatus("已驳回");
        project.setDescription("当前用户评分不够，请还清项目贷款");
        projectService.updateById(project);

        // 2. 通知业务人员刷新
        projectWebSocketHandler.sendToAllWorkers("refreshTodo");
        return Result.success();
    }
}
