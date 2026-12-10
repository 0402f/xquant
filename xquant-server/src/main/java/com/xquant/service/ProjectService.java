package com.xquant.service;

import com.xquant.dto.ProjectSaveDTO;
import com.xquant.entity.Project;

import java.util.List;

public interface ProjectService {

    List<Project> listPublic();

    List<Project> listAdmin();

    Project add(ProjectSaveDTO dto);

    void update(Long id, ProjectSaveDTO dto);

    void delete(Long id);
}
