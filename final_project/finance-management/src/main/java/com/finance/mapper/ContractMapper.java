package com.finance.mapper;

import com.finance.entity.Contract;
import java.util.List;

public interface ContractMapper {
    void insert(Contract contract);

    List<Contract> selectAll(Contract contract);

    void update(Contract contract);

    void deleteById(Integer contractId);
}
