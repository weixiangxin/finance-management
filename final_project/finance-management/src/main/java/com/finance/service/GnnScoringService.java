package com.finance.service;

import com.finance.common.Result;
import com.finance.entity.User;
import com.finance.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GnnScoringService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private RestTemplate restTemplate;

    private final String PYTHON_SERVICE_URL = "http://localhost:5000/predict";

    public double evaluateUserScore(String userId) {
        // Fetch all users to provide graph context to GNN
        List<User> allUsers = userMapper.selectAll(new User());
        
        // Prepare request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("users", allUsers);
        requestBody.put("targetUserId", userId);

        try {
            // Call Python GNN service
            Result result = restTemplate.postForObject(PYTHON_SERVICE_URL, requestBody, Result.class);
            if (result != null && "200".equals(result.getCode())) {
                // The API returns the final score
                Object scoreData = result.getData();
                if (scoreData instanceof Number) {
                    return ((Number) scoreData).doubleValue();
                } else if (scoreData instanceof String) {
                    return Double.parseDouble((String) scoreData);
                }
            }
        } catch (Exception e) {
            // Fallback if Python service is down or error occurs
            System.err.println("Error calling Python GNN service: " + e.getMessage());
            return calculateNodeFeaturesFallback(userId);
        }
        return 60.0;
    }

    private double calculateNodeFeaturesFallback(String userId) {
        User user = userMapper.selectByUserId(userId);
        if (user == null) return 60.0;
        
        double levelScore = 60.0;
        String type = user.getType();
        if ("A".equalsIgnoreCase(type) || "国企".equals(type)) {
            levelScore = 100.0;
        } else if ("B".equalsIgnoreCase(type) || "其他".equals(type)) {
            levelScore = 80.0;
        }

        double money = user.getMoney() != null ? user.getMoney() : 0;
        double moneyScore = Math.min(100.0, Math.log10(money / 1000.0 + 1.0) * 15.0);

        double defaultsScore = user.getDefaultsScore() != null ? user.getDefaultsScore() : 100.0;

        return 0.2* levelScore + 0.2 * moneyScore + 0.6 * defaultsScore;
    }
}
