package com.ruoyi.snowlit.admin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.ruoyi.snowlit.admin.domain.AdminLoginUser;
import com.ruoyi.snowlit.admin.domain.AdminUser;
import com.ruoyi.snowlit.admin.mapper.AdminUserMapper;

class AdminAuthServiceTest
{
    @Test
    void rejectsLoginWhenAdminUserDoesNotExist()
    {
        FakeAdminUserMapper mapper = new FakeAdminUserMapper();
        AdminAuthService service = new AdminAuthService(mapper, new AdminPasswordService());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.login("normal-user", "password"));

        assertEquals("管理员账号不存在或已停用", ex.getMessage());
        assertEquals(0, mapper.lastLoginUpdates);
    }

    @Test
    void authenticatesOnlyStoredAdminUser()
    {
        AdminPasswordService passwordService = new AdminPasswordService();
        String salt = passwordService.generateSalt();
        AdminUser adminUser = new AdminUser();
        adminUser.setId(7L);
        adminUser.setUsername("admin");
        adminUser.setPasswordSalt(salt);
        adminUser.setPasswordHash(passwordService.hash("admin", "Secret123!", salt));
        adminUser.setDisplayName("Snowlit 管理员");
        adminUser.setEnabled(true);

        FakeAdminUserMapper mapper = new FakeAdminUserMapper();
        mapper.adminUser = adminUser;
        AdminAuthService service = new AdminAuthService(mapper, passwordService);

        AdminLoginUser loginUser = service.login("admin", "Secret123!");

        assertEquals(7L, loginUser.getId());
        assertEquals("admin", loginUser.getUsername());
        assertEquals(1, mapper.lastLoginUpdates);
    }

    private static class FakeAdminUserMapper implements AdminUserMapper
    {
        private AdminUser adminUser;
        private int lastLoginUpdates;

        @Override
        public AdminUser selectByUsername(String username)
        {
            if (adminUser == null || !adminUser.getUsername().equals(username))
            {
                return null;
            }
            return adminUser;
        }

        @Override
        public AdminUser selectById(Long id)
        {
            return adminUser;
        }

        @Override
        public int countAdmins()
        {
            return adminUser == null ? 0 : 1;
        }

        @Override
        public int insertAdminUser(AdminUser adminUser)
        {
            this.adminUser = adminUser;
            return 1;
        }

        @Override
        public int updateLastLoginAt(Long id)
        {
            lastLoginUpdates++;
            return 1;
        }
    }
}
