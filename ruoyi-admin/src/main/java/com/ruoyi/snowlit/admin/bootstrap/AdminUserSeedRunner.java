package com.ruoyi.snowlit.admin.bootstrap;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.ruoyi.snowlit.admin.domain.AdminUser;
import com.ruoyi.snowlit.admin.mapper.AdminUserMapper;
import com.ruoyi.snowlit.admin.service.AdminPasswordService;

@Component
public class AdminUserSeedRunner implements CommandLineRunner
{
    private final AdminUserMapper adminUserMapper;
    private final AdminPasswordService passwordService;

    public AdminUserSeedRunner(AdminUserMapper adminUserMapper, AdminPasswordService passwordService)
    {
        this.adminUserMapper = adminUserMapper;
        this.passwordService = passwordService;
    }

    @Override
    public void run(String... args)
    {
        if (adminUserMapper.countAdmins() > 0)
        {
            return;
        }
        String username = System.getenv().getOrDefault("SNOWLIT_ADMIN_USERNAME", "admin");
        String password = System.getenv("SNOWLIT_ADMIN_PASSWORD");
        if (!StringUtils.hasText(password))
        {
            return;
        }
        String salt = passwordService.generateSalt();
        AdminUser user = new AdminUser();
        user.setUsername(username);
        user.setPasswordSalt(salt);
        user.setPasswordHash(passwordService.hash(username, password, salt));
        user.setDisplayName("Snowlit 管理员");
        user.setEnabled(true);
        adminUserMapper.insertAdminUser(user);
    }
}
