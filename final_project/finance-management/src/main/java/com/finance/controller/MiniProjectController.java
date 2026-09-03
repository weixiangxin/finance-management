package com.finance.controller;

import com.finance.common.ProjectWebSocketHandler;
import com.finance.common.Result;
import com.finance.entity.MiniProject;
import com.finance.service.MiniProjectService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/miniProject")
public class MiniProjectController {
    @Resource
    private MiniProjectService miniProjectService;

    @Resource
    private ProjectWebSocketHandler projectWebSocketHandler;

    @PostMapping("/apply")
    public Result apply(@RequestBody MiniProject miniProject) {
        miniProjectService.applyMiniProject(miniProject);
        
        // 发送通知给业务经理
        if (miniProject.getWorkerId() != null) {
            String workerId = miniProject.getWorkerId().toString();
            String message = "{\"type\":\"mini_project_apply\",\"miniprojectId\":" + miniProject.getMiniprojectId() + "}";
            projectWebSocketHandler.sendMessageToWorker(workerId, message);
        }
        
        return Result.success("申请成功");
    }

    @GetMapping("/workerList/{workerId}")
    public Result workerList(@PathVariable String workerId) {
        List<MiniProject> list = miniProjectService.getByWorkerId(workerId);
        return Result.success(list);
    }

    @GetMapping("/userList/{userId}")
    public Result userList(@PathVariable String userId) {
        List<MiniProject> list = miniProjectService.getByUserId(userId);
        return Result.success(list);
    }

    @PutMapping("/audit")
    public Result audit(@RequestBody MiniProject miniProject) {
        miniProjectService.updateStatus(miniProject.getMiniprojectId(), miniProject.getStatus());
        
        // 通知用户审核结果
        if (miniProject.getUserId() != null) {
            String userId = miniProject.getUserId().toString();
            String message = "{\"type\":\"mini_project_audit\",\"status\":\"" + miniProject.getStatus() + "\"}";
            projectWebSocketHandler.sendMessageToWorker(userId, message);
        }
        
        return Result.success("审核操作完成");
    }
}
