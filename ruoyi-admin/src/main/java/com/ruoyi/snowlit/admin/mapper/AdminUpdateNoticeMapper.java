package com.ruoyi.snowlit.admin.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.snowlit.admin.domain.UpdateNotice;

public interface AdminUpdateNoticeMapper
{
    List<UpdateNotice> selectList(@Param("enabled") Boolean enabled, @Param("keyword") String keyword);

    UpdateNotice selectById(@Param("id") Long id);

    int insert(UpdateNotice notice);

    int update(UpdateNotice notice);

    int disableByClientType(@Param("clientType") String clientType, @Param("excludeId") Long excludeId);

    int enableById(@Param("id") Long id);

    int disableById(@Param("id") Long id);

    int deleteById(@Param("id") Long id);
}
