package com.finance.controller;

import com.finance.common.Result;
import com.finance.entity.Account;
import com.finance.exception.CustomerException;
import com.finance.service.AdminService;
import com.finance.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.finance.entity.User;

@RestController
public class WebController {
    @Resource
    AdminService adminService;
    @Resource
    UserService userService;
    @PostMapping("/login")
    public Result login(@RequestBody Account account) {
        Account dbaccount;
        if (account.getRole().equals("worker")) {
            dbaccount = adminService.login(account);
        } else if (account.getRole().equals("user")) {
            dbaccount = userService.login(account);
        }
        else {
            throw new CustomerException("非法请求");
        }
        return Result.success(dbaccount);
    }
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        userService.register(user);
        return Result.success();
    }
}