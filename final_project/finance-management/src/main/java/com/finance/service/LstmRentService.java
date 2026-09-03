package com.finance.service;

import com.finance.common.Result;
import com.finance.entity.Equipment;
import com.finance.entity.Project;
import com.finance.mapper.ProjectMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LstmRentService {

    @Resource
    private ProjectMapper projectMapper;

    @Resource
    private EquipmentService equipmentService;

    @Resource
    private RestTemplate restTemplate;

    private final String PYTHON_LSTM_URL = "http://127.0.0.1:5001/predict_rent";

    /**
     * 调用 Python LSTM 服务获取预测租金
     * @param projectId 项目ID
     * @return 预测的月租金
     */
    public Double getPredictedRent(String projectId) {
        Project targetProject = projectMapper.selectProjects(new Project() {{ setProjectId(projectId); }}).get(0);
        Equipment targetEquipment = equipmentService.selectByEquipmentId(Integer.parseInt(targetProject.getEquipmentId()));

        // 1. 获取同类型设备的最后5个已签订项目
        List<Project> historyProjects = projectMapper.selectHistoryByType(targetEquipment.getType());

        // 2. 获取这些项目关联的设备信息，传给 Python 做特征处理
        Map<String, Equipment> equipmentsMap = new HashMap<>();
        equipmentsMap.put(targetEquipment.getEquipmentId().toString(), targetEquipment);
        for (Project p : historyProjects) {
            Equipment e = equipmentService.selectByEquipmentId(Integer.parseInt(p.getEquipmentId()));
            if (e != null) {
                equipmentsMap.put(e.getEquipmentId().toString(), e);
            }
        }

        // 3. 构造请求参数
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("historyProjects", historyProjects);
        requestBody.put("equipmentsMap", equipmentsMap);
        requestBody.put("targetProject", targetProject);
        requestBody.put("targetEquipment", targetEquipment);

        try {
            // 4. 调用 Python LSTM 服务
            System.out.println("【LSTM Service】正在调用 Python 服务: " + PYTHON_LSTM_URL);
            Result result = restTemplate.postForObject(PYTHON_LSTM_URL, requestBody, Result.class);
            if (result != null && "200".equals(result.getCode())) {
                Object scoreData = result.getData();
                System.out.println("【LSTM Service】调用成功，返回数据: " + scoreData);
                if (scoreData instanceof Number) {
                    return ((Number) scoreData).doubleValue();
                } else if (scoreData instanceof String) {
                    return Double.parseDouble((String) scoreData);
                }
            } else {
                System.err.println("【LSTM Service】服务返回异常: " + (result != null ? result.getMsg() : "null"));
            }
        } catch (Exception e) {
            System.err.println("【LSTM Service】服务调用失败，进入 Fallback 模式: " + e.getMessage());
            Double cost = targetEquipment.getCost();
            Integer term = targetProject.getTerm();
            Double price = targetProject.getPrice();
            // 基础逻辑：取 (成本/期数) 和 (项目价格/期数) 的较大值，并加 5% 毛利
            return Math.max(cost / term, price / term) * 1.05;
        }
        // 最终兜底逻辑
        return (targetEquipment.getCost() / targetProject.getTerm()) * 1.05;
    }
}
