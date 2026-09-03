package com.finance.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.finance.entity.Account;
import com.finance.entity.Worker;
import com.finance.exception.CustomerException;
import com.finance.mapper.AdminMapper;
import com.finance.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {
    @Resource
    AdminMapper adminMapper;

    public PageInfo<Worker> selectWorkerPage(Integer pageNum, Integer pageSize, Worker worker) {
        PageHelper.startPage(pageNum, pageSize);
        List<Worker> workers = adminMapper.selectWorkers(worker);
        return new PageInfo<>(workers);
    }

    public void addWorker(Worker worker) {
        Worker dbWorker =adminMapper.selectByWorkerId(worker.getWorkerId());
        if (dbWorker!=null){
            throw new CustomerException("用户已存在，添加失败");
        }
        if (StrUtil.isBlank(worker.getPassword())){
            worker.setPassword(BCrypt.hashpw("123456"));
        } else {
            worker.setPassword(BCrypt.hashpw(worker.getPassword()));
        }
        adminMapper.insertWorker(worker);
    }

    public void updateWorker(Worker worker) {
        if (StrUtil.isNotBlank(worker.getPassword()) && !worker.getPassword().startsWith("$2a$")) {
            worker.setPassword(BCrypt.hashpw(worker.getPassword()));
        }
        adminMapper.updateByWorkerId(worker);
    }

    public void submitAudit(Worker worker) {
        worker.setStatus("待审核");
        adminMapper.updateByWorkerId(worker);
    }

    public void auditWorker(Worker auditData) {
        Worker worker = adminMapper.selectByWorkerId(auditData.getWorkerId());
        if (worker == null) return;

        if ("已通过".equals(auditData.getStatus())) {
            worker.setName(auditData.getName());
            if (StrUtil.isNotBlank(auditData.getPassword()) && !auditData.getPassword().startsWith("$2a$")) {
                worker.setPassword(BCrypt.hashpw(auditData.getPassword()));
            } else {
                worker.setPassword(auditData.getPassword());
            }
            worker.setPhone(auditData.getPhone());
            worker.setAvatar(auditData.getAvatar());
            worker.setDepartment(auditData.getDepartment());
            worker.setStatus("正常");
            worker.setAuditInfo(null);
        } else {
            worker.setStatus("已驳回");
        }
        adminMapper.updateByWorkerId(worker);
    }

    public void deleteWorker(String workerId) {
        adminMapper.deleteByWorkerId(workerId);
    }

    public void deleteWorkerBatch(List<Worker> workers) {
        for (Worker worker : workers) {
            this.deleteWorker(worker.getWorkerId());
        }
    }

    public List<Worker> selectAll(Worker worker) {
        return adminMapper.selectAll(worker);
    }

    public Account login(Account account) {
        Worker dbworker = adminMapper.selectByWorkerId(account.getId());
        if (dbworker == null) {
            throw new CustomerException("用户不存在");
        }

        String dbPassword = dbworker.getPassword();
        boolean isMatch = false;

        // 1. 尝试用 BCrypt 验证
        if (dbPassword.startsWith("$2a$")) {
            isMatch = BCrypt.checkpw(account.getPassword(), dbPassword);
        } else {
            // 2. 兼容明文
            if (dbPassword.equals(account.getPassword())) {
                isMatch = true;
                // 3. 自动加密升级
                String hashedPassword = BCrypt.hashpw(account.getPassword());
                dbworker.setPassword(hashedPassword);
                adminMapper.updateByWorkerId(dbworker);
            }
        }

        if (!isMatch) {
            throw new CustomerException("密码错误");
        }

        String token =TokenUtils.createToken(dbworker.getWorkerId()+"-"+"worker", dbworker.getPassword());
        dbworker.setToken(token);
        return dbworker;
    }

    public Worker selectByWorkerId(String id) {
        return adminMapper.selectByWorkerId(id);
    }
}