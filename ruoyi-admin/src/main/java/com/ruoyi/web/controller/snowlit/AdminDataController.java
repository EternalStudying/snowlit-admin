package com.ruoyi.web.controller.snowlit;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestContextHolder;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.snowlit.admin.domain.ManagedTable;
import com.ruoyi.snowlit.admin.service.AdminDataResult;
import com.ruoyi.snowlit.admin.service.AdminDataService;

@Controller
public class AdminDataController extends BaseController
{
    private final AdminDataService dataService;

    public AdminDataController(AdminDataService dataService)
    {
        this.dataService = dataService;
    }

    @GetMapping("/admin/data")
    public String data(ModelMap mmap)
    {
        mmap.put("tables", dataService.listTables());
        return "admin/data/list";
    }

    @GetMapping("/admin/data/tables")
    @ResponseBody
    public AjaxResult tables()
    {
        return AjaxResult.success(dataService.listTables());
    }

    @PostMapping("/admin/data/{tableKey}/list")
    @ResponseBody
    public Object list(@PathVariable String tableKey, String keyword)
    {
        ManagedTable table = findTableOrNull(tableKey);
        if (table == null)
        {
            return badRequest("数据表无效");
        }
        if (RequestContextHolder.getRequestAttributes() != null)
        {
            startPage();
        }
        return getDataTable(dataService.selectList(table.getTableKey(), keyword));
    }

    @GetMapping("/admin/data/{tableKey}/view/{id}")
    public Object view(@PathVariable String tableKey, @PathVariable Long id, ModelMap mmap)
    {
        ManagedTable table = findTableOrNull(tableKey);
        if (table == null)
        {
            return badRequest("数据表无效");
        }
        putDetailModel(mmap, table, id);
        return "admin/data/view";
    }

    @GetMapping("/admin/data/{tableKey}/add")
    public Object add(@PathVariable String tableKey, ModelMap mmap)
    {
        ManagedTable table = findTableOrNull(tableKey);
        if (table == null)
        {
            return badRequest("数据表无效");
        }
        putFormModel(mmap, table, null, "add");
        return "admin/data/form";
    }

    @PostMapping("/admin/data/{tableKey}/add")
    @ResponseBody
    public Object add(@PathVariable String tableKey, HttpServletRequest request)
    {
        ManagedTable table = findTableOrNull(tableKey);
        if (table == null)
        {
            return badRequest("数据表无效");
        }
        return ajax(dataService.insert(table.getTableKey(), request.getParameterMap()));
    }

    @GetMapping("/admin/data/{tableKey}/edit/{id}")
    public Object edit(@PathVariable String tableKey, @PathVariable Long id, ModelMap mmap)
    {
        ManagedTable table = findTableOrNull(tableKey);
        if (table == null)
        {
            return badRequest("数据表无效");
        }
        putFormModel(mmap, table, id, "edit");
        return "admin/data/form";
    }

    @PostMapping("/admin/data/{tableKey}/edit")
    @ResponseBody
    public Object edit(@PathVariable String tableKey, Long id, HttpServletRequest request)
    {
        ManagedTable table = findTableOrNull(tableKey);
        if (table == null)
        {
            return badRequest("数据表无效");
        }
        return ajax(dataService.update(table.getTableKey(), id, request.getParameterMap()));
    }

    @PostMapping("/admin/data/{tableKey}/remove")
    @ResponseBody
    public Object remove(@PathVariable String tableKey, Long id)
    {
        ManagedTable table = findTableOrNull(tableKey);
        if (table == null)
        {
            return badRequest("数据表无效");
        }
        return ajax(dataService.delete(table.getTableKey(), id));
    }

    private void putDetailModel(ModelMap mmap, ManagedTable table, Long id)
    {
        mmap.put("table", table);
        mmap.put("columns", table.getDetailColumns());
        mmap.put("values", dataService.selectDetail(table.getTableKey(), id));
    }

    private void putFormModel(ModelMap mmap, ManagedTable table, Long id, String mode)
    {
        mmap.put("table", table);
        mmap.put("mode", mode);
        mmap.put("columns", "add".equals(mode) ? table.getAddColumns() : table.getEditColumns());
        mmap.put("values", id == null ? Map.of() : dataService.selectDetail(table.getTableKey(), id));
        mmap.put("id", id);
    }

    private ManagedTable findTableOrNull(String tableKey)
    {
        try
        {
            return dataService.requireTable(tableKey);
        }
        catch (IllegalArgumentException e)
        {
            return null;
        }
    }

    private ResponseEntity<AjaxResult> badRequest(String message)
    {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AjaxResult.warn(message));
    }

    private AjaxResult ajax(AdminDataResult result)
    {
        return result.isSuccess() ? AjaxResult.success(result.getMessage()) : AjaxResult.warn(result.getMessage());
    }
}
