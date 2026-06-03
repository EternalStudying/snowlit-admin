package com.ruoyi.web.controller.snowlit;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.snowlit.admin.constant.AdminSessionConstants;
import com.ruoyi.snowlit.admin.domain.AdminLoginUser;
import com.ruoyi.snowlit.admin.service.AdminAuthService;
import com.ruoyi.snowlit.admin.web.AdminCsrfTokenService;

@Controller
public class AdminLoginController extends BaseController
{
    private final AdminAuthService adminAuthService;
    private final AdminCsrfTokenService csrfTokenService;

    public AdminLoginController(AdminAuthService adminAuthService, AdminCsrfTokenService csrfTokenService)
    {
        this.adminAuthService = adminAuthService;
        this.csrfTokenService = csrfTokenService;
    }

    @GetMapping("/admin/login")
    public String login(HttpServletRequest request)
    {
        csrfTokenService.ensureToken(request);
        return "admin/login";
    }

    @PostMapping("/admin/login")
    @ResponseBody
    public AjaxResult doLogin(String username, String password, HttpServletRequest request)
    {
        try
        {
            AdminLoginUser loginUser = adminAuthService.login(username, password);
            request.getSession().setAttribute(AdminSessionConstants.ADMIN_USER_ID, loginUser.getId());
            request.getSession().setAttribute(AdminSessionConstants.ADMIN_USERNAME, loginUser.getUsername());
            request.getSession().setAttribute(AdminSessionConstants.ADMIN_DISPLAY_NAME, loginUser.getDisplayName());
            return success();
        }
        catch (IllegalArgumentException e)
        {
            return error(e.getMessage());
        }
    }

    @PostMapping("/admin/logout")
    @ResponseBody
    public AjaxResult logout(HttpServletRequest request)
    {
        request.getSession().removeAttribute(AdminSessionConstants.ADMIN_USER_ID);
        request.getSession().removeAttribute(AdminSessionConstants.ADMIN_USERNAME);
        request.getSession().removeAttribute(AdminSessionConstants.ADMIN_DISPLAY_NAME);
        return success();
    }
}
