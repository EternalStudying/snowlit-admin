package com.ruoyi.snowlit.admin.domain;

import java.util.Date;

public class AdminRecentFeedback
{
    private Long id;
    private String type;
    private String status;
    private String title;
    private String submitUser;
    private Date createdAt;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getSubmitUser()
    {
        return submitUser;
    }

    public void setSubmitUser(String submitUser)
    {
        this.submitUser = submitUser;
    }

    public Date getCreatedAt()
    {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt)
    {
        this.createdAt = createdAt;
    }
}
