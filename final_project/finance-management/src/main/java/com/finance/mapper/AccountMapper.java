package com.finance.mapper;

import com.finance.entity.Account;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface AccountMapper {
    void add(Account account);
    List<Account> selectAll(Account account);
    Account selectById(String id);
}
