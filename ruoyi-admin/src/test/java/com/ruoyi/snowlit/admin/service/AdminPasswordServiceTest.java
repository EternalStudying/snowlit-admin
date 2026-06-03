package com.ruoyi.snowlit.admin.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AdminPasswordServiceTest
{
    @Test
    void hashesPasswordWithSalt()
    {
        AdminPasswordService service = new AdminPasswordService();
        String salt = service.generateSalt();
        String hash = service.hash("admin", "Secret123!", salt);

        assertTrue(service.matches("admin", "Secret123!", salt, hash));
        assertFalse(service.matches("admin", "wrong", salt, hash));
    }

    @Test
    void differentSaltsProduceDifferentHashes()
    {
        AdminPasswordService service = new AdminPasswordService();
        String first = service.hash("admin", "Secret123!", service.generateSalt());
        String second = service.hash("admin", "Secret123!", service.generateSalt());

        assertNotEquals(first, second);
    }
}
