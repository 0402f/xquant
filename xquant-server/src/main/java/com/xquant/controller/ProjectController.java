package com.xquant.controller;

import com.xquant.common.result.R;
import com.xquant.entity.Project;
import com.xquant.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public R<List<Project>> list() {
        return R.ok(projectService.listPublic());
    }
}
