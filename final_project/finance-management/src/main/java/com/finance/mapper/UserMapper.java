package com.finance.mapper;

import com.finance.entity.Contract;
import com.finance.entity.Project;
import com.finance.entity.User;
import com.finance.entity.Worker;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UserMapper {
     List<User>selectAll(User user);
     List<User> selectUsers(User user);
     void insertUser(User user);
     void updateByUserId(User user);
     @Select("select * from `user` where user_id = #{userId}")
     User selectByUserId(String userId);

     @Delete("delete from `user` where user_id = #{userId}")
     void deleteByUserId(String userId);

     @Select("select * from `project` where project_id = #{projectId}")
    Project selectByProjectId(String projectId);

     void insertProject(Project project);

     List<Worker> selectBMList();
     void updateUserScore(String userId, double finalScore);
     void reduceDefaultsScore(String userId, double amount);
     void increaseDefaultsScore(String userId, double amount);
     void updateContract(Contract contract);

     List<User> selectUsersByWorkerId(String workerId, String userId);
}
