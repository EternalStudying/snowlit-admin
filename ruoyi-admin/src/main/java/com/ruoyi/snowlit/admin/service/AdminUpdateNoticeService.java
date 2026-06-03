package com.ruoyi.snowlit.admin.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.ruoyi.snowlit.admin.domain.UpdateNotice;
import com.ruoyi.snowlit.admin.mapper.AdminUpdateNoticeMapper;

@Service
public class AdminUpdateNoticeService
{
    private final AdminUpdateNoticeMapper updateNoticeMapper;

    public AdminUpdateNoticeService(AdminUpdateNoticeMapper updateNoticeMapper)
    {
        this.updateNoticeMapper = updateNoticeMapper;
    }

    public List<UpdateNotice> selectList(Boolean enabled, String keyword)
    {
        return updateNoticeMapper.selectList(enabled, keyword);
    }

    public UpdateNotice selectById(Long id)
    {
        return updateNoticeMapper.selectById(id);
    }

    @Transactional
    public int insert(UpdateNotice notice)
    {
        prepareForSave(notice);
        if (Boolean.TRUE.equals(notice.getEnabled()))
        {
            updateNoticeMapper.disableByClientType(notice.getClientType(), null);
        }
        return updateNoticeMapper.insert(notice);
    }

    @Transactional
    public int update(UpdateNotice notice)
    {
        if (notice.getId() == null)
        {
            throw new IllegalArgumentException("缺少公告 ID");
        }
        prepareForSave(notice);
        if (Boolean.TRUE.equals(notice.getEnabled()))
        {
            updateNoticeMapper.disableByClientType(notice.getClientType(), notice.getId());
        }
        return updateNoticeMapper.update(notice);
    }

    @Transactional
    public int enable(Long id)
    {
        UpdateNotice notice = selectById(id);
        if (notice == null)
        {
            return 0;
        }
        updateNoticeMapper.disableByClientType(notice.getClientType(), id);
        return updateNoticeMapper.enableById(id);
    }

    public int disable(Long id)
    {
        return updateNoticeMapper.disableById(id);
    }

    public int delete(Long id)
    {
        return updateNoticeMapper.deleteById(id);
    }

    private void prepareForSave(UpdateNotice notice)
    {
        if (notice == null)
        {
            throw new IllegalArgumentException("公告数据不能为空");
        }
        if (!StringUtils.hasText(notice.getTitle()))
        {
            throw new IllegalArgumentException("请输入公告标题");
        }
        if (!StringUtils.hasText(notice.getClientType()))
        {
            notice.setClientType("web");
        }
        if (!StringUtils.hasText(notice.getVersion()))
        {
            throw new IllegalArgumentException("请输入版本号");
        }
        if (!StringUtils.hasText(notice.getItemsJson()))
        {
            throw new IllegalArgumentException("请输入公告内容");
        }
        if (notice.getPublishedAt() == null)
        {
            notice.setPublishedAt(new Date());
        }
        if (notice.getEnabled() == null)
        {
            notice.setEnabled(false);
        }
    }
}
