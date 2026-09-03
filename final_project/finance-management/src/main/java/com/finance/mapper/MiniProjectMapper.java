package com.finance.mapper;

import com.finance.entity.MiniProject;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface MiniProjectMapper {
    void insert(MiniProject miniProject);
    List<MiniProject> selectByWorkerId(String workerId);
    List<MiniProject> selectByUserId(String userId);
    MiniProject selectById(Integer miniprojectId);
    void updateStatus(MiniProject miniProject);
}
