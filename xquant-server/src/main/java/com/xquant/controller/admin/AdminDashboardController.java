package com.xquant.controller.admin;

import com.xquant.common.result.R;
import com.xquant.service.DashboardService;
import com.xquant.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public R<DashboardVO> stats() {
        return R.ok(dashboardService.stats());
    }
}
