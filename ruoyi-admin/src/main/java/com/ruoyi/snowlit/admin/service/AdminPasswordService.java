package com.ruoyi.snowlit.admin.service;

import java.security.SecureRandom;

import org.apache.shiro.crypto.hash.SimpleHash;
import org.apache.shiro.lang.util.ByteSource;
import org.springframework.stereotype.Service;

@Service
public class AdminPasswordService
{
    private static final String ALGORITHM = "SHA-256";
    private static final int ITERATIONS = 1024;
    private static final SecureRandom RANDOM = new SecureRandom();

    public String generateSalt()
    {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte b : bytes)
        {
            builder.append(String.format("%02x", b));
        }
        return builder.toString();
    }

    public String hash(String username, String password, String salt)
    {
        String credentialsSalt = username + salt;
        return new SimpleHash(ALGORITHM, password, ByteSource.Util.bytes(credentialsSalt), ITERATIONS).toHex();
    }

    public boolean matches(String username, String rawPassword, String salt, String storedHash)
    {
        if (username == null || rawPassword == null || salt == null || storedHash == null)
        {
            return false;
        }
        return storedHash.equals(hash(username, rawPassword, salt));
    }
}
