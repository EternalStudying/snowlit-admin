package com.ruoyi.web.core.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ruoyi.snowlit.admin.web.AdminAuthInterceptor;

@Configuration
public class SnowlitAdminWebConfig implements WebMvcConfigurer
{
    private final AdminAuthInterceptor adminAuthInterceptor;

    public SnowlitAdminWebConfig(AdminAuthInterceptor adminAuthInterceptor)
    {
        this.adminAuthInterceptor = adminAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry)
    {
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login", "/admin/logout");
    }
}
