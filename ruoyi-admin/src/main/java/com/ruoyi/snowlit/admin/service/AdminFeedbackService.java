package com.ruoyi.snowlit.admin.service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.alibaba.fastjson.JSON;
import com.ruoyi.snowlit.admin.domain.FeedbackStatusRequest;
import com.ruoyi.snowlit.admin.domain.UserFeedback;
import com.ruoyi.snowlit.admin.mapper.AdminFeedbackMapper;

@Service
public class AdminFeedbackService
{
    private static final Set<String> ALLOWED_STATUS = Set.of("pending", "processing", "resolved", "rejected");

    private final AdminFeedbackMapper feedbackMapper;

    public AdminFeedbackService(AdminFeedbackMapper feedbackMapper)
    {
        this.feedbackMapper = feedbackMapper;
    }

    public List<UserFeedback> selectList(String type, String status, String keyword, String beginTime, String endTime)
    {
        return feedbackMapper.selectList(type, status, keyword, beginTime, endTime);
    }

    public UserFeedback selectById(Long id)
    {
        return feedbackMapper.selectById(id);
    }

    public int updateStatus(FeedbackStatusRequest request, Long processedBy)
    {
        if (request.getId() == null)
        {
            throw new IllegalArgumentException("缺少反馈 ID");
        }
        if (!ALLOWED_STATUS.contains(request.getStatus()))
        {
            throw new IllegalArgumentException("反馈状态无效");
        }
        return feedbackMapper.updateStatus(request.getId(), request.getStatus());
    }

    public int delete(Long id)
    {
        return feedbackMapper.deleteById(id);
    }

    public List<String> parseScreenshotUrls(String screenshotUrlsJson)
    {
        if (!StringUtils.hasText(screenshotUrlsJson))
        {
            return Collections.emptyList();
        }
        try
        {
            return JSON.parseArray(screenshotUrlsJson, String.class);
        }
        catch (Exception e)
        {
            return Collections.emptyList();
        }
    }
}
