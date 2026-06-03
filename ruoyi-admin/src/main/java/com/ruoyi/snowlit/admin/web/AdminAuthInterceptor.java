package com.ruoyi.snowlit.admin.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.ruoyi.snowlit.admin.constant.AdminSessionConstants;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor
{
    private final AdminCsrfTokenService csrfTokenService;

    public AdminAuthInterceptor(AdminCsrfTokenService csrfTokenService)
    {
        this.csrfTokenService = csrfTokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception
    {
        Object adminUserId = request.getSession().getAttribute(AdminSessionConstants.ADMIN_USER_ID);
        if (adminUserId != null)
        {
            csrfTokenService.ensureToken(request);
            return true;
        }
        if ("XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With")))
        {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":1,\"msg\":\"登录已过期，请重新登录\"}");
            return false;
        }
        response.sendRedirect(request.getContextPath() + "/admin/login");
        return false;
    }
}
