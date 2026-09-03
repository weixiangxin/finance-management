package com.finance.service;

import com.finance.entity.Account;
import com.finance.exception.CustomerException;
import com.finance.mapper.AccountMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    @Resource
    private AccountMapper accountMapper;

    public void add(Account account) {
        // 幂等校验：如果 id 已经存在，则不进行插入
        Account dbAccount = accountMapper.selectById(account.getId());
        if (dbAccount != null) {
            throw new CustomerException("该记录已存在，请勿重复操作");
        }
        accountMapper.add(account);
    }

    public PageInfo<Account> selectPage(Integer pageNum, Integer pageSize, Account account) {
        PageHelper.startPage(pageNum, pageSize);
        List<Account> list = accountMapper.selectAll(account);
        return PageInfo.of(list);
    }
}
