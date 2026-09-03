package com.finance.controller;

import com.finance.common.Result;
import com.finance.service.GnnScoringService;
import com.finance.service.UserService;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/score")
public class GnnScoringController {

    @Resource
    private GnnScoringService gnnScoringService;
    @Resource
    private UserService userService;

    @GetMapping("/evaluate/{userId}")
    public Result evaluate(@PathVariable String userId) {
        double finalScore = gnnScoringService.evaluateUserScore(userId);
        // 2. 更新用户的 score 字段
        userService.updateUserScore(userId, finalScore);
        return Result.success(finalScore);
    }
}
