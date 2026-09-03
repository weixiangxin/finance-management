package com.finance.controller;

import com.finance.common.Result;
import com.finance.entity.Account;
import com.finance.service.AccountService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    @Resource
    private AccountService accountService;

    @PostMapping("/add")
    public Result add(@RequestBody Account account) {
        accountService.add(account);
        return Result.success();
    }

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             Account account) {
        PageInfo<Account> pageInfo = accountService.selectPage(pageNum, pageSize, account);
        return Result.success(pageInfo);
    }
}
