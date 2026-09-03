package com.finance.controller;

import com.finance.common.ProjectWebSocketHandler;
import com.finance.common.Result;
import com.finance.entity.Equipment;
import com.finance.entity.Project;
import com.finance.entity.User;
import com.finance.entity.Worker;
import com.finance.mapper.ContractMapper;
import com.finance.mapper.ProjectMapper;
import com.finance.service.EquipmentService;
import com.finance.service.ProjectService;
import com.finance.service.UserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    UserService userService;
    @Resource
    EquipmentService equipmentService;
    @Resource
    ProjectService projectService;
    @Resource
    ProjectMapper projectMapper;
    @Resource
    ContractMapper contractMapper;
    @Resource
    private ProjectWebSocketHandler projectWebSocketHandler;

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable String id) {
        User user = userService.selectByUserId(id);
        return Result.success(user);
    }

    //更新user信息
    @PutMapping("/updateUser")
    public Result updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success("用户信息更新成功");
    }
    @PutMapping("/updatePersonInfo")
    public Result updatePersonInfo(@RequestBody User user) {
        userService.submitAudit(user);
        return Result.success();
    }

    @PutMapping("/audit")
    public Result audit(@RequestBody User user) {
        userService.auditUser(user);
        return Result.success();
    }

    @PostMapping("/addUser")
    public Result addUser(@RequestBody User user) {
        userService.addUser(user);
        return Result.success("用户添加成功");
    }

    //删除user信息
    @DeleteMapping("/deleteUser/{userId}")
    public Result deleteUser(@PathVariable String userId) {
        userService.deleteUser(userId);
        return Result.success("用户删除成功");
    }
    //批量删除user信息
    @DeleteMapping("/deleteUserBatch")
    public Result deleteUserBatch(@RequestBody List<User> users) {
        userService.deleteUserBatch(users);
        return Result.success("用户删除成功");
    }
    //分页查询用户
    @GetMapping("/selectUserPage")
    public Result selectUserPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             User user) {
        PageInfo<User> pageInfo = userService.selectUserPage(pageNum, pageSize, user);
        return Result.success(pageInfo);  // 返回的是分页的对象
    }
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
    //分页查询设备 (仅展示可用设备: flag=0)
    @GetMapping("/selectEquipmentPage")
    public Result selectEquipmentPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      Equipment equipment) {
        // 设置默认只查询未锁定的设备
        if (equipment.getFlag() == null) {
            equipment.setFlag(0);
        }
        PageInfo<Equipment> pageInfo = equipmentService.selectEquipmentPage(pageNum, pageSize, equipment);
        return Result.success(pageInfo);  // 返回的是分页的对象
    }
    @GetMapping("/getBMList")
    public Result getBMList() {
        List<Worker> bmList =userService.selectBMList();
        return Result.success(bmList);
    }
    // UserController.java
    @PostMapping("/addProject")
    public Result addProject(@RequestBody Project project) {
        // 0. 校验设备是否可用
        if (project.getEquipmentId() != null) {
            Equipment equipment = equipmentService.selectByEquipmentId(Integer.parseInt(project.getEquipmentId()));
            if (equipment != null && equipment.getFlag() != null && equipment.getFlag() == 1) {
                return Result.error("该设备已被锁定或租赁，请选择其他设备");
            }
        }

        // 1. 先保存project
        userService.addProject(project);

        // 2. 获取要推送的workerId
        String workerId = project.getWorkerId();
        System.out.println("【addProject】保存成功，准备推送：workerId=" + workerId);

        // 3. 推送消息给具体业务员
        if (workerId != null && !workerId.isEmpty()) {
            String message = "{\"type\":\"project_add\",\"projectId\":\"" + project.getProjectId() + "\"}";
            projectWebSocketHandler.sendMessageToWorker(workerId, message);
        } else {
            System.out.println("【addProject】推送失败：workerId为空");
            return Result.error("业务员ID不能为空");
        }

        // 4. 同时通知相关人员刷新
        projectWebSocketHandler.sendToAllWorkers("refreshTodo");

        return Result.success("项目添加成功");
    }
    //分页查询设备
    @GetMapping("/selectProjectPage")
    public Result selectProjectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      Project project) {
        PageInfo<Project> pageInfo = projectService.selectProjectPage(pageNum, pageSize,project );
        return Result.success(pageInfo);  // 返回的是分页的对象
    }

    @PutMapping("/reduceDefaultsScore")
    public Result reduceDefaultsScore(@RequestBody java.util.Map<String, Object> params) {
        String userId = (String) params.get("userId");
        Double amount = Double.valueOf(params.get("amount").toString());
        String reason = params.getOrDefault("reason", "逾期/违约扣分").toString();
        userService.reduceDefaultsScore(userId, amount, reason);
        
        // 催收/违约通知用户
        if (params.containsKey("contractId")) {
            Integer contractId = (Integer) params.get("contractId");
            // 更新合同违约标记
            com.finance.entity.Contract contract = new com.finance.entity.Contract();
            contract.setContractId(contractId);
            contract.setIsDefault(1);
            userService.updateContract(contract);
            
            // 发送WebSocket通知用户
            String userMessage = "{\"type\":\"default_notification\",\"contractId\":" + contractId + "}";
            projectWebSocketHandler.sendMessageToWorker(userId, userMessage); // 这里的 workerId 在处理器中通用
        }

        // 无论点击催收还是二次催收，都通知风控人员 (worker001)
        String workerId = "worker001";
        String message = "{\"type\":\"overdue_default\",\"userId\":\"" + userId + "\",\"amount\":" + amount + ",\"reason\":\"" + reason + "\"}";
        projectWebSocketHandler.sendMessageToWorker(workerId, message);
        
        return Result.success();
    }

    @PutMapping("/increaseDefaultsScore")
    public Result increaseDefaultsScore(@RequestBody java.util.Map<String, Object> params) {
        String userId = (String) params.get("userId");
        Double amount = Double.valueOf(params.get("amount").toString());
        String reason = params.getOrDefault("reason", "还款奖励积分").toString();
        userService.increaseDefaultsScore(userId, amount, reason);
        return Result.success();
    }

    @GetMapping("/scoreLogs")
    public Result selectScoreLogs() {
        return Result.success(userService.selectAllScoreLogs());
    }

    @PutMapping("/submitApply")
    public Result submitApply(@RequestBody User user) {
        // 更新用户的 attach 字段，暂存申请信息
        userService.updateUser(user);
        
        // 通知相关人员刷新
        projectWebSocketHandler.sendToAllWorkers("refreshTodo");
        return Result.success();
    }

    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable String userId) {
        return Result.success(userService.selectByUserId(userId));
    }

    @GetMapping("/selectApplyUserPage")
    public Result selectApplyUserPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        // 获取所有用户，然后在内存中过滤包含 MONEY_APPLY 的用户（简单实现）
        PageInfo<User> pageInfo = userService.selectUserPage(pageNum, 1000, new User());
        List<User> allUsers = pageInfo.getList();
        List<User> applyUsers = allUsers.stream()
                .filter(u -> u.getAttach() != null && u.getAttach().contains("MONEY_APPLY"))
                .toList();
        
        PageInfo<User> result = new PageInfo<>(applyUsers);
        return Result.success(result);
    }
    @GetMapping("/getStatistics/{userId}")
    public Result getStatistics(@PathVariable String userId) {
        Map<String, Object> stats = new HashMap<>();

        // 1. 项目统计 (按状态)
        List<Project> userProjects = projectMapper.selectProjects(new Project() {{ setUserId(userId); }});
        stats.put("totalProjects", userProjects.size());
        Map<String, Long> projectStatusCount = userProjects.stream()
                .collect(Collectors.groupingBy(Project::getStatus, Collectors.counting()));
        stats.put("projectStatusCount", projectStatusCount);

        // 2. 租金统计 (总租金 & 每月租金)
        List<com.finance.entity.Contract> userContracts = contractMapper.selectAll(new com.finance.entity.Contract() {{ setUserId(userId); }});
        // 总租金 = 所有期数的租金之和 (rent * term)
        double totalRent = userContracts.stream()
                .mapToDouble(c -> c.getRent() * c.getTerm())
                .sum();
        stats.put("totalRent", totalRent);

        // 每月总租金 (简单处理：所有生效合同的月租金之和)
        double monthlyRent = userContracts.stream()
                .filter(c -> "已生效".equals(c.getStatus()) || "放款中".equals(c.getStatus()))
                .mapToDouble(com.finance.entity.Contract::getRent)
                .sum();
        stats.put("monthlyRent", monthlyRent);

        // 3. 已租借设备数量 (状态为 '已签订' 的项目)
        long rentedEquipments = userProjects.stream()
                .filter(p -> "已签订".equals(p.getStatus()))
                .count();
        stats.put("rentedEquipments", rentedEquipments);

        return Result.success(stats);
    }

    @PutMapping("/auditApply")
    public Result auditApply(@RequestBody java.util.Map<String, Object> params) {
        String userId = (String) params.get("userId");
        String status = (String) params.get("status"); // "已通过" or "已拒绝"
        String reason = (String) params.getOrDefault("reason", "");
        
        User user = userService.selectByUserId(userId);
        if (user == null || user.getAttach() == null) {
            return Result.error("未找到申请信息");
        }

        try {
            // 解析申请信息
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.Map<String, Object> applyInfo = mapper.readValue(user.getAttach(), new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String, Object>>() {});
            
            if ("已通过".equals(status)) {
                // 更新资金
                Double newMoney = Double.valueOf(applyInfo.get("newMoney").toString());
                user.setMoney(newMoney);
                user.setAttach(""); // 审核完清空申请状态
                userService.updateUser(user);
                
                // 审核完通知前端更新
                projectWebSocketHandler.sendToAllWorkers("refreshTodo");
                return Result.success("审核通过，资金已更新");
            } else {
                // 拒绝申请
                applyInfo.put("status", "已拒绝");
                applyInfo.put("reason", reason);
                user.setAttach(mapper.writeValueAsString(applyInfo));
                userService.updateUser(user);
                
                // 审核完通知前端更新
                projectWebSocketHandler.sendToAllWorkers("refreshTodo");
                return Result.success("申请已拒绝");
            }
        } catch (Exception e) {
            return Result.error("解析申请信息失败");
        }
    }
}
