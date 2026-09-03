package com.finance.controller;

import com.finance.common.Result;
import com.finance.entity.Contract;
import com.finance.service.ContractService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/contract")
public class ContractController {

    @Resource
    private ContractService contractService;

    @Resource
    private com.finance.common.ProjectWebSocketHandler projectWebSocketHandler;

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Contract contract) {
        PageInfo<Contract> pageInfo = contractService.selectPage(pageNum, pageSize, contract);
        return Result.success(pageInfo);
    }

    @PutMapping("/update")
    public Result update(@RequestBody Contract contract) {
        contractService.update(contract);
        
        // 当合同状态更新（如从待放款变为已生效）时，通知相关人员刷新
        // 优化：合并通知，减少 WebSocket 并发压力
        projectWebSocketHandler.sendToAllWorkers("refreshTodo"); 
        return Result.success();
    }

    @DeleteMapping("/delete/{contractId}")
    public Result delete(@PathVariable Integer contractId) {
        contractService.delete(contractId);
        return Result.success();
    }
}
