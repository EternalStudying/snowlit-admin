package com.ruoyi.snowlit.admin.mapper;

import java.util.List;

import com.ruoyi.snowlit.admin.domain.AdminDashboardSummary;
import com.ruoyi.snowlit.admin.domain.AdminRecentFeedback;

public interface AdminDashboardMapper
{
    AdminDashboardSummary selectSummary();

    List<AdminRecentFeedback> selectRecentFeedback();
}
