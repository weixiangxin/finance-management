package com.finance.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.finance.entity.Account;
import com.finance.entity.Project;
import com.finance.entity.User;
import com.finance.entity.Worker;
import com.finance.exception.CustomerException;
import com.finance.entity.ScoreLog;
import com.finance.mapper.ProjectMapper;
import com.finance.mapper.ScoreLogMapper;
import com.finance.mapper.UserMapper;
import com.finance.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class UserService {
    @Resource
    UserMapper userMapper;
    @Resource
    ProjectMapper projectMapper;
    @Resource
    ScoreLogMapper scoreLogMapper;

    public PageInfo<User> selectUserPage(Integer pageNum, Integer pageSize, User user) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> users = userMapper.selectUsers(user);
        return new PageInfo<>(users);
    }

    public void addUser(User user) {
        User dbUser =userMapper.selectByUserId(user.getUserId());
        if (dbUser!=null){
            throw new CustomerException("用户已存在，添加失败");
        }
        if (StrUtil.isBlank(user.getPassword())){
            user.setPassword(BCrypt.hashpw("123456"));
        } else {
            user.setPassword(BCrypt.hashpw(user.getPassword()));
        }
        if (StrUtil.isBlank(user.getName())){
            user.setName(user.getUserId());
        }
        userMapper.insertUser(user);
    }

    public void updateUser(User user) {
        // 如果密码不为空且不是加密后的格式（简单判断长度或通过业务逻辑判断）
        // 这里的业务逻辑通常是：如果前端传了新密码，则加密后存入
        // 为了安全起见，通常不建议在普通的 updateUser 中直接更新密码，除非明确是修改密码操作
        // 但根据现有代码，我们先对非空的密码进行处理
        if (StrUtil.isNotBlank(user.getPassword()) && !user.getPassword().startsWith("$2a$")) {
            user.setPassword(BCrypt.hashpw(user.getPassword()));
        }
        userMapper.updateByUserId(user);
    }

    public void submitAudit(User user) {
        user.setStatus("待审核");
        userMapper.updateByUserId(user);
    }

    public void auditUser(User auditData) {
        User user = userMapper.selectByUserId(auditData.getUserId());
        if (user == null) return;

        if ("已通过".equals(auditData.getStatus())) {
            // 解析 auditInfo 字符串并更新到 user 实体
            user.setName(auditData.getName());
            // 审核通过时，如果密码有变更且是明文，进行加密
            if (StrUtil.isNotBlank(auditData.getPassword()) && !auditData.getPassword().startsWith("$2a$")) {
                user.setPassword(BCrypt.hashpw(auditData.getPassword()));
            } else {
                user.setPassword(auditData.getPassword());
            }
            user.setPhone(auditData.getPhone());
            user.setAvatar(auditData.getAvatar());
            user.setStatus("正常");
            user.setAuditInfo(null);
        } else {
            user.setStatus("已驳回");
            // 可以保留 auditInfo 或者清除
        }
        userMapper.updateByUserId(user);
    }

    public void deleteUser(String userId) {
        userMapper.deleteByUserId(userId);
    }

    public void deleteUserBatch(List<User> users) {
        for (User user : users) {
            this.deleteUser(user.getUserId());
        }
    }

    public List<User> selectAll(User user) {
        return userMapper.selectAll(user);
    }

    public void register(User user) {
        this.addUser(user);
    }

    public Account login(Account account) {
        User dbUser = userMapper.selectByUserId(account.getId());
        if(dbUser==null){
            throw new CustomerException("用户不存在");
        }
        
        String dbPassword = dbUser.getPassword();
        boolean isMatch = false;

        // 1. 尝试用 BCrypt 验证（加密模式）
        if (dbPassword.startsWith("$2a$")) {
            isMatch = BCrypt.checkpw(account.getPassword(), dbPassword);
        } else {
            // 2. 兼容旧数据：如果是明文匹配
            if (dbPassword.equals(account.getPassword())) {
                isMatch = true;
                // 3. 自动升级：登录成功后，将明文密码加密并更新回数据库
                String hashedPassword = BCrypt.hashpw(account.getPassword());
                dbUser.setPassword(hashedPassword);
                userMapper.updateByUserId(dbUser);
            }
        }

        if (!isMatch) {
            throw new CustomerException("密码错误");
        }

        String token = TokenUtils.createToken(dbUser.getUserId()+"-"+"user", dbUser.getPassword());
        dbUser.setToken(token);
        return dbUser;
    }

    public User selectByUserId(String id) {
        return userMapper.selectByUserId(id);
    }

    public void addProject(Project project) {
        Project dbProject =userMapper.selectByProjectId(project.getProjectId());
        if (dbProject!=null){
            throw new CustomerException("已申报,请耐心等待");
        }
        project.setStatus("待审核");
        userMapper.insertProject(project);
    }

    public List<Worker> selectBMList() {
        return userMapper.selectBMList();
    }

    public void updateUserScore(String userId, double finalScore) {
        userMapper.updateUserScore(userId, finalScore);
    }

    public void reduceDefaultsScore(String userId, double amount, String reason) {
        userMapper.reduceDefaultsScore(userId, amount);
        ScoreLog log = new ScoreLog();
        log.setUserId(userId);
        log.setType("DECREASE");
        log.setAmount(amount);
        log.setReason(reason);
        log.setTime(new Date());
        scoreLogMapper.insert(log);
    }

    public void increaseDefaultsScore(String userId, double amount, String reason) {
        userMapper.increaseDefaultsScore(userId, amount);
        ScoreLog log = new ScoreLog();
        log.setUserId(userId);
        log.setType("INCREASE");
        log.setAmount(amount);
        log.setReason(reason);
        log.setTime(new Date());
        scoreLogMapper.insert(log);
    }

    public List<ScoreLog> selectAllScoreLogs() {
        return scoreLogMapper.selectAll();
    }

    public void updateContract(com.finance.entity.Contract contract) {
        userMapper.updateContract(contract);
    }

    public List<User> selectUsersByWorkerId(String workerId, String userId) {
        return userMapper.selectUsersByWorkerId(workerId, userId);
    }
}