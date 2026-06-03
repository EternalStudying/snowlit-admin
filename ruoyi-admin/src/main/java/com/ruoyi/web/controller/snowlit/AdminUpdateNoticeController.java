package com.ruoyi.web.controller.snowlit;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.snowlit.admin.domain.UpdateNotice;
import com.ruoyi.snowlit.admin.service.AdminUpdateNoticeService;

@Controller
public class AdminUpdateNoticeController extends BaseController
{
    private final AdminUpdateNoticeService updateNoticeService;

    public AdminUpdateNoticeController(AdminUpdateNoticeService updateNoticeService)
    {
        this.updateNoticeService = updateNoticeService;
    }

    @GetMapping("/admin/update-notices")
    public String listPage()
    {
        return "admin/update-notice/list";
    }

    @PostMapping("/admin/update-notices/list")
    @ResponseBody
    public TableDataInfo list(Boolean enabled, String keyword)
    {
        startPage();
        return getDataTable(updateNoticeService.selectList(enabled, keyword));
    }

    @GetMapping("/admin/update-notices/add")
    public String add()
    {
        return "admin/update-notice/add";
    }

    @PostMapping("/admin/update-notices/add")
    @ResponseBody
    public AjaxResult addSave(UpdateNotice notice)
    {
        try
        {
            return toAjax(updateNoticeService.insert(notice));
        }
        catch (IllegalArgumentException e)
        {
            return error(e.getMessage());
        }
    }

    @GetMapping("/admin/update-notices/edit/{id}")
    public String edit(@PathVariable Long id, ModelMap mmap)
    {
        mmap.put("notice", updateNoticeService.selectById(id));
        return "admin/update-notice/edit";
    }

    @PostMapping("/admin/update-notices/edit")
    @ResponseBody
    public AjaxResult editSave(UpdateNotice notice)
    {
        try
        {
            return toAjax(updateNoticeService.update(notice));
        }
        catch (IllegalArgumentException e)
        {
            return error(e.getMessage());
        }
    }

    @GetMapping("/admin/update-notices/view/{id}")
    public String view(@PathVariable Long id, ModelMap mmap)
    {
        mmap.put("notice", updateNoticeService.selectById(id));
        return "admin/update-notice/view";
    }

    @PostMapping("/admin/update-notices/enable/{id}")
    @ResponseBody
    public AjaxResult enable(@PathVariable Long id)
    {
        return toAjax(updateNoticeService.enable(id));
    }

    @PostMapping("/admin/update-notices/disable/{id}")
    @ResponseBody
    public AjaxResult disable(@PathVariable Long id)
    {
        return toAjax(updateNoticeService.disable(id));
    }

    @PostMapping("/admin/update-notices/remove")
    @ResponseBody
    public AjaxResult remove(Long id)
    {
        return toAjax(updateNoticeService.delete(id));
    }
}
