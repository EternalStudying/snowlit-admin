package com.ruoyi.web.controller.snowlit;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.snowlit.admin.constant.AdminSessionConstants;
import com.ruoyi.snowlit.admin.domain.FeedbackStatusRequest;
import com.ruoyi.snowlit.admin.domain.UserFeedback;
import com.ruoyi.snowlit.admin.service.AdminFeedbackService;

@Controller
public class AdminFeedbackController extends BaseController
{
    private final AdminFeedbackService feedbackService;

    public AdminFeedbackController(AdminFeedbackService feedbackService)
    {
        this.feedbackService = feedbackService;
    }

    @GetMapping("/admin/feedback")
    public String feedback()
    {
        return "admin/feedback/list";
    }

    @PostMapping("/admin/feedback/list")
    @ResponseBody
    public TableDataInfo list(String type, String status, String keyword, String beginTime, String endTime)
    {
        startPage();
        return getDataTable(feedbackService.selectList(type, status, keyword, beginTime, endTime));
    }

    @GetMapping("/admin/feedback/view/{id}")
    public String view(@PathVariable Long id, ModelMap mmap)
    {
        UserFeedback feedback = feedbackService.selectById(id);
        mmap.put("feedback", feedback);
        mmap.put("screenshots", feedback == null ? null : feedbackService.parseScreenshotUrls(feedback.getImageUrlsJson()));
        return "admin/feedback/view";
    }

    @GetMapping("/admin/feedback/process/{id}")
    public String process(@PathVariable Long id, ModelMap mmap)
    {
        mmap.put("feedback", feedbackService.selectById(id));
        return "admin/feedback/process";
    }

    @PostMapping("/admin/feedback/status")
    @ResponseBody
    public AjaxResult status(FeedbackStatusRequest request, HttpSession session)
    {
        try
        {
            Long adminUserId = (Long) session.getAttribute(AdminSessionConstants.ADMIN_USER_ID);
            return toAjax(feedbackService.updateStatus(request, adminUserId));
        }
        catch (IllegalArgumentException e)
        {
            return error(e.getMessage());
        }
    }

    @PostMapping("/admin/feedback/remove")
    @ResponseBody
    public AjaxResult remove(Long id)
    {
        return toAjax(feedbackService.delete(id));
    }
}
