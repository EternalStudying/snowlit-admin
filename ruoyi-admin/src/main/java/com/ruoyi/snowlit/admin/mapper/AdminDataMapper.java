package com.ruoyi.snowlit.admin.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.DeleteProvider;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.UpdateProvider;

import com.ruoyi.snowlit.admin.domain.DataWritePayload;
import com.ruoyi.snowlit.admin.domain.ManagedColumn;
import com.ruoyi.snowlit.admin.domain.ManagedTable;

public interface AdminDataMapper
{
    @SelectProvider(type = AdminDataSqlProvider.class, method = "selectList")
    List<Map<String, Object>> selectList(@Param("table") ManagedTable table, @Param("columns") List<?> columns,
            @Param("keyword") String keyword);

    @SelectProvider(type = AdminDataSqlProvider.class, method = "selectDetail")
    Map<String, Object> selectDetail(@Param("table") ManagedTable table, @Param("columns") List<?> columns,
            @Param("id") Long id);

    @InsertProvider(type = AdminDataSqlProvider.class, method = "insert")
    int insert(@Param("payload") DataWritePayload payload);

    @UpdateProvider(type = AdminDataSqlProvider.class, method = "update")
    int update(@Param("payload") DataWritePayload payload);

    @DeleteProvider(type = AdminDataSqlProvider.class, method = "hardDelete")
    int hardDelete(@Param("table") ManagedTable table, @Param("id") Long id);

    @UpdateProvider(type = AdminDataSqlProvider.class, method = "softDelete")
    int softDelete(@Param("table") ManagedTable table, @Param("id") Long id);

    @SelectProvider(type = AdminDataSqlProvider.class, method = "countReferences")
    int countReferences(@Param("table") ManagedTable table, @Param("column") ManagedColumn column,
            @Param("id") Long id);
}
