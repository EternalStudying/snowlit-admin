package com.ruoyi.snowlit.admin.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ManagedTable
{
    private final String tableKey;
    private final String displayName;
    private final String tableName;
    private final String pkColumn;
    private final DeleteStrategy deleteStrategy;
    private final List<ManagedColumn> columns;

    public ManagedTable(String tableKey, String displayName, String tableName, String pkColumn,
            DeleteStrategy deleteStrategy, List<ManagedColumn> columns)
    {
        this.tableKey = tableKey;
        this.displayName = displayName;
        this.tableName = tableName;
        this.pkColumn = pkColumn;
        this.deleteStrategy = deleteStrategy;
        this.columns = Collections.unmodifiableList(new ArrayList<>(columns));
    }

    public String getTableKey()
    {
        return tableKey;
    }

    public String getDisplayName()
    {
        return displayName;
    }

    public String getTableName()
    {
        return tableName;
    }

    public String getPkColumn()
    {
        return pkColumn;
    }

    public DeleteStrategy getDeleteStrategy()
    {
        return deleteStrategy;
    }

    public List<ManagedColumn> getColumns()
    {
        return columns;
    }

    public List<ManagedColumn> getListColumns()
    {
        return filter(ColumnView.LIST);
    }

    public List<ManagedColumn> getDetailColumns()
    {
        return filter(ColumnView.DETAIL);
    }

    public List<ManagedColumn> getAddColumns()
    {
        return filter(ColumnView.ADD);
    }

    public List<ManagedColumn> getEditColumns()
    {
        return filter(ColumnView.EDIT);
    }

    public List<ManagedColumn> getSearchColumns()
    {
        return filter(ColumnView.SEARCH);
    }

    public ManagedColumn findColumn(String name)
    {
        for (ManagedColumn column : columns)
        {
            if (column.getName().equals(name))
            {
                return column;
            }
        }
        return null;
    }

    public boolean hasDbColumn(String columnName)
    {
        for (ManagedColumn column : columns)
        {
            if (column.isDbColumn() && column.getColumnName().equals(columnName))
            {
                return true;
            }
        }
        return false;
    }

    public boolean isSoftDelete()
    {
        return deleteStrategy != DeleteStrategy.HARD;
    }

    private List<ManagedColumn> filter(ColumnView view)
    {
        List<ManagedColumn> result = new ArrayList<>();
        for (ManagedColumn column : columns)
        {
            boolean match;
            switch (view)
            {
                case LIST:
                    match = column.isDbColumn() && column.isListable();
                    break;
                case DETAIL:
                    match = column.isDbColumn() && column.isDetailable();
                    break;
                case ADD:
                    match = column.isAddable() && !column.isReadOnly();
                    break;
                case EDIT:
                    match = column.isEditable() && !column.isReadOnly();
                    break;
                case SEARCH:
                    match = column.isDbColumn() && column.isSearchable();
                    break;
                default:
                    match = false;
            }
            if (match)
            {
                result.add(column);
            }
        }
        return result;
    }

    private enum ColumnView
    {
        LIST,
        DETAIL,
        ADD,
        EDIT,
        SEARCH
    }
}
