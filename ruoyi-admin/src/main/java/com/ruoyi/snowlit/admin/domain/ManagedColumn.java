package com.ruoyi.snowlit.admin.domain;

public class ManagedColumn
{
    private final String name;
    private final String columnName;
    private final String label;
    private final ColumnType type;
    private boolean nullable;
    private boolean required;
    private boolean editRequired;
    private boolean readOnly;
    private boolean listable;
    private boolean detailable = true;
    private boolean addable;
    private boolean editable;
    private boolean searchable;
    private boolean dbColumn = true;
    private String reference;

    private ManagedColumn(String name, String columnName, String label, ColumnType type)
    {
        this.name = name;
        this.columnName = columnName;
        this.label = label;
        this.type = type;
    }

    public static ManagedColumn of(String name, String label, ColumnType type)
    {
        return new ManagedColumn(name, name, label, type);
    }

    public static ManagedColumn formOnly(String name, String label, ColumnType type)
    {
        ManagedColumn column = new ManagedColumn(name, name, label, type);
        column.dbColumn = false;
        column.detailable = false;
        return column;
    }

    public ManagedColumn nullable()
    {
        nullable = true;
        return this;
    }

    public ManagedColumn required()
    {
        required = true;
        editRequired = true;
        return this;
    }

    public ManagedColumn requiredOnAdd()
    {
        required = true;
        editRequired = false;
        return this;
    }

    public ManagedColumn readOnly()
    {
        readOnly = true;
        return this;
    }

    public ManagedColumn list()
    {
        listable = true;
        return this;
    }

    public ManagedColumn noDetail()
    {
        detailable = false;
        return this;
    }

    public ManagedColumn add()
    {
        addable = true;
        return this;
    }

    public ManagedColumn edit()
    {
        editable = true;
        return this;
    }

    public ManagedColumn write()
    {
        addable = true;
        editable = true;
        return this;
    }

    public ManagedColumn search()
    {
        searchable = true;
        return this;
    }

    public ManagedColumn reference(String reference)
    {
        this.reference = reference;
        return this;
    }

    public String getName()
    {
        return name;
    }

    public String getColumnName()
    {
        return columnName;
    }

    public String getLabel()
    {
        return label;
    }

    public ColumnType getType()
    {
        return type;
    }

    public boolean isNullable()
    {
        return nullable;
    }

    public boolean isRequired()
    {
        return required;
    }

    public boolean isEditRequired()
    {
        return editRequired;
    }

    public boolean isReadOnly()
    {
        return readOnly;
    }

    public boolean isListable()
    {
        return listable;
    }

    public boolean isDetailable()
    {
        return detailable;
    }

    public boolean isAddable()
    {
        return addable;
    }

    public boolean isEditable()
    {
        return editable;
    }

    public boolean isSearchable()
    {
        return searchable;
    }

    public boolean isDbColumn()
    {
        return dbColumn;
    }

    public String getReference()
    {
        return reference;
    }
}
