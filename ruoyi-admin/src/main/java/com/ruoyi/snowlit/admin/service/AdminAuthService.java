package com.ruoyi.snowlit.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.ruoyi.snowlit.admin.domain.AdminLoginUser;
import com.ruoyi.snowlit.admin.domain.AdminUser;
import com.ruoyi.snowlit.admin.mapper.AdminUserMapper;

@Service
public class AdminAuthService
{
    private final AdminUserMapper adminUserMapper;
    private final AdminPasswordService passwordService;

    public AdminAuthService(AdminUserMapper adminUserMapper, AdminPasswordService passwordService)
    {
        this.adminUserMapper = adminUserMapper;
        this.passwordService = passwordService;
    }

    public AdminLoginUser login(String username, String password)
    {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password))
        {
            throw new IllegalArgumentException("请输入用户名和密码");
        }
        AdminUser user = adminUserMapper.selectByUsername(username.trim());
        if (user == null || !Boolean.TRUE.equals(user.getEnabled()))
        {
            throw new IllegalArgumentException("管理员账号不存在或已停用");
        }
        if (!passwordService.matches(user.getUsername(), password, user.getPasswordSalt(), user.getPasswordHash()))
        {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        adminUserMapper.updateLastLoginAt(user.getId());
        return new AdminLoginUser(user.getId(), user.getUsername(), user.getDisplayName());
    }
}
