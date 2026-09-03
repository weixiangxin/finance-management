package com.finance.controller;

import com.finance.common.Result;
import com.finance.service.LstmRentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/lstm")
public class LstmRentController {

    @Resource
    private LstmRentService lstmRentService;

    @PostMapping("/predictRent")
    public Result predictRent(@RequestBody Map<String, Object> params) {
        String projectId = (String) params.get("projectId");
        Double predictedRent = lstmRentService.getPredictedRent(projectId);
        return Result.success(predictedRent);
    }
}
