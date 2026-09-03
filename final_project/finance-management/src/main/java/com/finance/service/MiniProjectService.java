package com.finance.service;

import com.finance.entity.Contract;
import com.finance.entity.Equipment;
import com.finance.entity.MiniProject;
import com.finance.entity.Project;
import com.finance.mapper.ContractMapper;
import com.finance.mapper.MiniProjectMapper;
import com.finance.mapper.ProjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class MiniProjectService {
    @Resource
    private MiniProjectMapper miniProjectMapper;

    @Resource
    private ContractMapper contractMapper;

    @Resource
    private ProjectMapper projectMapper;

    @Resource
    private EquipmentService equipmentService;

    public void applyMiniProject(MiniProject miniProject) {
        miniProject.setStatus("待审核");
        miniProject.setDate(new Date());
        miniProjectMapper.insert(miniProject);
    }

    public List<MiniProject> getByWorkerId(String workerId) {
        return miniProjectMapper.selectByWorkerId(workerId);
    }

    public List<MiniProject> getByUserId(String userId) {
        return miniProjectMapper.selectByUserId(userId);
    }

    @Transactional
    public void updateStatus(Integer miniprojectId, String status) {
        // 1. 获取申请详情
        MiniProject miniProject = miniProjectMapper.selectById(miniprojectId);
        if (miniProject == null) return;

        // 2. 更新申请状态
        miniProject.setStatus(status);
        miniProjectMapper.updateStatus(miniProject);

        // 3. 如果审核通过，执行核心业务逻辑
        if ("已通过".equals(status)) {
            // 获取原合同信息
            Contract parentContract = contractMapper.selectAll(new Contract() {{ setContractId(miniProject.getContractId()); }}).get(0);
            
            // 计算 rent 和 interest
            Double finalRent;
            Double finalInterest;
            if ("资金借贷".equals(miniProject.getReason())) {
                finalInterest = 0.10;
                finalRent = miniProject.getRent() * 1.1;
            } else { // 设备维修
                finalInterest = 0.00;
                finalRent = miniProject.getRent() * 1.0;
                
                // 维修设备需要提升设备 condition
                updateEquipmentCondition(parentContract.getProjectId());
            }

            // 生成新合同
            Contract newContract = new Contract();
            newContract.setProjectId(parentContract.getProjectId()); // 依附原项目
            newContract.setTerm(1); // 租期固定为 1 次
            newContract.setRent(finalRent);
            newContract.setInterest(finalInterest);
            newContract.setStatus("待放款");
            newContract.setUserId(miniProject.getUserId().toString());
            newContract.setWorkerId(miniProject.getWorkerId().toString());
            newContract.setTime(new Date());
            newContract.setPaidTerm(0);
            newContract.setIsDefault(2); // 2 表示小额借贷项目 (0/1 为常规项目)
            
            contractMapper.insert(newContract);
        }
    }

    private void updateEquipmentCondition(String projectId) {
        // 通过 projectId 找到项目和设备
        Project project = projectMapper.selectProjects(new Project() {{ setProjectId(projectId); }}).get(0);
        if (project != null && project.getEquipmentId() != null) {
            Equipment equipment = equipmentService.selectByEquipmentId(Integer.parseInt(project.getEquipmentId()));
            if (equipment != null) {
                int oldCondition = equipment.getCondition() != null ? equipment.getCondition() : 0;
                int newCondition = Math.min(100, oldCondition + 3);
                equipment.setCondition(newCondition);
                equipmentService.updateEquipment(equipment);
            }
        }
    }
}
