package com.finance.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.finance.common.Result;
import com.finance.entity.Contract;
import com.finance.entity.Equipment;
import com.finance.entity.Project;
import com.finance.entity.User;
import com.finance.entity.Worker;
import com.finance.mapper.AdminMapper;
import com.finance.mapper.ContractMapper;
import com.finance.mapper.ProjectMapper;
import com.finance.service.AdminService;
import com.finance.service.EquipmentService;
import com.finance.service.ProjectService;
import com.finance.service.UserService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Resource
    AdminService adminService;
    @Resource
    UserService userService;
    @Resource
    EquipmentService equipmentService;
    @Resource
    ProjectService projectService;
    @Resource
    AdminMapper adminMapper;
    @Resource
    ContractMapper contractMapper;
    @Resource
    ProjectMapper projectMapper;
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable String id) {
        Worker worker = adminService.selectByWorkerId(id);
        return Result.success(worker);
    }

    //更新worker信息
    @PutMapping("/updateWorker")
    public Result updateWorker(@RequestBody Worker worker) {
        adminService.updateWorker(worker);
        return Result.success("用户信息更新成功");
    }
    @PutMapping("/updatePersonInfo")
    public Result updatePersonInfo(@RequestBody Worker worker) {
        adminService.submitAudit(worker);
        return Result.success();
    }

    @PutMapping("/audit")
    public Result audit(@RequestBody Worker worker) {
        adminService.auditWorker(worker);
        return Result.success();
    }

    //添加worker信息
    @PostMapping("/addWorker")
    public Result addWorker(@RequestBody Worker worker) {
        adminService.addWorker(worker);
        return Result.success("用户添加成功");
    }

    //删除worker信息
    @DeleteMapping("/deleteWorker/{workerId}")
    public Result deleteWorker(@PathVariable String workerId) {
        adminService.deleteWorker(workerId);
        return Result.success("用户删除成功");
    }
    //批量删除worker信息
    @DeleteMapping("/deleteWorkerBatch")
    public Result deleteWorkerBatch(@RequestBody List<Worker> workers) {
        adminService.deleteWorkerBatch(workers);
        return Result.success("用户删除成功");
    }
    //分页查询用户
    @GetMapping("/selectWorkerPage")
    public Result selectWorkerPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Worker worker) {
        PageInfo<Worker> pageInfo = adminService.selectWorkerPage(pageNum, pageSize, worker);
        return Result.success(pageInfo);  // 返回的是分页的对象
    }
    /**
     * 数据导出
     */
    @GetMapping("/exportWorker")
    public void exportWorker(Worker worker, HttpServletResponse response) throws Exception {
        String ids = worker.getIds();
        if (StrUtil.isNotBlank(ids)) {
            String[] idsArr = ids.split(",");
            worker.setIdsArr(idsArr);
        }
        // 1. 拿到所有数据
        List<Worker> list = adminService.selectAll(worker);
        // 2. 构建Writer对象
        ExcelWriter writer = ExcelUtil.getWriter(true);
        // 3. 设置中文表头
        writer.addHeaderAlias("workerId", "账号");
        writer.addHeaderAlias("name", "名称");
        writer.addHeaderAlias("phone", "电话");
        writer.addHeaderAlias("department", "部门");
        // 默认的，未添加alias的属性也会写出，如果想只写出加了别名的字段，可以调用此方法排除之
        writer.setOnlyAlias(true);
        // 4. 写出数据到writer
        writer.write(list);
        // 5. 设置输出的文件的名称以及输出流的头信息
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName = URLEncoder.encode("管理员信息", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
        // 6. 写出到输出流 并关闭 writer
        ServletOutputStream os = response.getOutputStream();
        writer.flush(os);
        writer.close();
        os.close();
    }
    /**
     * 批量导入
     */
    @PostMapping("/importWorker")
    public Result importWorker(MultipartFile file) throws Exception {
        //  1. 拿到输入流 构建 reader
        InputStream inputStream = file.getInputStream();
        ExcelReader reader = ExcelUtil.getReader(inputStream);
        //  2. 通过Reader 读取 excel 里面的数据
        reader.addHeaderAlias("账号", "workerId");
        reader.addHeaderAlias("名称", "name");
        reader.addHeaderAlias("电话", "phone");
        reader.addHeaderAlias("部门", "department");
        List<Worker> list = reader.readAll(Worker.class);
        // 3. 将数据写到数据库
        for (Worker worker : list) {
            worker.setRole("worker");
            adminService.addWorker(worker);
        }
        return Result.success();
    }
    @PutMapping("/updateUser")
    public Result updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success("用户信息更新成功");
    }
    //添加user信息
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
    @GetMapping("/exportUser")
    public void exportUser(User user, HttpServletResponse response) throws Exception {
        String ids = user.getIds();
        if (StrUtil.isNotBlank(ids)) {
            String[] idsArr = ids.split(",");
            user.setIdsArr(idsArr);
        }
        // 1. 拿到所有数据
        List<User> list = userService.selectAll(user);
        // 2. 构建Writer对象
        ExcelWriter writer = ExcelUtil.getWriter(true);
        // 3. 设置中文表头
        writer.addHeaderAlias("userId", "客户编号");
        writer.addHeaderAlias("name", "名称");
        writer.addHeaderAlias("phone", "电话");
        writer.addHeaderAlias("type", "公司类型");
        writer.addHeaderAlias("level", "信用等级");
        writer.addHeaderAlias("money", "流动资金");
        writer.addHeaderAlias("attach", "附件");
        writer.addHeaderAlias("score", "风险评估得分");



        // 默认的，未添加alias的属性也会写出，如果想只写出加了别名的字段，可以调用此方法排除之
        writer.setOnlyAlias(true);
        // 4. 写出数据到writer
        writer.write(list);
        // 5. 设置输出的文件的名称以及输出流的头信息
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName = URLEncoder.encode("用户信息", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
        // 6. 写出到输出流 并关闭 writer
        ServletOutputStream os = response.getOutputStream();
        writer.flush(os);
        writer.close();
        os.close();
    }
    /**
     * 批量导入
     */
    @PostMapping("/importUser")
    public Result importUser(MultipartFile file) throws Exception {
        //  1. 拿到输入流 构建 reader
        InputStream inputStream = file.getInputStream();
        ExcelReader reader = ExcelUtil.getReader(inputStream);
        //  2. 通过Reader 读取 excel 里面的数据
        reader.addHeaderAlias("客户编号", "userId");
        reader.addHeaderAlias("名称", "name");
        reader.addHeaderAlias("电话", "phone");
        reader.addHeaderAlias("公司类型", "type");
        reader.addHeaderAlias("信用等级", "level");
        reader.addHeaderAlias("流动资金", "money");
        reader.addHeaderAlias("附件", "attach");
        reader.addHeaderAlias("风险评估得分", "score");

        List<User> list = reader.readAll(User.class);
        // 3. 将数据写到数据库
        for (User user : list) {
            user.setRole("user");
            userService.addUser(user);
        }
        return Result.success();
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
    //分页查询设备
    @GetMapping("/selectEquipmentPage")
    public Result selectEquipmentPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      Equipment equipment) {
        PageInfo<Equipment> pageInfo = equipmentService.selectEquipmentPage(pageNum, pageSize, equipment);
        return Result.success(pageInfo);  // 返回的是分页的对象
    }

    @GetMapping("/getStatistics")
    public Result getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 1. 用户数量统计
        List<User> userList = userService.selectAll(new User());
        stats.put("totalUsers", userList.size());
        // 用户类型分布 (饼图数据)
        Map<String, Long> userTypeCount = userList.stream()
                .filter(u -> u.getType() != null)
                .collect(Collectors.groupingBy(User::getType, Collectors.counting()));
        stats.put("userTypeCount", userTypeCount);

        // 2. 设备数量统计
        PageInfo<Equipment> equipmentPage = equipmentService.selectEquipmentPage(1, 1000, new Equipment());
        List<Equipment> equipmentList = equipmentPage.getList();
        stats.put("totalEquipments", equipmentList.size());
        // 设备类型分布 (圆环图数据)
        Map<String, Long> equipmentTypeCount = equipmentList.stream()
                .filter(e -> e.getType() != null)
                .collect(Collectors.groupingBy(Equipment::getType, Collectors.counting()));
        stats.put("equipmentTypeCount", equipmentTypeCount);

        // 3. 工作人员数量统计
        List<Worker> workerList = adminService.selectAll(new Worker());
        stats.put("totalWorkers", workerList.size());
        // 部门分布 (柱状图数据)
        Map<String, Long> workerDeptCount = workerList.stream()
                .filter(w -> w.getDepartment() != null)
                .collect(Collectors.groupingBy(Worker::getDepartment, Collectors.counting()));
        stats.put("workerDeptCount", workerDeptCount);

        // 4. 合同数量统计
        List<Contract> contractList = contractMapper.selectAll(new Contract());
        stats.put("totalContracts", contractList.size());
        // 合同状态分布 (漏斗图或简单的条形图数据)
        Map<String, Long> contractStatusCount = contractList.stream()
                .filter(c -> c.getStatus() != null)
                .collect(Collectors.groupingBy(Contract::getStatus, Collectors.counting()));
        stats.put("contractStatusCount", contractStatusCount);

        return Result.success(stats);
    }
}
