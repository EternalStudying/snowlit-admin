package com.ruoyi.snowlit.admin.domain;

public class DataWriteField
{
    private final String columnName;
    private final Object value;
    private final boolean currentTimestamp;

    public DataWriteField(String columnName, Object value)
    {
        this(columnName, value, false);
    }

    public DataWriteField(String columnName, Object value, boolean currentTimestamp)
    {
        this.columnName = columnName;
        this.value = value;
        this.currentTimestamp = currentTimestamp;
    }

    public String getColumnName()
    {
        return columnName;
    }

    public Object getValue()
    {
        return value;
    }

    public boolean isCurrentTimestamp()
    {
        return currentTimestamp;
    }
}
