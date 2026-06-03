package com.ruoyi.snowlit.admin.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.util.StringUtils;

import com.ruoyi.snowlit.admin.domain.DataWriteField;
import com.ruoyi.snowlit.admin.domain.DataWritePayload;
import com.ruoyi.snowlit.admin.domain.DeleteStrategy;
import com.ruoyi.snowlit.admin.domain.ManagedColumn;
import com.ruoyi.snowlit.admin.domain.ManagedTable;

public class AdminDataSqlProvider
{
    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("[A-Za-z0-9_]+");

    @SuppressWarnings("unchecked")
    public String selectList(Map<String, Object> params)
    {
        ManagedTable table = (ManagedTable) params.get("table");
        List<ManagedColumn> columns = (List<ManagedColumn>) params.get("columns");
        String keyword = (String) params.get("keyword");
        StringBuilder sql = new StringBuilder();
        sql.append("select ").append(selectColumns(columns));
        sql.append(" from ").append(q(table.getTableName())).append(" where 1 = 1");
        appendActiveWhere(sql, table);
        appendKeywordWhere(sql, table, keyword);
        sql.append(" order by ").append(q(table.getPkColumn())).append(" desc");
        return sql.toString();
    }

    @SuppressWarnings("unchecked")
    public String selectDetail(Map<String, Object> params)
    {
        ManagedTable table = (ManagedTable) params.get("table");
        List<ManagedColumn> columns = (List<ManagedColumn>) params.get("columns");
        StringBuilder sql = new StringBuilder();
        sql.append("select ").append(selectColumns(columns));
        sql.append(" from ").append(q(table.getTableName()));
        sql.append(" where ").append(q(table.getPkColumn())).append(" = #{id}");
        appendActiveWhere(sql, table);
        sql.append(" limit 1");
        return sql.toString();
    }

    public String insert(Map<String, Object> params)
    {
        DataWritePayload payload = (DataWritePayload) params.get("payload");
        List<String> columns = new ArrayList<>();
        List<String> values = new ArrayList<>();
        List<DataWriteField> fields = payload.getFields();
        for (int i = 0; i < fields.size(); i++)
        {
            DataWriteField field = fields.get(i);
            columns.add(q(field.getColumnName()));
            values.add(field.isCurrentTimestamp() ? "now()" : "#{payload.fields[" + i + "].value}");
        }
        return "insert into " + q(payload.getTable().getTableName()) + " (" + String.join(", ", columns)
                + ") values (" + String.join(", ", values) + ")";
    }

    public String update(Map<String, Object> params)
    {
        DataWritePayload payload = (DataWritePayload) params.get("payload");
        List<String> sets = new ArrayList<>();
        List<DataWriteField> fields = payload.getFields();
        for (int i = 0; i < fields.size(); i++)
        {
            DataWriteField field = fields.get(i);
            String value = field.isCurrentTimestamp() ? "now()" : "#{payload.fields[" + i + "].value}";
            sets.add(q(field.getColumnName()) + " = " + value);
        }
        return "update " + q(payload.getTable().getTableName()) + " set " + String.join(", ", sets)
                + " where " + q(payload.getTable().getPkColumn()) + " = #{payload.id}";
    }

    public String hardDelete(Map<String, Object> params)
    {
        ManagedTable table = (ManagedTable) params.get("table");
        return "delete from " + q(table.getTableName()) + " where " + q(table.getPkColumn()) + " = #{id}";
    }

    public String softDelete(Map<String, Object> params)
    {
        ManagedTable table = (ManagedTable) params.get("table");
        StringBuilder sql = new StringBuilder();
        sql.append("update ").append(q(table.getTableName())).append(" set ");
        if (table.getDeleteStrategy() == DeleteStrategy.SOFT_FLAG_AND_TIME)
        {
            sql.append(q("deleted")).append(" = 1, ").append(q("deleted_at")).append(" = now()");
            sql.append(" where ").append(q(table.getPkColumn())).append(" = #{id} and ").append(q("deleted"))
                    .append(" = 0");
            return sql.toString();
        }
        sql.append(q("deleted_at")).append(" = now()");
        sql.append(" where ").append(q(table.getPkColumn())).append(" = #{id} and ").append(q("deleted_at"))
                .append(" is null");
        return sql.toString();
    }

    public String countReferences(Map<String, Object> params)
    {
        ManagedTable table = (ManagedTable) params.get("table");
        ManagedColumn column = (ManagedColumn) params.get("column");
        StringBuilder sql = new StringBuilder();
        sql.append("select count(1) from ").append(q(table.getTableName()));
        sql.append(" where ").append(q(column.getColumnName())).append(" = #{id}");
        appendActiveWhere(sql, table);
        return sql.toString();
    }

    private static String selectColumns(List<ManagedColumn> columns)
    {
        List<String> parts = new ArrayList<>();
        for (ManagedColumn column : columns)
        {
            parts.add(q(column.getColumnName()) + " as " + q(column.getName()));
        }
        return String.join(", ", parts);
    }

    private static void appendActiveWhere(StringBuilder sql, ManagedTable table)
    {
        if (table.getDeleteStrategy() == DeleteStrategy.SOFT_FLAG_AND_TIME)
        {
            sql.append(" and ").append(q("deleted")).append(" = 0");
        }
        else if (table.getDeleteStrategy() == DeleteStrategy.SOFT_TIME_ONLY)
        {
            sql.append(" and ").append(q("deleted_at")).append(" is null");
        }
    }

    private static void appendKeywordWhere(StringBuilder sql, ManagedTable table, String keyword)
    {
        if (!StringUtils.hasText(keyword))
        {
            return;
        }
        List<String> conditions = new ArrayList<>();
        for (ManagedColumn column : table.getSearchColumns())
        {
            conditions.add("cast(" + q(column.getColumnName()) + " as char) like concat('%', #{keyword}, '%')");
        }
        if (!conditions.isEmpty())
        {
            sql.append(" and (").append(String.join(" or ", conditions)).append(")");
        }
    }

    private static String q(String identifier)
    {
        if (!SAFE_IDENTIFIER.matcher(identifier).matches())
        {
            throw new IllegalArgumentException("Unsafe SQL identifier: " + identifier);
        }
        return "`" + identifier + "`";
    }
}
