package com.ruoyi.snowlit.admin.mapper;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.snowlit.admin.domain.AdminUser;

public interface AdminUserMapper
{
    AdminUser selectByUsername(@Param("username") String username);

    AdminUser selectById(@Param("id") Long id);

    int countAdmins();

    int insertAdminUser(AdminUser adminUser);

    int updateLastLoginAt(@Param("id") Long id);
}
