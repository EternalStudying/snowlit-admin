package com.ruoyi.web.controller.snowlit;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.snowlit.admin.domain.ContentDetail;
import com.ruoyi.snowlit.admin.domain.ContentSaveRequest;
import com.ruoyi.snowlit.admin.service.AdminContentService;

@Controller
public class AdminContentController extends BaseController
{
    private final AdminContentService contentService;

    public AdminContentController(AdminContentService contentService)
    {
        this.contentService = contentService;
    }

    @GetMapping("/admin/content")
    public String content()
    {
        return "admin/content/list";
    }

    @PostMapping("/admin/content/list")
    @ResponseBody
    public Object list(String module, String keyword, String beginTime, String endTime)
    {
        if (!contentService.isSupportedModule(module))
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AjaxResult.warn("内容模块无效"));
        }
        startPage();
        return getDataTable(contentService.selectList(module, keyword, beginTime, endTime));
    }

    @GetMapping("/admin/content/view/{module}/{id}")
    public Object view(@PathVariable String module, @PathVariable Long id, ModelMap mmap)
    {
        if (!contentService.isSupportedModule(module))
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AjaxResult.warn("内容模块无效"));
        }
        mmap.put("detail", contentService.selectDetail(module, id));
        return "admin/content/view";
    }

    @GetMapping("/admin/content/add/{module}")
    public Object add(@PathVariable String module, ModelMap mmap)
    {
        if (!contentService.isManageableModule(module))
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AjaxResult.warn("该模块不可管理"));
        }
        putFormModel(mmap, module, null, "add");
        return "admin/content/form";
    }

    @PostMapping("/admin/content/add")
    @ResponseBody
    public AjaxResult add(ContentSaveRequest request)
    {
        if (!contentService.isManageableModule(request.getModule()))
        {
            return AjaxResult.warn("该模块不可管理");
        }
        return toAjax(contentService.insert(request));
    }

    @GetMapping("/admin/content/edit/{module}/{id}")
    public Object edit(@PathVariable String module, @PathVariable Long id, ModelMap mmap)
    {
        if (!contentService.isManageableModule(module))
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AjaxResult.warn("该模块不可管理"));
        }
        putFormModel(mmap, module, id, "edit");
        return "admin/content/form";
    }

    @PostMapping("/admin/content/edit")
    @ResponseBody
    public AjaxResult edit(ContentSaveRequest request)
    {
        if (!contentService.isManageableModule(request.getModule()))
        {
            return AjaxResult.warn("该模块不可管理");
        }
        return toAjax(contentService.update(request));
    }

    @PostMapping("/admin/content/remove")
    @ResponseBody
    public AjaxResult remove(String module, Long id)
    {
        if (!contentService.isManageableModule(module))
        {
            return AjaxResult.warn("该模块不可管理");
        }
        return toAjax(contentService.delete(module, id));
    }

    private void putFormModel(ModelMap mmap, String module, Long id, String mode)
    {
        mmap.put("module", module);
        mmap.put("moduleName", moduleName(module));
        mmap.put("mode", mode);
        if (id != null)
        {
            ContentDetail detail = contentService.selectDetail(module, id);
            mmap.put("detail", detail);
            mmap.put("fields", detail.getFields());
            mmap.put("id", id);
        }
    }

    private String moduleName(String module)
    {
        switch (module)
        {
            case "albums":
                return "相册";
            case "photos":
                return "照片";
            case "wishes":
                return "清单";
            case "diaries":
                return "日记";
            case "messages":
                return "留言";
            case "moments":
                return "故事时间线";
            default:
                return "内容";
        }
    }
}
