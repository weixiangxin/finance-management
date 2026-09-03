package com.finance.service;

import com.finance.entity.Contract;
import com.finance.entity.Equipment;
import com.finance.entity.Project;
import com.finance.mapper.ContractMapper;
import com.finance.mapper.ProjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContractService {

    @Resource
    private ContractMapper contractMapper;

    @Resource
    private ProjectMapper projectMapper;

    @Resource
    private EquipmentService equipmentService;

    public PageInfo<Contract> selectPage(Integer pageNum, Integer pageSize, Contract contract) {
        PageHelper.startPage(pageNum, pageSize);
        List<Contract> list = contractMapper.selectAll(contract);
        return PageInfo.of(list);
    }

    @Transactional
    public void update(Contract contract) {
        // 1. 执行合同更新
        contractMapper.update(contract);

        // 2. 如果合同状态变为“已结清”，则解锁关联设备
        if ("已结清".equals(contract.getStatus())) {
            // 获取完整的合同信息以拿到 projectId
            List<Contract> contracts = contractMapper.selectAll(new Contract() {{ setContractId(contract.getContractId()); }});
            if (!contracts.isEmpty()) {
                Contract fullContract = contracts.get(0);
                String projectId = fullContract.getProjectId();
                
                // 通过 projectId 找到项目，进而找到 equipmentId
                List<Project> projects = projectMapper.selectProjects(new Project() {{ setProjectId(projectId); }});
                if (!projects.isEmpty()) {
                    Project projectDetail = projects.get(0);
                    String equipmentId = projectDetail.getEquipmentId();
                    
                    if (equipmentId != null) {
                        // 检查该项目下是否还有其他未结清的合同
                        List<Contract> otherContracts = contractMapper.selectAll(new Contract() {{ setProjectId(projectId); }});
                        boolean hasActiveContracts = otherContracts.stream()
                                .anyMatch(c -> !"已结清".equals(c.getStatus()));
                        
                        if (!hasActiveContracts) {
                            Equipment equipment = equipmentService.selectByEquipmentId(Integer.parseInt(equipmentId));
                            if (equipment != null) {
                                // 解锁设备 (flag=0 表示可用)
                                equipment.setFlag(0);
                                equipmentService.updateEquipment(equipment);
                            }
                        }
                    }
                }
            }
        }
    }

    public void delete(Integer contractId) {
        contractMapper.deleteById(contractId);
    }
}
