package com.ruoyi.snowlit.admin.web;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.ruoyi.common.constant.ShiroConstants;
import com.ruoyi.snowlit.admin.constant.AdminSessionConstants;

class AdminAuthInterceptorTest
{
    @Test
    void authenticatedAdminRequestReceivesCsrfToken()
            throws Exception
    {
        AdminAuthInterceptor interceptor = new AdminAuthInterceptor(new AdminCsrfTokenService());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/dashboard");
        request.getSession().setAttribute(AdminSessionConstants.ADMIN_USER_ID, 1L);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertNotNull(request.getSession().getAttribute(ShiroConstants.CSRF_TOKEN));
    }
}
