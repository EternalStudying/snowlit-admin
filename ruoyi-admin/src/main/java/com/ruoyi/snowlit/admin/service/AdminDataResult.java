package com.ruoyi.snowlit.admin.service;

public class AdminDataResult
{
    private final boolean success;
    private final String message;
    private final int rows;

    private AdminDataResult(boolean success, String message, int rows)
    {
        this.success = success;
        this.message = message;
        this.rows = rows;
    }

    public static AdminDataResult success(int rows)
    {
        return new AdminDataResult(rows > 0, rows > 0 ? "操作成功" : "未找到可操作的数据", rows);
    }

    public static AdminDataResult failure(String message)
    {
        return new AdminDataResult(false, message, 0);
    }

    public boolean isSuccess()
    {
        return success;
    }

    public String getMessage()
    {
        return message;
    }

    public int getRows()
    {
        return rows;
    }
}
