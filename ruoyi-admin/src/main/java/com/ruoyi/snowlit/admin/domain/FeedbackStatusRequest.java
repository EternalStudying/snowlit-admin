package com.ruoyi.snowlit.admin.domain;

public class FeedbackStatusRequest
{
    private Long id;
    private String status;
    private String processRemark;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getProcessRemark()
    {
        return processRemark;
    }

    public void setProcessRemark(String processRemark)
    {
        this.processRemark = processRemark;
    }
}
