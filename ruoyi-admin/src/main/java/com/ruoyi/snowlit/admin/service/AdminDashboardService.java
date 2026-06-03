package com.ruoyi.snowlit.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ruoyi.snowlit.admin.domain.AdminDashboardSummary;
import com.ruoyi.snowlit.admin.domain.AdminRecentFeedback;
import com.ruoyi.snowlit.admin.mapper.AdminDashboardMapper;

@Service
public class AdminDashboardService
{
    private final AdminDashboardMapper dashboardMapper;

    public AdminDashboardService(AdminDashboardMapper dashboardMapper)
    {
        this.dashboardMapper = dashboardMapper;
    }

    public AdminDashboardSummary getSummary()
    {
        AdminDashboardSummary summary = dashboardMapper.selectSummary();
        if (summary == null)
        {
            summary = new AdminDashboardSummary();
        }
        if (summary.getActiveNoticeTitle() == null)
        {
            summary.setActiveNoticeTitle("-");
        }
        return summary;
    }

    public List<AdminRecentFeedback> getRecentFeedback()
    {
        return dashboardMapper.selectRecentFeedback();
    }
}
