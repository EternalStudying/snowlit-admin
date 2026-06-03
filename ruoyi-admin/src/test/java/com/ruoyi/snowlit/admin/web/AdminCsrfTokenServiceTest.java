package com.ruoyi.snowlit.admin.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import com.ruoyi.common.constant.ShiroConstants;

class AdminCsrfTokenServiceTest
{
    @Test
    void createsMissingTokenOnSession()
    {
        AdminCsrfTokenService service = new AdminCsrfTokenService();
        MockHttpServletRequest request = new MockHttpServletRequest();

        String token = service.ensureToken(request);

        assertFalse(token.isBlank());
        assertEquals(token, request.getSession().getAttribute(ShiroConstants.CSRF_TOKEN));
    }

    @Test
    void keepsExistingTokenOnSession()
    {
        AdminCsrfTokenService service = new AdminCsrfTokenService();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute(ShiroConstants.CSRF_TOKEN, "existing-token");

        String token = service.ensureToken(request);

        assertEquals("existing-token", token);
        assertEquals("existing-token", request.getSession().getAttribute(ShiroConstants.CSRF_TOKEN));
    }
}
