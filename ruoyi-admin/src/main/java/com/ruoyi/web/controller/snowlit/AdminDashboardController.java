package com.ruoyi.web.controller.snowlit;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.snowlit.admin.service.AdminDashboardService;

@Controller
public class AdminDashboardController
{
    private final AdminDashboardService dashboardService;

    public AdminDashboardController(AdminDashboardService dashboardService)
    {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(ModelMap mmap)
    {
        mmap.put("summary", dashboardService.getSummary());
        mmap.put("recentFeedback", dashboardService.getRecentFeedback());
        return "admin/dashboard";
    }

    @PostMapping("/admin/dashboard/summary")
    @ResponseBody
    public AjaxResult summary()
    {
        AjaxResult result = AjaxResult.success();
        result.put("summary", dashboardService.getSummary());
        result.put("recentFeedback", dashboardService.getRecentFeedback());
        return result;
    }
}
