package com.ruoyi.snowlit.admin.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.snowlit.admin.domain.UserFeedback;

public interface AdminFeedbackMapper
{
    List<UserFeedback> selectList(@Param("type") String type, @Param("status") String status,
            @Param("keyword") String keyword, @Param("beginTime") String beginTime, @Param("endTime") String endTime);

    UserFeedback selectById(@Param("id") Long id);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int deleteById(@Param("id") Long id);
}
