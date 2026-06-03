package com.ruoyi.snowlit.admin.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.ibatis.exceptions.PersistenceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ruoyi.snowlit.admin.domain.ColumnType;
import com.ruoyi.snowlit.admin.domain.DataWriteField;
import com.ruoyi.snowlit.admin.domain.DataWritePayload;
import com.ruoyi.snowlit.admin.domain.DeleteStrategy;
import com.ruoyi.snowlit.admin.domain.ManagedColumn;
import com.ruoyi.snowlit.admin.domain.ManagedTable;
import com.ruoyi.snowlit.admin.mapper.AdminDataMapper;

@Service
public class AdminDataService
{
    private static final String ADMIN_USER_TABLE = "admin_user";
    private static final String USERS_TABLE = "users";
    private static final String ADMIN_PASSWORD_FIELD = "password";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final BCryptPasswordEncoder USER_PASSWORD_ENCODER = new BCryptPasswordEncoder();

    private final AdminDataMapper dataMapper;
    private final AdminPasswordService passwordService;
    private final List<ManagedTable> tables;
    private final Map<String, ManagedTable> tableMap;

    public AdminDataService(AdminDataMapper dataMapper, AdminPasswordService passwordService)
    {
        this.dataMapper = dataMapper;
        this.passwordService = passwordService;
        this.tables = Collections.unmodifiableList(AdminDataRegistry.tables());
        this.tableMap = tables.stream().collect(Collectors.toMap(ManagedTable::getTableKey, Function.identity(),
                (left, right) -> left, LinkedHashMap::new));
    }

    public List<ManagedTable> listTables()
    {
        return tables;
    }

    public ManagedTable requireTable(String tableKey)
    {
        ManagedTable table = tableMap.get(tableKey);
        if (table == null)
        {
            throw new IllegalArgumentException("数据表无效");
        }
        return table;
    }

    public List<Map<String, Object>> selectList(String tableKey, String keyword)
    {
        ManagedTable table = requireTable(tableKey);
        return dataMapper.selectList(table, table.getListColumns(), keyword);
    }

    public Map<String, Object> selectDetail(String tableKey, Long id)
    {
        ManagedTable table = requireTable(tableKey);
        Map<String, Object> detail = dataMapper.selectDetail(table, table.getDetailColumns(), id);
        return detail == null ? Collections.emptyMap() : detail;
    }

    public AdminDataResult insert(String tableKey, Map<String, String[]> params)
    {
        ManagedTable table = requireTable(tableKey);
        try
        {
            DataWritePayload payload = buildPayload(table, null, params, true);
            return AdminDataResult.success(dataMapper.insert(payload));
        }
        catch (IllegalArgumentException e)
        {
            return AdminDataResult.failure(e.getMessage());
        }
        catch (RuntimeException e)
        {
            return handleWriteException(e);
        }
    }

    public AdminDataResult update(String tableKey, Long id, Map<String, String[]> params)
    {
        ManagedTable table = requireTable(tableKey);
        try
        {
            DataWritePayload payload = buildPayload(table, id, params, false);
            return AdminDataResult.success(dataMapper.update(payload));
        }
        catch (IllegalArgumentException e)
        {
            return AdminDataResult.failure(e.getMessage());
        }
        catch (RuntimeException e)
        {
            return handleWriteException(e);
        }
    }

    public AdminDataResult delete(String tableKey, Long id)
    {
        ManagedTable table = requireTable(tableKey);
        try
        {
            AdminDataResult referenceCheck = checkReferencesBeforeHardDelete(table, id);
            if (referenceCheck != null)
            {
                return referenceCheck;
            }
            int rows = table.getDeleteStrategy() == DeleteStrategy.HARD ? dataMapper.hardDelete(table, id)
                    : dataMapper.softDelete(table, id);
            return AdminDataResult.success(rows);
        }
        catch (RuntimeException e)
        {
            return handleWriteException(e);
        }
    }

    private DataWritePayload buildPayload(ManagedTable table, Long id, Map<String, String[]> params, boolean insert)
    {
        List<DataWriteField> fields = new ArrayList<>();
        List<ManagedColumn> columns = insert ? table.getAddColumns() : table.getEditColumns();
        for (ManagedColumn column : columns)
        {
            if (!column.isDbColumn())
            {
                continue;
            }
            if (!params.containsKey(column.getName()))
            {
                if (isRequired(column, insert))
                {
                    throw new IllegalArgumentException(column.getLabel() + "不能为空");
                }
                continue;
            }
            Object value = convertValue(column, first(params.get(column.getName())), insert);
            if (value == SkipValue.INSTANCE)
            {
                continue;
            }
            fields.add(new DataWriteField(column.getColumnName(), value));
        }
        applyAdminPassword(table, id, params, insert, fields);
        applyAutomaticFields(table, insert, fields);
        if (fields.isEmpty())
        {
            throw new IllegalArgumentException("没有可写入的字段");
        }
        return new DataWritePayload(table, id, fields);
    }

