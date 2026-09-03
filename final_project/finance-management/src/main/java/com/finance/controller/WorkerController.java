package com.finance.controller;

import com.finance.common.Result;
import com.finance.entity.Contract;
import com.finance.entity.Project;
import com.finance.entity.User;
import com.finance.mapper.ContractMapper;
import com.finance.service.ProjectService;
import com.finance.service.UserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/worker")
public class WorkerController {
    @Resource
    ProjectService projectService;
    @Resource
    UserService userService;
    @Resource
    ContractMapper contractMapper;

    @GetMapping("/selectUserById/{userId}")
    public Result selectUserById(@PathVariable String userId) {
        return Result.success(userService.selectByUserId(userId));
    }

    @GetMapping("/selectUserByWorkerId/{workerId}")
    public Result selectUserByWorkerId(@PathVariable String workerId,
                                       @RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       @RequestParam(required = false) String userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userService.selectUsersByWorkerId(workerId, userId);
        PageInfo<User> pageInfo = PageInfo.of(list);
        return Result.success(pageInfo);
    }

    @GetMapping("/selectProjectPage")
    public Result selectProjectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    Project project) {
        PageInfo<Project> pageInfo = projectService.selectProjectPage(pageNum, pageSize,project );
        return Result.success(pageInfo);  // 返回的是分页的对象
    }

    @GetMapping("/getRDStatistics")
    public Result getRDStatistics() {
        Map<String, Object> stats = new HashMap<>();
        List<User> userList = userService.selectAll(new User());

        // 1. 评分状态统计 (>=60 正常, <60 受限)
        long normalCount = userList.stream().filter(u -> u.getScore() != null && u.getScore() >= 60).count();
        long restrictedCount = userList.stream().filter(u -> u.getScore() == null || u.getScore() < 60).count();
        stats.put("normalUsers", normalCount);
        stats.put("restrictedUsers", restrictedCount);

        // 2. 按类型统计平均信用分 (Score)
        Map<String, Double> scoreByType = userList.stream()
                .filter(u -> u.getType() != null && u.getScore() != null)
                .collect(Collectors.groupingBy(User::getType, 
                        Collectors.averagingDouble(User::getScore)));
        stats.put("scoreByType", scoreByType);

        // 3. 按类型统计平均违约分 (Defaults Score)
        Map<String, Double> defaultsScoreByType = userList.stream()
                .filter(u -> u.getType() != null && u.getDefaultsScore() != null)
                .collect(Collectors.groupingBy(User::getType, 
                        Collectors.averagingDouble(User::getDefaultsScore)));
        stats.put("defaultsScoreByType", defaultsScoreByType);

        // 4. 按资金规模统计信用分分布 (Money & Score)
        // 简单划分为: <100w, 100w-500w, >500w
        Map<String, Double> scoreByMoneyRange = new HashMap<>();
        scoreByMoneyRange.put("<100w", userList.stream()
                .filter(u -> u.getMoney() != null && u.getMoney() < 1000000 && u.getScore() != null)
                .mapToDouble(User::getScore).average().orElse(0));
        scoreByMoneyRange.put("100w-500w", userList.stream()
                .filter(u -> u.getMoney() != null && u.getMoney() >= 1000000 && u.getMoney() <= 5000000 && u.getScore() != null)
                .mapToDouble(User::getScore).average().orElse(0));
        scoreByMoneyRange.put(">500w", userList.stream()
                .filter(u -> u.getMoney() != null && u.getMoney() > 5000000 && u.getScore() != null)
                .mapToDouble(User::getScore).average().orElse(0));
        stats.put("scoreByMoneyRange", scoreByMoneyRange);

        // 5. 严重违约统计 (逾期 >= 5 天)
        List<Contract> contractList = contractMapper.selectAll(new Contract());
        long seriousDefaults = contractList.stream()
                .filter(c -> c.getTime() != null && c.getPaidTerm() != null && c.getTerm() != null && !"已结清".equals(c.getStatus()))
                .filter(c -> {
                    long signTime = c.getTime().getTime();
                    // 下一期截止时间 (每期1天模拟)
                    long nextDeadline = signTime + (c.getPaidTerm() + 1L) * 24 * 60 * 60 * 1000L;
                    long diffTime = System.currentTimeMillis() - nextDeadline;
                    if (diffTime < 0) return false;
                    long actualOverdueDays = (diffTime / (24 * 60 * 60 * 1000L)) + 1;
                    return actualOverdueDays >= 5;
                }).count();
        stats.put("seriousDefaults", seriousDefaults);

        return Result.success(stats);
    }

    @GetMapping("/getFDStatistics")
    public Result getFDStatistics() {
        Map<String, Object> stats = new HashMap<>();
        List<Contract> contractList = contractMapper.selectAll(new Contract());
        int total = contractList.size();

        // 1. 合同状态分布
        Map<String, Long> statusCount = contractList.stream()
                .filter(c -> c.getStatus() != null)
                .collect(Collectors.groupingBy(Contract::getStatus, Collectors.counting()));
        stats.put("statusCount", statusCount);

        // 2. 违约统计 (已结清的合同即使标记了违约也不计入当前违约统计)
        long defaultCount = contractList.stream()
                .filter(c -> c.getIsDefault() != null && c.getIsDefault() == 1 && !"已结清".equals(c.getStatus()))
                .count();
        stats.put("defaultCount", defaultCount);
        stats.put("defaultRate", total > 0 ? (double) defaultCount / total : 0);

        // 3. 结清统计
        long settledCount = contractList.stream()
                .filter(c -> "已结清".equals(c.getStatus()))
                .count();
        stats.put("settledCount", settledCount);
        stats.put("settledRate", total > 0 ? (double) settledCount / total : 0);

        // 4. 总金额统计 (租金相关)
        double totalRevenue = contractList.stream()
                .mapToDouble(c -> c.getRent() * c.getTerm())
                .sum();
        stats.put("totalRevenue", totalRevenue);

        return Result.success(stats);
    }

    @GetMapping("/getBMStatistics/{workerId}")
    public Result getBMStatistics(@PathVariable String workerId) {
        Map<String, Object> stats = new HashMap<>();

        // 1. 获取业务经理关联的所有用户
        List<User> userList = userService.selectUsersByWorkerId(workerId, null);
        stats.put("totalUsers", userList.size());

        // 2. 按类型统计用户分布
        Map<String, Long> userTypeCount = userList.stream()
                .filter(u -> u.getType() != null)
                .collect(Collectors.groupingBy(User::getType, Collectors.counting()));
        stats.put("userTypeCount", userTypeCount);

        // 3. 按资金规模统计用户分布 (Money)
        Map<String, Long> userMoneyCount = new HashMap<>();
        userMoneyCount.put("<100w", userList.stream()
                .filter(u -> u.getMoney() != null && u.getMoney() < 1000000).count());
        userMoneyCount.put("100w-500w", userList.stream()
                .filter(u -> u.getMoney() != null && u.getMoney() >= 1000000 && u.getMoney() <= 5000000).count());
        userMoneyCount.put(">500w", userList.stream()
                .filter(u -> u.getMoney() != null && u.getMoney() > 5000000).count());
        stats.put("userMoneyCount", userMoneyCount);

        // 4. 统计每个用户的合同数量
        List<Contract> bmContracts = contractMapper.selectAll(new Contract() {{ setWorkerId(workerId); }});
        Map<String, Long> contractCountByUser = bmContracts.stream()
                .collect(Collectors.groupingBy(Contract::getUserId, Collectors.counting()));
        
        // 构造用户合同统计数据，包含用户名
        List<Map<String, Object>> userContractStats = userList.stream()
                .map(u -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", u.getName() != null ? u.getName() : u.getUserId());
                    map.put("value", contractCountByUser.getOrDefault(u.getUserId(), 0L));
                    return map;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")))
                .limit(10) // 只取前10个
                .collect(Collectors.toList());
        stats.put("userContractStats", userContractStats);

        return Result.success(stats);
    }
}
