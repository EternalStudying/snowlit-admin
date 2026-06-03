package com.ruoyi.snowlit.admin.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataWritePayload
{
    private final ManagedTable table;
    private final Long id;
    private final List<DataWriteField> fields;

    public DataWritePayload(ManagedTable table, Long id, List<DataWriteField> fields)
    {
        this.table = table;
        this.id = id;
        this.fields = Collections.unmodifiableList(new ArrayList<>(fields));
    }

    public ManagedTable getTable()
    {
        return table;
    }

    public Long getId()
    {
        return id;
    }

    public List<DataWriteField> getFields()
    {
        return fields;
    }
}
