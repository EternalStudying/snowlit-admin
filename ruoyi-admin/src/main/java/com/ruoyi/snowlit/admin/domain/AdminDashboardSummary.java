package com.ruoyi.snowlit.admin.domain;

public class AdminDashboardSummary
{
    private Long userCount;
    private Long albumCount;
    private Long photoCount;
    private Long wishCount;
    private Long diaryCount;
    private Long messageCount;
    private Long pendingFeedbackCount;
    private String activeNoticeTitle;

    public Long getUserCount()
    {
        return userCount;
    }

    public void setUserCount(Long userCount)
    {
        this.userCount = userCount;
    }

    public Long getAlbumCount()
    {
        return albumCount;
    }

    public void setAlbumCount(Long albumCount)
    {
        this.albumCount = albumCount;
    }

    public Long getPhotoCount()
    {
        return photoCount;
    }

    public void setPhotoCount(Long photoCount)
    {
        this.photoCount = photoCount;
    }

    public Long getWishCount()
    {
        return wishCount;
    }

    public void setWishCount(Long wishCount)
    {
        this.wishCount = wishCount;
    }

    public Long getDiaryCount()
    {
        return diaryCount;
    }

    public void setDiaryCount(Long diaryCount)
    {
        this.diaryCount = diaryCount;
    }

    public Long getMessageCount()
    {
        return messageCount;
    }

    public void setMessageCount(Long messageCount)
    {
        this.messageCount = messageCount;
    }

    public Long getPendingFeedbackCount()
    {
        return pendingFeedbackCount;
    }

    public void setPendingFeedbackCount(Long pendingFeedbackCount)
    {
        this.pendingFeedbackCount = pendingFeedbackCount;
    }

    public String getActiveNoticeTitle()
    {
        return activeNoticeTitle;
    }

    public void setActiveNoticeTitle(String activeNoticeTitle)
    {
        this.activeNoticeTitle = activeNoticeTitle;
    }
}