    private void applyAdminPassword(ManagedTable table, Long id, Map<String, String[]> params, boolean insert,
            List<DataWriteField> fields)
    {
        if (!ADMIN_USER_TABLE.equals(table.getTableKey()) && !USERS_TABLE.equals(table.getTableKey()))
        {
            return;
        }
        String password = first(params.get(ADMIN_PASSWORD_FIELD));
        if (insert && !StringUtils.hasText(password))
        {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (!StringUtils.hasText(password))
        {
            return;
        }
        String username = first(params.get("username"));
        if (!insert)
        {
            Map<String, Object> detail = dataMapper.selectDetail(table, table.getDetailColumns(), id);
            username = detail == null ? null : String.valueOf(detail.get("username"));
        }
        if (!StringUtils.hasText(username))
        {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (USERS_TABLE.equals(table.getTableKey()))
        {
            fields.add(new DataWriteField("password_hash", USER_PASSWORD_ENCODER.encode(password)));
            return;
        }
        String salt = passwordService.generateSalt();
        fields.add(new DataWriteField("password_hash", passwordService.hash(username, password, salt)));
        fields.add(new DataWriteField("password_salt", salt));
    }

    private void applyAutomaticFields(ManagedTable table, boolean insert, List<DataWriteField> fields)
    {
        if (insert && table.hasDbColumn("created_at"))
        {
            addIfAbsent(fields, "created_at", true);
        }
        if (table.hasDbColumn("updated_at"))
        {
            addIfAbsent(fields, "updated_at", true);
        }
        if (insert && table.hasDbColumn("deleted"))
        {
            addIfAbsent(fields, "deleted", 0);
        }
    }

    private Object convertValue(ManagedColumn column, String rawValue, boolean insert)
    {
        boolean required = isRequired(column, insert);
        if (!StringUtils.hasText(rawValue))
        {
            if (required)
            {
                throw new IllegalArgumentException(column.getLabel() + "不能为空");
            }
            if (column.isNullable())
            {
                return null;
            }
            return SkipValue.INSTANCE;
        }
        String value = rawValue.trim();
        try
        {
            ColumnType type = column.getType();
            switch (type)
            {
                case BOOLEAN:
                    return ("1".equals(value) || "true".equalsIgnoreCase(value) || "on".equalsIgnoreCase(value)) ? 1 : 0;
                case DATE:
                    return parseDate(column, value);
                case DATETIME:
                    return parseDateTime(column, value);
                case INTEGER:
                    return Integer.valueOf(value);
                case LONG:
                    return Long.valueOf(value);
                case DECIMAL:
                    return Double.valueOf(value);
                default:
                    return value;
            }
        }
        catch (NumberFormatException e)
        {
            throw new IllegalArgumentException(column.getLabel() + "格式无效");
        }
    }

    private AdminDataResult checkReferencesBeforeHardDelete(ManagedTable table, Long id)
    {
        if (table.getDeleteStrategy() != DeleteStrategy.HARD)
        {
            return null;
        }
        String reference = table.getTableName() + "." + table.getPkColumn();
        List<String> summaries = new ArrayList<>();
        for (ManagedTable childTable : tables)
        {
            for (ManagedColumn column : childTable.getColumns())
            {
                if (reference.equals(column.getReference()))
                {
                    int count = dataMapper.countReferences(childTable, column, id);
                    if (count > 0)
                    {
                        summaries.add(childTable.getDisplayName() + " " + count + " 条");
                    }
                }
            }
        }
        if (summaries.isEmpty())
        {
            return null;
        }
        return AdminDataResult.failure("删除失败：存在关联数据（" + String.join("，", summaries) + "），请先处理关联数据");
    }

    private LocalDate parseDate(ManagedColumn column, String value)
    {
        try
        {
            return LocalDate.parse(value);
        }
        catch (DateTimeParseException e)
        {
            throw new IllegalArgumentException(column.getLabel() + "格式无效");
        }
    }

    private LocalDateTime parseDateTime(ManagedColumn column, String value)
    {
        try
        {
            String normalized = value.replace('T', ' ').replaceFirst("\\.\\d+$", "");
            if (normalized.length() == 10)
            {
                normalized = normalized + " 00:00:00";
            }
            else if (normalized.length() == 16)
            {
                normalized = normalized + ":00";
            }
            return LocalDateTime.parse(normalized, DATE_TIME_FORMATTER);
        }
        catch (DateTimeParseException e)
        {
            throw new IllegalArgumentException(column.getLabel() + "格式无效");
        }
    }

    private boolean isRequired(ManagedColumn column, boolean insert)
    {
        return insert ? column.isRequired() : column.isEditRequired();
    }

    private AdminDataResult handleWriteException(RuntimeException e)
    {
        if (isIntegrityException(e))
        {
            return AdminDataResult.failure("操作失败：存在关联数据或唯一约束冲突，请检查后重试");
        }
        return AdminDataResult.failure("操作失败：数据格式或约束不符合要求，请检查后重试");
    }

    private boolean isIntegrityException(Throwable e)
    {
        Throwable current = e;
        while (current != null)
        {
            if (current instanceof DataIntegrityViolationException || current instanceof PersistenceException)
            {
                String message = current.getMessage();
                return message == null || message.contains("constraint") || message.contains("Duplicate")
                        || message.contains("foreign") || message.contains("23000");
            }
            current = current.getCause();
        }
        return false;
    }

    private void addIfAbsent(List<DataWriteField> fields, String columnName, Object value)
    {
        for (DataWriteField field : fields)
        {
            if (field.getColumnName().equals(columnName))
            {
                return;
            }
        }
        fields.add(new DataWriteField(columnName, value, Boolean.TRUE.equals(value)));
    }

    private String first(String[] values)
    {
        return values == null || values.length == 0 ? null : values[0];
    }

    private enum SkipValue
    {
        INSTANCE
    }
}
