package com.finance.mapper;

import com.finance.entity.Project;
import java.util.List;

public interface ProjectMapper {


     List<Project> selectProjects(Project project);

    void updateById(Project project);

    List<Project> selectHistoryByType(String type);
}
