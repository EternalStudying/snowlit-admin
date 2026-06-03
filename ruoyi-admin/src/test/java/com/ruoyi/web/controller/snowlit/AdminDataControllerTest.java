package com.ruoyi.web.controller.snowlit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ModelMap;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.snowlit.admin.domain.DataWritePayload;
import com.ruoyi.snowlit.admin.domain.ManagedColumn;
import com.ruoyi.snowlit.admin.domain.ManagedTable;
import com.ruoyi.snowlit.admin.mapper.AdminDataMapper;
import com.ruoyi.snowlit.admin.service.AdminDataService;
import com.ruoyi.snowlit.admin.service.AdminPasswordService;

class AdminDataControllerTest
{
    @Test
    void tablesReturnsMetadata()
    {
        AdminDataController controller = controller();

        AjaxResult result = controller.tables();

        assertEquals(AjaxResult.Type.SUCCESS.value(), result.get(AjaxResult.CODE_TAG));
        List<?> tables = assertInstanceOf(List.class, result.get(AjaxResult.DATA_TAG));
        assertEquals(17, tables.size());
    }

    @Test
    void listViewAddEditRemoveBasicBranches()
    {
        AdminDataController controller = controller();

        Object list = controller.list("albums", null);
        assertInstanceOf(TableDataInfo.class, list);

        ModelMap viewModel = new ModelMap();
        assertEquals("admin/data/view", controller.view("albums", 1L, viewModel));
        assertEquals("albums", ((ManagedTable) viewModel.get("table")).getTableKey());

        ModelMap addModel = new ModelMap();
        assertEquals("admin/data/form", controller.add("albums", addModel));

        ModelMap editModel = new ModelMap();
        assertEquals("admin/data/form", controller.edit("albums", 1L, editModel));

        AjaxResult remove = assertInstanceOf(AjaxResult.class, controller.remove("albums", 1L));
        assertEquals(AjaxResult.Type.SUCCESS.value(), remove.get(AjaxResult.CODE_TAG));
    }

    @Test
    void unknownTableKeyReturnsBadRequest()
    {
        AdminDataController controller = controller();

        String deprecatedTable = join("auth", "user");
        assertBadRequest(controller.list(deprecatedTable, null));
        assertBadRequest(controller.view(deprecatedTable, 1L, new ModelMap()));
        assertBadRequest(controller.add(deprecatedTable, new ModelMap()));
        assertBadRequest(controller.edit(deprecatedTable, 1L, new ModelMap()));
        assertBadRequest(controller.remove(deprecatedTable, 1L));
    }

    @Test
    void referencedHardDeleteReturnsWarnCode()
    {
        SuccessfulAdminDataMapper mapper = new SuccessfulAdminDataMapper();
        mapper.referenceTableKey = "photos";
        mapper.referenceCount = 1;
        AdminDataController controller = controller(mapper);

        AjaxResult remove = assertInstanceOf(AjaxResult.class, controller.remove("albums", 1L));

        assertEquals(AjaxResult.Type.WARN.value(), remove.get(AjaxResult.CODE_TAG));
    }

    private static void assertBadRequest(Object response)
    {
        ResponseEntity<?> entity = assertInstanceOf(ResponseEntity.class, response);
        assertEquals(HttpStatus.BAD_REQUEST, entity.getStatusCode());
    }

    private static String join(String... parts)
    {
        return String.join("_", parts);
    }

    private static AdminDataController controller()
    {
        return controller(new SuccessfulAdminDataMapper());
    }

    private static AdminDataController controller(SuccessfulAdminDataMapper mapper)
    {
        return new AdminDataController(new AdminDataService(mapper, new AdminPasswordService()));
    }

    private static class SuccessfulAdminDataMapper implements AdminDataMapper
    {
        private String referenceTableKey;
        private int referenceCount;

        @Override
        public List<Map<String, Object>> selectList(ManagedTable table, List<?> columns, String keyword)
        {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put(table.getPkColumn(), 1L);
            return Collections.singletonList(row);
        }

        @Override
        public Map<String, Object> selectDetail(ManagedTable table, List<?> columns, Long id)
        {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put(table.getPkColumn(), id);
            return row;
        }

        @Override
        public int insert(DataWritePayload payload)
        {
            return 1;
        }

        @Override
        public int update(DataWritePayload payload)
        {
            return 1;
        }

        @Override
        public int hardDelete(ManagedTable table, Long id)
        {
            return 1;
        }

        @Override
        public int softDelete(ManagedTable table, Long id)
        {
            return 1;
        }

        @Override
        public int countReferences(ManagedTable table, ManagedColumn column, Long id)
        {
            return table.getTableKey().equals(referenceTableKey) ? referenceCount : 0;
        }
    }
}
