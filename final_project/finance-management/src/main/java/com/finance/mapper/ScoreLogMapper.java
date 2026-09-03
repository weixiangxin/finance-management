package com.finance.mapper;

import com.finance.entity.ScoreLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface ScoreLogMapper {
    @Insert("INSERT INTO `scorelog` (user_id, type, amount, reason, time) VALUES (#{userId}, #{type}, #{amount}, #{reason}, #{time})")
    void insert(ScoreLog log);

    @Select("SELECT * FROM `scorelog` ORDER BY time DESC")
    List<ScoreLog> selectAll();
}
