package com.ruoyi.snowlit.admin.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import com.ruoyi.common.constant.ShiroConstants;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.utils.ServletUtils;

@Component
public class AdminCsrfTokenService
{
    public String ensureToken(HttpServletRequest request)
    {
        String token = Convert.toStr(request.getSession().getAttribute(ShiroConstants.CSRF_TOKEN), "");
        if (token.isEmpty())
        {
            token = ServletUtils.generateToken();
            request.getSession().setAttribute(ShiroConstants.CSRF_TOKEN, token);
        }
        return token;
    }
}
