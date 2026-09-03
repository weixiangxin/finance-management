package com.finance.service;

import com.finance.entity.Project;
import com.finance.mapper.ProjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {
    @Resource
    ProjectMapper projectMapper;
    public PageInfo<Project> selectProjectPage(Integer pageNum, Integer pageSize, Project Project) {
        PageHelper.startPage(pageNum, pageSize);
        List<Project> Projects = projectMapper.selectProjects(Project);
        return new PageInfo<>(Projects);
    }

    public void updateById(Project Project) {
        projectMapper.updateById(Project);
    }
}