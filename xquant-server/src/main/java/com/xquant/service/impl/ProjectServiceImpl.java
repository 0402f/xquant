package com.xquant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xquant.common.exception.BizException;
import com.xquant.dto.ProjectSaveDTO;
import com.xquant.entity.Project;
import com.xquant.mapper.ProjectMapper;
import com.xquant.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;

    @Override
    public List<Project> listPublic() {
        return projectMapper.selectList(new LambdaQueryWrapper<Project>()
                .eq(Project::getStatus, 1)
                .orderByAsc(Project::getSort)
                .orderByDesc(Project::getYear)
                .orderByDesc(Project::getId));
    }

    @Override
    public List<Project> listAdmin() {
        return projectMapper.selectList(new LambdaQueryWrapper<Project>()
                .orderByAsc(Project::getSort)
                .orderByDesc(Project::getYear)
                .orderByDesc(Project::getId));
    }

    @Override
    public Project add(ProjectSaveDTO dto) {
        Project project = new Project();
        apply(project, dto);
        projectMapper.insert(project);
        return project;
    }

    @Override
    public void update(Long id, ProjectSaveDTO dto) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BizException(404, "作品不存在");
        }
        apply(project, dto);
        projectMapper.updateById(project);
    }

    @Override
    public void delete(Long id) {
        if (projectMapper.selectById(id) == null) {
            throw new BizException(404, "作品不存在");
        }
        projectMapper.deleteById(id);
    }

    private void apply(Project project, ProjectSaveDTO dto) {
        String title = trimToEmpty(dto.title());
        if (!StringUtils.hasText(title)) {
            throw new BizException(400, "作品名称不能为空");
        }
        project.setTitle(title);
        project.setSummary(trimToEmpty(dto.summary()));
        project.setDescription(trimToEmpty(dto.description()));

        String coverUrl = trimToEmpty(dto.coverUrl());
        if (!coverUrl.isEmpty() && !isHttpUrl(coverUrl)) {
            throw new BizException(400, "封面地址不合法");
        }
        project.setCoverUrl(coverUrl);
        project.setProjectUrl(checkOptionalUrl(dto.projectUrl(), "在线地址"));
        project.setRepoUrl(checkOptionalUrl(dto.repoUrl(), "源码地址"));

        project.setTechStack(trimToEmpty(dto.techStack()));
        project.setCategory(trimToEmpty(dto.category()));
        if (dto.year() != null && (dto.year() < 1990 || dto.year() > 2100)) {
            throw new BizException(400, "年份需在 1990 - 2100 之间");
        }
        project.setYear(dto.year());
        project.setFeatured(dto.featured() != null && dto.featured() == 1 ? 1 : 0);
        int sort = dto.sort() == null ? 0 : dto.sort();
        project.setSort(Math.max(0, Math.min(sort, 9999)));
        project.setStatus(dto.status() == null || dto.status() != 0 ? 1 : 0);
    }

    private String checkOptionalUrl(String value, String label) {
        String url = trimToEmpty(value);
        if (!url.isEmpty() && !isHttpUrl(url)) {
            throw new BizException(400, label + "必须以 http(s):// 开头");
        }
        return url;
    }

    private boolean isHttpUrl(String value) {
        return StringUtils.hasText(value)
                && value.length() <= 500
                && (value.startsWith("http://") || value.startsWith("https://"));
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
