# Snowlit Admin Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在当前 RuoYi/Spring Boot/Thymeleaf 项目里实现一个最小 Snowlit 管理系统，支持独立管理员登录、数据概览、更新公告 CRUD、反馈处理、内容只读浏览。

**Architecture:** 保留现有 Spring Boot、Druid、MyBatis、Thymeleaf 和 RuoYi 静态资源，新增 Snowlit 专属 `/admin/**` 区域。`/admin/**` 在 Shiro 过滤链中匿名放行，再由 Snowlit 自己的 Session 拦截器校验 `admin_user` 登录态，避免引入 RuoYi 的 `sys_user/sys_role/sys_menu` 权限模型。

**Tech Stack:** Java 17, Spring Boot 3.5.11, Thymeleaf, MyBatis XML, MySQL 8, PageHelper, Bootstrap Table, jQuery, RuoYi `AjaxResult`/`TableDataInfo`/前端工具函数。

**执行约束:** 用户明确要求不 stage、不 commit；本计划所有步骤都不包含 `git add` 或 `git commit`。

---

## 0. 文件结构总览

新增文件：

- `sql/snowlit_admin_20260519.sql`：数据库迁移脚本，新增 `admin_user`，补充反馈和公告软删除/处理字段。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/constant/AdminSessionConstants.java`：管理端 Session key 常量。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/AdminUser.java`：管理员账号实体。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/AdminLoginUser.java`：Session 中保存的轻量管理员信息。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/AdminDashboardSummary.java`：首页统计 DTO。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/AdminRecentFeedback.java`：首页最近反馈 DTO。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/UpdateNotice.java`：更新公告实体。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/UserFeedback.java`：用户反馈实体。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/ContentRow.java`：内容浏览列表行。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/ContentDetail.java`：内容详情 DTO。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/FeedbackStatusRequest.java`：反馈处理表单。
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminUserMapper.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminDashboardMapper.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminUpdateNoticeMapper.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminFeedbackMapper.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminContentMapper.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminPasswordService.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminAuthService.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminDashboardService.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminUpdateNoticeService.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminFeedbackService.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminContentService.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/bootstrap/AdminUserSeedRunner.java`
- `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/web/AdminAuthInterceptor.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/core/config/SnowlitAdminWebConfig.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminLoginController.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminHomeController.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminDashboardController.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminUpdateNoticeController.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminFeedbackController.java`
- `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminContentController.java`
- `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminUserMapper.xml`
- `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminDashboardMapper.xml`
- `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminUpdateNoticeMapper.xml`
- `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminFeedbackMapper.xml`
- `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminContentMapper.xml`
- `ruoyi-admin/src/main/resources/templates/admin/fragments.html`
- `ruoyi-admin/src/main/resources/templates/admin/login.html`
- `ruoyi-admin/src/main/resources/templates/admin/dashboard.html`
- `ruoyi-admin/src/main/resources/templates/admin/update-notice/list.html`
- `ruoyi-admin/src/main/resources/templates/admin/update-notice/add.html`
- `ruoyi-admin/src/main/resources/templates/admin/update-notice/edit.html`
- `ruoyi-admin/src/main/resources/templates/admin/update-notice/view.html`
- `ruoyi-admin/src/main/resources/templates/admin/feedback/list.html`
- `ruoyi-admin/src/main/resources/templates/admin/feedback/view.html`
- `ruoyi-admin/src/main/resources/templates/admin/feedback/process.html`
- `ruoyi-admin/src/main/resources/templates/admin/content/list.html`
- `ruoyi-admin/src/main/resources/templates/admin/content/view.html`
- `ruoyi-admin/src/main/resources/static/snowlit/admin.css`
- `ruoyi-admin/src/test/java/com/ruoyi/snowlit/admin/service/AdminPasswordServiceTest.java`
- `ruoyi-admin/src/test/java/com/ruoyi/snowlit/admin/service/AdminContentServiceTest.java`

修改文件：

- `pom.xml`：移除 `ruoyi-quartz`、`ruoyi-generator` 模块和依赖声明。
- `ruoyi-admin/pom.xml`：移除 `ruoyi-quartz`、`ruoyi-generator` 依赖，新增测试依赖。
- `ruoyi-admin/src/main/resources/application.yml`：应用名称改为 Snowlit，首页指向 `/admin`，XSS 覆盖 `/admin/*`。
- `ruoyi-admin/src/main/resources/application-druid.yml`：主库连接改成环境变量驱动的 `snowlit` 数据库。
- `ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java`：在 Shiro 过滤链中放行 `/admin/**`，由 Snowlit 自有拦截器接管管理端登录。

---

## 1. 数据库迁移与运行配置

**Files:**

- Create: `sql/snowlit_admin_20260519.sql`
- Modify: `pom.xml`
- Modify: `ruoyi-admin/pom.xml`
- Modify: `ruoyi-admin/src/main/resources/application.yml`
- Modify: `ruoyi-admin/src/main/resources/application-druid.yml`
- Modify: `ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java`

- [ ] **Step 1: 创建数据库迁移脚本**

在 `sql/snowlit_admin_20260519.sql` 写入：

```sql
CREATE TABLE IF NOT EXISTS admin_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(60) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  password_salt VARCHAR(64) NOT NULL,
  display_name VARCHAR(80) NOT NULL,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  last_login_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_admin_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE user_feedback
  ADD COLUMN process_remark VARCHAR(1000) NULL AFTER status,
  ADD COLUMN processed_by BIGINT NULL AFTER process_remark,
  ADD COLUMN processed_at DATETIME NULL AFTER processed_by,
  ADD COLUMN deleted TINYINT(1) NOT NULL DEFAULT 0 AFTER processed_at,
  ADD COLUMN deleted_at DATETIME NULL AFTER deleted;

ALTER TABLE update_notices
  ADD COLUMN deleted TINYINT(1) NOT NULL DEFAULT 0 AFTER updated_at,
  ADD COLUMN deleted_at DATETIME NULL AFTER deleted;
```

如果远程库已经部分执行过脚本，实施者用 `SHOW COLUMNS FROM user_feedback;` 和 `SHOW COLUMNS FROM update_notices;` 判断缺少哪些列后手动拆分执行，避免重复 `ADD COLUMN` 报错。

- [ ] **Step 2: 精简 Maven 模块**

在根 `pom.xml` 中删除模块：

```xml
<module>ruoyi-quartz</module>
<module>ruoyi-generator</module>
```

在根 `pom.xml` 的 `dependencyManagement` 中删除这两个依赖声明：

```xml
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-quartz</artifactId>
    <version>${ruoyi.version}</version>
</dependency>
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-generator</artifactId>
    <version>${ruoyi.version}</version>
</dependency>
```

在 `ruoyi-admin/pom.xml` 中删除：

```xml
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-quartz</artifactId>
</dependency>
<dependency>
    <groupId>com.ruoyi</groupId>
    <artifactId>ruoyi-generator</artifactId>
</dependency>
```

在 `ruoyi-admin/pom.xml` 的 `<dependencies>` 中新增测试依赖：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

- [ ] **Step 3: 调整应用配置**

在 `ruoyi-admin/src/main/resources/application.yml` 中做这些精确修改：

```yaml
ruoyi:
  name: Snowlit
```

```yaml
shiro:
  user:
    loginUrl: /login
    unauthorizedUrl: /unauth
    indexUrl: /admin
```

```yaml
xss:
  enabled: true
  excludes: /system/notice/*
  urlPatterns: /system/*,/monitor/*,/tool/*,/admin/*
```

保留 `/login` 的 RuoYi 配置不作为管理端入口使用；管理端入口是 `/admin/login`。

- [ ] **Step 4: 调整数据库连接配置**

把 `ruoyi-admin/src/main/resources/application-druid.yml` 主库配置改成环境变量驱动：

```yaml
spring:
    datasource:
        druid:
            master:
                url: jdbc:mysql://${SERVER_PUBLIC_IP}:${DB_PORT:13306}/${DB_NAME:snowlit}?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true
                username: ${DB_USERNAME:root}
                password: ${DB_PASSWORD}
```

不要把真实公网 IP 或数据库密码写入文件。

- [ ] **Step 5: 放行 `/admin/**` 的 Shiro 过滤链**

在 `ruoyi-framework/src/main/java/com/ruoyi/framework/config/ShiroConfig.java` 中，找到：

```java
filterChainDefinitionMap.put("/register", "anon,captchaValidate");
```

在它后面插入：

```java
// Snowlit 管理端使用独立 Session 拦截器，不接入 RuoYi Shiro 用户体系
filterChainDefinitionMap.put("/admin/**", "anon");
```

V1 只放行 `/admin/**`，避免扩大匿名访问面。

- [ ] **Step 6: 验证配置变更可编译**

运行：

```powershell
& 'D:\PowerShell-7.6.1\pwsh.exe' -NoLogo -NoProfile -Command '$OutputEncoding=[Console]::OutputEncoding=[System.Text.UTF8Encoding]::new(); mvn -pl ruoyi-admin -am -DskipTests compile'
```

预期：编译通过。如果因测试依赖下载慢失败，先重试一次；如果因删除模块导致引用缺失，搜索 `com.ruoyi.quartz` 和 `com.ruoyi.generator` 并移除对应控制器导入或包扫描入口。

---

## 2. 管理员账号、密码与登录态

**Files:**

- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/constant/AdminSessionConstants.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/AdminUser.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/AdminLoginUser.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminUserMapper.java`
- Create: `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminUserMapper.xml`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminPasswordService.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminAuthService.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/bootstrap/AdminUserSeedRunner.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/web/AdminAuthInterceptor.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/core/config/SnowlitAdminWebConfig.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminLoginController.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminHomeController.java`
- Test: `ruoyi-admin/src/test/java/com/ruoyi/snowlit/admin/service/AdminPasswordServiceTest.java`

- [ ] **Step 1: 添加 Session 常量**

`AdminSessionConstants.java`：

```java
package com.ruoyi.snowlit.admin.constant;

public final class AdminSessionConstants
{
    public static final String ADMIN_USER_ID = "SNOWLIT_ADMIN_USER_ID";
    public static final String ADMIN_USERNAME = "SNOWLIT_ADMIN_USERNAME";
    public static final String ADMIN_DISPLAY_NAME = "SNOWLIT_ADMIN_DISPLAY_NAME";

    private AdminSessionConstants()
    {
    }
}
```

- [ ] **Step 2: 添加管理员实体**

`AdminUser.java`：

```java
package com.ruoyi.snowlit.admin.domain;

import java.util.Date;

public class AdminUser
{
    private Long id;
    private String username;
    private String passwordHash;
    private String passwordSalt;
    private String displayName;
    private Boolean enabled;
    private Date lastLoginAt;
    private Date createdAt;
    private Date updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPasswordSalt() { return passwordSalt; }
    public void setPasswordSalt(String passwordSalt) { this.passwordSalt = passwordSalt; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public Date getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Date lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
```

`AdminLoginUser.java`：

```java
package com.ruoyi.snowlit.admin.domain;

public class AdminLoginUser
{
    private Long id;
    private String username;
    private String displayName;

    public AdminLoginUser(Long id, String username, String displayName)
    {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
}
```

- [ ] **Step 3: 添加管理员 Mapper**

`AdminUserMapper.java`：

```java
package com.ruoyi.snowlit.admin.mapper;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.snowlit.admin.domain.AdminUser;

public interface AdminUserMapper
{
    AdminUser selectByUsername(@Param("username") String username);

    AdminUser selectById(@Param("id") Long id);

    int countAdmins();

    int insertAdminUser(AdminUser adminUser);

    int updateLastLoginAt(@Param("id") Long id);
}
```

`AdminUserMapper.xml`：

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.ruoyi.snowlit.admin.mapper.AdminUserMapper">
    <resultMap id="AdminUserResult" type="AdminUser">
        <id property="id" column="id"/>
        <result property="username" column="username"/>
        <result property="passwordHash" column="password_hash"/>
        <result property="passwordSalt" column="password_salt"/>
        <result property="displayName" column="display_name"/>
        <result property="enabled" column="enabled"/>
        <result property="lastLoginAt" column="last_login_at"/>
        <result property="createdAt" column="created_at"/>
        <result property="updatedAt" column="updated_at"/>
    </resultMap>

    <select id="selectByUsername" resultMap="AdminUserResult">
        select id, username, password_hash, password_salt, display_name, enabled, last_login_at, created_at, updated_at
        from admin_user
        where username = #{username}
        limit 1
    </select>

    <select id="selectById" resultMap="AdminUserResult">
        select id, username, password_hash, password_salt, display_name, enabled, last_login_at, created_at, updated_at
        from admin_user
        where id = #{id}
        limit 1
    </select>

    <select id="countAdmins" resultType="int">
        select count(*) from admin_user
    </select>

    <insert id="insertAdminUser" parameterType="AdminUser" useGeneratedKeys="true" keyProperty="id">
        insert into admin_user(username, password_hash, password_salt, display_name, enabled, created_at, updated_at)
        values(#{username}, #{passwordHash}, #{passwordSalt}, #{displayName}, #{enabled}, sysdate(), sysdate())
    </insert>

    <update id="updateLastLoginAt">
        update admin_user set last_login_at = sysdate(), updated_at = sysdate() where id = #{id}
    </update>
</mapper>
```

- [ ] **Step 4: 添加密码服务**

`AdminPasswordService.java`：

```java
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
```

- [ ] **Step 5: 添加登录服务**

`AdminAuthService.java`：

```java
package com.ruoyi.snowlit.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.ruoyi.snowlit.admin.domain.AdminLoginUser;
import com.ruoyi.snowlit.admin.domain.AdminUser;
import com.ruoyi.snowlit.admin.mapper.AdminUserMapper;

@Service
public class AdminAuthService
{
    private final AdminUserMapper adminUserMapper;
    private final AdminPasswordService passwordService;

    public AdminAuthService(AdminUserMapper adminUserMapper, AdminPasswordService passwordService)
    {
        this.adminUserMapper = adminUserMapper;
        this.passwordService = passwordService;
    }

    public AdminLoginUser login(String username, String password)
    {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password))
        {
            throw new IllegalArgumentException("请输入用户名和密码");
        }
        AdminUser user = adminUserMapper.selectByUsername(username.trim());
        if (user == null || !Boolean.TRUE.equals(user.getEnabled()))
        {
            throw new IllegalArgumentException("管理员账号不存在或已停用");
        }
        if (!passwordService.matches(user.getUsername(), password, user.getPasswordSalt(), user.getPasswordHash()))
        {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        adminUserMapper.updateLastLoginAt(user.getId());
        return new AdminLoginUser(user.getId(), user.getUsername(), user.getDisplayName());
    }
}
```

- [ ] **Step 6: 添加初始管理员创建器**

`AdminUserSeedRunner.java`：

```java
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
```

启动时只有在 `admin_user` 为空且设置了 `SNOWLIT_ADMIN_PASSWORD` 时创建初始管理员，避免仓库内硬编码默认密码。

- [ ] **Step 7: 添加管理端拦截器**

`AdminAuthInterceptor.java`：

```java
package com.ruoyi.snowlit.admin.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import com.ruoyi.snowlit.admin.constant.AdminSessionConstants;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor
{
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception
    {
        Object adminUserId = request.getSession().getAttribute(AdminSessionConstants.ADMIN_USER_ID);
        if (adminUserId != null)
        {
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
```

`SnowlitAdminWebConfig.java`：

```java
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
```

- [ ] **Step 8: 添加登录控制器**

`AdminLoginController.java`：

```java
package com.ruoyi.web.controller.snowlit;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.snowlit.admin.constant.AdminSessionConstants;
import com.ruoyi.snowlit.admin.domain.AdminLoginUser;
import com.ruoyi.snowlit.admin.service.AdminAuthService;

@Controller
public class AdminLoginController extends BaseController
{
    private final AdminAuthService adminAuthService;

    public AdminLoginController(AdminAuthService adminAuthService)
    {
        this.adminAuthService = adminAuthService;
    }

    @GetMapping("/admin/login")
    public String login()
    {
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
```

`AdminHomeController.java`：

```java
package com.ruoyi.web.controller.snowlit;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminHomeController
{
    @GetMapping("/admin")
    public String index()
    {
        return "redirect:/admin/dashboard";
    }
}
```

- [ ] **Step 9: 添加密码服务测试**

`AdminPasswordServiceTest.java`：

```java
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
```

- [ ] **Step 10: 验证登录基础层**

运行：

```powershell
& 'D:\PowerShell-7.6.1\pwsh.exe' -NoLogo -NoProfile -Command '$OutputEncoding=[Console]::OutputEncoding=[System.Text.UTF8Encoding]::new(); mvn -pl ruoyi-admin -am -Dtest=AdminPasswordServiceTest test'
```

预期：2 个测试通过。

---

## 3. 管理端布局与登录页

**Files:**

- Create: `ruoyi-admin/src/main/resources/templates/admin/fragments.html`
- Create: `ruoyi-admin/src/main/resources/templates/admin/login.html`
- Create: `ruoyi-admin/src/main/resources/static/snowlit/admin.css`

- [ ] **Step 1: 添加公共模板片段**

`fragments.html` 提供头部、侧边栏、脚本片段。左侧菜单固定为：

```html
<a th:href="@{/admin/dashboard}">数据概览</a>
<a th:href="@{/admin/update-notices}">更新公告</a>
<a th:href="@{/admin/feedback}">用户反馈</a>
<a th:href="@{/admin/content}">内容浏览</a>
```

顶部账号区显示：

```html
<span th:text="${session.SNOWLIT_ADMIN_DISPLAY_NAME ?: '管理员'}">管理员</span>
<button type="button" id="adminLogout">退出</button>
```

退出脚本：

```javascript
$("#adminLogout").on("click", function () {
    $.post(ctx + "admin/logout", function (result) {
        if (result.code === 0) {
            window.location.href = ctx + "admin/login";
        } else {
            $.modal.alertError(result.msg || "退出失败");
        }
    });
});
```

- [ ] **Step 2: 添加管理登录页**

`login.html` 使用现有 Bootstrap、layer、jquery validate 和 `ry-ui.js`。页面文案：

- 标题：`Snowlit 管理端`
- 副标题：`私密纪念空间的数据管理`
- 输入框：用户名、密码
- 按钮：登录

登录脚本：

```javascript
$("#loginForm").validate({
    rules: {
        username: { required: true },
        password: { required: true }
    },
    submitHandler: function () {
        $.modal.loading("正在登录，请稍候...");
        $.post(ctx + "admin/login", $("#loginForm").serialize(), function (result) {
            $.modal.closeLoading();
            if (result.code === 0) {
                window.location.href = ctx + "admin";
            } else {
                $.modal.alertError(result.msg || "登录失败");
            }
        });
    }
});
```

- [ ] **Step 3: 添加 Snowlit 管理端 CSS**

`admin.css` 定义：

```css
body.snowlit-admin {
    background: #f7f1e8;
    color: #2f2a25;
}
.snowlit-shell {
    min-height: 100vh;
    display: flex;
}
.snowlit-sidebar {
    width: 220px;
    background: #3b332c;
    color: #fff8ef;
    padding: 18px 14px;
}
.snowlit-sidebar a {
    display: block;
    color: #fff8ef;
    padding: 10px 12px;
    border-radius: 6px;
    margin-bottom: 6px;
}
.snowlit-sidebar a:hover,
.snowlit-sidebar a.active {
    background: #7d5f45;
    text-decoration: none;
}
.snowlit-main {
    flex: 1;
    min-width: 0;
}
.snowlit-topbar {
    height: 56px;
    background: #fffaf3;
    border-bottom: 1px solid #e6dacb;
    padding: 0 20px;
    display: flex;
    align-items: center;
    justify-content: space-between;
}
.snowlit-content {
    padding: 18px 20px;
}
.snowlit-card {
    background: #fffaf3;
    border: 1px solid #e6dacb;
    border-radius: 6px;
    padding: 16px;
}
.snowlit-muted {
    color: #887969;
}
```

- [ ] **Step 4: 手动验证登录页渲染**

启动应用后访问：

```text
http://localhost/admin/login
```

预期：

- 页面标题显示 `Snowlit 管理端`
- 没有若依营销文案
- 没有验证码
- 用户名/密码为空时前端提示必填

---

## 4. 数据概览

**Files:**

- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/AdminDashboardSummary.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/AdminRecentFeedback.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminDashboardMapper.java`
- Create: `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminDashboardMapper.xml`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminDashboardService.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminDashboardController.java`
- Create: `ruoyi-admin/src/main/resources/templates/admin/dashboard.html`

- [ ] **Step 1: 添加 Dashboard DTO**

`AdminDashboardSummary.java` 字段：

```java
private Long userCount;
private Long albumCount;
private Long photoCount;
private Long wishCount;
private Long diaryCount;
private Long messageCount;
private Long pendingFeedbackCount;
private String activeNoticeTitle;
```

`AdminRecentFeedback.java` 字段：

```java
private Long id;
private String type;
private String status;
private String title;
private String submitUser;
private Date createdAt;
```

为每个字段生成普通 getter/setter。

- [ ] **Step 2: 添加 Dashboard Mapper**

`AdminDashboardMapper.java`：

```java
package com.ruoyi.snowlit.admin.mapper;

import java.util.List;
import com.ruoyi.snowlit.admin.domain.AdminDashboardSummary;
import com.ruoyi.snowlit.admin.domain.AdminRecentFeedback;

public interface AdminDashboardMapper
{
    AdminDashboardSummary selectSummary();

    List<AdminRecentFeedback> selectRecentFeedback();
}
```

`AdminDashboardMapper.xml` 的 `selectSummary`：

```xml
<select id="selectSummary" resultType="AdminDashboardSummary">
    select
      (select count(*) from auth_user) as userCount,
      (select count(*) from albums) as albumCount,
      (select count(*) from album_photos) as photoCount,
      (select count(*) from wishes) as wishCount,
      (select count(*) from diary_entries where deleted = 0) as diaryCount,
      (select count(*) from messages) as messageCount,
      (select count(*) from user_feedback where status = 'pending' and deleted = 0) as pendingFeedbackCount,
      (
        select title from update_notices
        where enabled = 1 and deleted = 0
        order by published_at desc, id desc
        limit 1
      ) as activeNoticeTitle
</select>
```

`selectRecentFeedback`：

```xml
<select id="selectRecentFeedback" resultType="AdminRecentFeedback">
    select f.id,
           f.type,
           f.status,
           f.title,
           u.display_name as submitUser,
           f.created_at as createdAt
    from user_feedback f
    left join auth_user u on u.id = f.user_id
    where f.deleted = 0
    order by f.created_at desc
    limit 5
</select>
```

- [ ] **Step 3: 添加 service 和 controller**

`AdminDashboardService` 只包装 Mapper：

```java
public AdminDashboardSummary getSummary()
{
    AdminDashboardSummary summary = dashboardMapper.selectSummary();
    if (summary.getActiveNoticeTitle() == null)
    {
        summary.setActiveNoticeTitle("-");
    }
    return summary;
}

public List<AdminRecentFeedback> getRecentFeedback()
{
    return dashboardMapper.selectRecentFeedback();
}
```

`AdminDashboardController`：

```java
@GetMapping("/admin/dashboard")
public String dashboard(ModelMap mmap)
{
    mmap.put("summary", dashboardService.getSummary());
    mmap.put("recentFeedback", dashboardService.getRecentFeedback());
    return "admin/dashboard";
}

@PostMapping("/admin/dashboard/summary")
@ResponseBody
public AjaxResult summary()
{
    AjaxResult result = AjaxResult.success();
    result.put("summary", dashboardService.getSummary());
    result.put("recentFeedback", dashboardService.getRecentFeedback());
    return result;
}
```

- [ ] **Step 4: 添加 dashboard.html**

页面使用 `fragments.html`，统计卡片固定显示 8 项。对可能为空的公告标题使用：

```html
<span th:text="${summary.activeNoticeTitle ?: '-'}">-</span>
```

最近反馈为空时显示：

```html
<tr th:if="${#lists.isEmpty(recentFeedback)}">
    <td colspan="5" class="text-center snowlit-muted">暂无反馈</td>
</tr>
```

- [ ] **Step 5: 验证**

登录后访问：

```text
http://localhost/admin/dashboard
```

预期：

- 显示真实统计数。
- 当前数据库应能看到用户 2、相册 3、照片 6、清单 34、日记 19、留言 8、待处理反馈 6、当前启用公告标题。
- 页面不出现 `null`、`undefined`、`NaN`。

---

## 5. 更新公告 CRUD

**Files:**

- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/UpdateNotice.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminUpdateNoticeMapper.java`
- Create: `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminUpdateNoticeMapper.xml`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminUpdateNoticeService.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminUpdateNoticeController.java`
- Create: `ruoyi-admin/src/main/resources/templates/admin/update-notice/list.html`
- Create: `ruoyi-admin/src/main/resources/templates/admin/update-notice/add.html`
- Create: `ruoyi-admin/src/main/resources/templates/admin/update-notice/edit.html`
- Create: `ruoyi-admin/src/main/resources/templates/admin/update-notice/view.html`

- [ ] **Step 1: 添加实体和 Mapper 方法**

`UpdateNotice` 字段对应 `update_notices`：

```java
private Long id;
private String title;
private String version;
private String itemsJson;
private Boolean enabled;
private Date publishedAt;
private Date createdAt;
private Date updatedAt;
private Boolean deleted;
private Date deletedAt;
```

`AdminUpdateNoticeMapper.java`：

```java
List<UpdateNotice> selectList(@Param("enabled") Boolean enabled, @Param("keyword") String keyword);
UpdateNotice selectById(@Param("id") Long id);
int insert(UpdateNotice notice);
int update(UpdateNotice notice);
int disableAll();
int enableById(@Param("id") Long id);
int disableById(@Param("id") Long id);
int softDeleteById(@Param("id") Long id);
```

- [ ] **Step 2: 添加 XML SQL**

列表查询必须过滤软删除：

```xml
where deleted = 0
<if test="enabled != null">
    and enabled = #{enabled}
</if>
<if test="keyword != null and keyword != ''">
    and (title like concat('%', #{keyword}, '%') or items_json like concat('%', #{keyword}, '%'))
</if>
order by published_at desc, id desc
```

新增时写入：

```xml
insert into update_notices(title, version, items_json, enabled, published_at, created_at, updated_at, deleted)
values(#{title}, #{version}, #{itemsJson}, #{enabled}, #{publishedAt}, sysdate(), sysdate(), 0)
```

启用时使用两条 SQL：

```xml
<update id="disableAll">
    update update_notices set enabled = 0, updated_at = sysdate() where deleted = 0
</update>

<update id="enableById">
    update update_notices set enabled = 1, updated_at = sysdate() where id = #{id} and deleted = 0
</update>
```

- [ ] **Step 3: 添加 service**

`enable(Long id)` 方法加 `@Transactional`：

```java
@Transactional
public int enable(Long id)
{
    updateNoticeMapper.disableAll();
    return updateNoticeMapper.enableById(id);
}
```

保存前校验：

```java
if (!StringUtils.hasText(notice.getTitle())) throw new IllegalArgumentException("请输入公告标题");
if (!StringUtils.hasText(notice.getVersion())) throw new IllegalArgumentException("请输入版本号");
if (!StringUtils.hasText(notice.getItemsJson())) throw new IllegalArgumentException("请输入公告内容");
if (notice.getPublishedAt() == null) notice.setPublishedAt(new Date());
if (notice.getEnabled() == null) notice.setEnabled(false);
```

- [ ] **Step 4: 添加 controller**

控制器继承 `BaseController`，列表接口：

```java
@PostMapping("/admin/update-notices/list")
@ResponseBody
public TableDataInfo list(Boolean enabled, String keyword)
{
    startPage();
    return getDataTable(updateNoticeService.selectList(enabled, keyword));
}
```

新增/编辑/启用/停用/删除接口统一捕获 `IllegalArgumentException` 返回 `error(e.getMessage())`。

- [ ] **Step 5: 添加页面**

`list.html` 使用 Bootstrap Table，列：

- 选择框
- ID
- 标题
- 版本号
- 启用状态
- 发布时间
- 更新时间
- 操作

状态 formatter：

```javascript
formatter: function(value) {
    return value ? '<span class="label label-success">启用</span>' : '<span class="label label-default">停用</span>';
}
```

操作按钮：

```javascript
actions.push('<a class="btn btn-info btn-xs" onclick="$.operate.view(\\'' + row.id + '\\')">查看</a> ');
actions.push('<a class="btn btn-success btn-xs" onclick="$.operate.edit(\\'' + row.id + '\\')">编辑</a> ');
actions.push('<a class="btn btn-primary btn-xs" onclick="enableNotice(\\'' + row.id + '\\')">启用</a> ');
actions.push('<a class="btn btn-warning btn-xs" onclick="disableNotice(\\'' + row.id + '\\')">停用</a> ');
actions.push('<a class="btn btn-danger btn-xs" onclick="$.operate.remove(\\'' + row.id + '\\')">删除</a>');
```

`add.html`、`edit.html` 表单字段：

- 标题 input
- 版本号 input
- 内容 textarea，提交字段名 `itemsJson`
- 发布时间 datetime input
- 是否启用 checkbox

`view.html` 使用 `<pre th:text="${notice.itemsJson ?: '-'}"></pre>` 展示内容。

- [ ] **Step 6: 验证公告**

手动验证：

1. 新增公告。
2. 编辑标题。
3. 启用公告。
4. 再新增第二条并启用，确认第一条自动停用。
5. 停用公告。
6. 删除公告，确认列表不再显示但数据库记录 `deleted = 1`。

SQL 检查：

```sql
select id, title, enabled, deleted from update_notices order by id desc;
```

---

## 6. 用户反馈管理

**Files:**

- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/UserFeedback.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/FeedbackStatusRequest.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminFeedbackMapper.java`
- Create: `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminFeedbackMapper.xml`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminFeedbackService.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminFeedbackController.java`
- Create: `ruoyi-admin/src/main/resources/templates/admin/feedback/list.html`
- Create: `ruoyi-admin/src/main/resources/templates/admin/feedback/view.html`
- Create: `ruoyi-admin/src/main/resources/templates/admin/feedback/process.html`

- [ ] **Step 1: 添加实体**

`UserFeedback` 字段：

```java
private Long id;
private Long userId;
private String type;
private String status;
private String title;
private String content;
private String contact;
private String submitUser;
private String screenshotUrlsJson;
private String pageUrl;
private String userAgent;
private Date createdAt;
private Date updatedAt;
private String processRemark;
private Long processedBy;
private String processedByName;
private Date processedAt;
private Boolean deleted;
private Date deletedAt;
```

`FeedbackStatusRequest` 字段：

```java
private Long id;
private String status;
private String processRemark;
```

- [ ] **Step 2: 添加 Mapper**

`AdminFeedbackMapper.java`：

```java
List<UserFeedback> selectList(@Param("type") String type, @Param("status") String status, @Param("keyword") String keyword, @Param("beginTime") String beginTime, @Param("endTime") String endTime);
UserFeedback selectById(@Param("id") Long id);
int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("processRemark") String processRemark, @Param("processedBy") Long processedBy);
int softDeleteById(@Param("id") Long id);
```

列表查询：

```xml
from user_feedback f
left join auth_user u on u.id = f.user_id
left join admin_user a on a.id = f.processed_by
where f.deleted = 0
```

关键词条件：

```xml
and (f.title like concat('%', #{keyword}, '%')
     or f.content like concat('%', #{keyword}, '%')
     or f.contact like concat('%', #{keyword}, '%'))
```

状态更新：

```xml
update user_feedback
set status = #{status},
    process_remark = #{processRemark},
    processed_by = #{processedBy},
    processed_at = sysdate(),
    updated_at = sysdate()
where id = #{id} and deleted = 0
```

- [ ] **Step 3: 添加 service**

允许状态集合固定为：

```java
private static final Set<String> ALLOWED_STATUS = Set.of("pending", "processing", "resolved", "rejected");
```

`updateStatus` 校验：

```java
if (request.getId() == null) throw new IllegalArgumentException("缺少反馈 ID");
if (!ALLOWED_STATUS.contains(request.getStatus())) throw new IllegalArgumentException("反馈状态无效");
String remark = request.getProcessRemark();
if (remark != null && remark.length() > 1000) throw new IllegalArgumentException("处理备注不能超过 1000 字");
```

截图解析方法：

```java
public List<String> parseScreenshotUrls(String screenshotUrlsJson)
{
    if (!StringUtils.hasText(screenshotUrlsJson))
    {
        return Collections.emptyList();
    }
    try
    {
        return JSON.parseArray(screenshotUrlsJson, String.class);
    }
    catch (Exception e)
    {
        return Collections.emptyList();
    }
}
```

- [ ] **Step 4: 添加 controller**

`AdminFeedbackController`：

```java
@GetMapping("/admin/feedback")
public String feedback()
{
    return "admin/feedback/list";
}

@PostMapping("/admin/feedback/list")
@ResponseBody
public TableDataInfo list(String type, String status, String keyword, String beginTime, String endTime)
{
    startPage();
    return getDataTable(feedbackService.selectList(type, status, keyword, beginTime, endTime));
}

@GetMapping("/admin/feedback/view/{id}")
public String view(@PathVariable Long id, ModelMap mmap)
{
    UserFeedback feedback = feedbackService.selectById(id);
    mmap.put("feedback", feedback);
    mmap.put("screenshots", feedbackService.parseScreenshotUrls(feedback.getScreenshotUrlsJson()));
    return "admin/feedback/view";
}

@GetMapping("/admin/feedback/process/{id}")
public String process(@PathVariable Long id, ModelMap mmap)
{
    mmap.put("feedback", feedbackService.selectById(id));
    return "admin/feedback/process";
}
```

处理接口从 Session 读取 `SNOWLIT_ADMIN_USER_ID`，传给 service。

- [ ] **Step 5: 添加页面**

`list.html` 筛选项：

- 类型 select：全部、bug、feature、experience、other
- 状态 select：全部、pending、processing、resolved、rejected
- 关键词 input
- 提交时间范围 input

操作按钮：

- 查看
- 处理
- 标记已处理：调用 `/admin/feedback/status`，status=`resolved`
- 标记驳回：调用 `/admin/feedback/status`，status=`rejected`
- 删除：调用 `/admin/feedback/remove`

`view.html` 截图展示：

```html
<div th:if="${#lists.isEmpty(screenshots)}" class="snowlit-muted">无截图</div>
<div th:each="url : ${screenshots}">
    <a th:href="${url}" th:text="${url}" target="_blank" rel="noopener"></a>
</div>
```

- [ ] **Step 6: 验证反馈**

手动验证：

1. 反馈列表能看到当前 6 条 `experience/pending`。
2. 按状态 `pending` 筛选仍显示 6 条。
3. 查看详情时内容、联系方式、页面 URL、User Agent 正常显示，空值显示 `-`。
4. 修改状态为 `processing`，备注写入 `正在确认`。
5. 标记已处理后状态为 `resolved`。
6. 删除后列表不显示，数据库 `deleted = 1`。

---

## 7. 内容数据只读浏览

**Files:**

- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/ContentRow.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/ContentDetail.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/AdminContentMapper.java`
- Create: `ruoyi-admin/src/main/resources/mapper/snowlit/admin/AdminContentMapper.xml`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/AdminContentService.java`
- Create: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/AdminContentController.java`
- Create: `ruoyi-admin/src/main/resources/templates/admin/content/list.html`
- Create: `ruoyi-admin/src/main/resources/templates/admin/content/view.html`
- Test: `ruoyi-admin/src/test/java/com/ruoyi/snowlit/admin/service/AdminContentServiceTest.java`

- [ ] **Step 1: 添加内容 DTO**

`ContentRow`：

```java
private String module;
private Long id;
private String title;
private String summary;
private String creator;
private Date createdAt;
private Date updatedAt;
private String status;
```

`ContentDetail`：

```java
private String module;
private Long id;
private String title;
private Map<String, Object> fields;
```

- [ ] **Step 2: 添加 Mapper**

`AdminContentMapper.java` 定义 10 个方法：

```java
List<ContentRow> selectAlbums(String keyword, String beginTime, String endTime);
List<ContentRow> selectPhotos(String keyword, String beginTime, String endTime);
List<ContentRow> selectWishes(String keyword, String beginTime, String endTime);
List<ContentRow> selectDiaries(String keyword, String beginTime, String endTime);
List<ContentRow> selectMessages(String keyword, String beginTime, String endTime);
Map<String, Object> selectAlbumDetail(Long id);
Map<String, Object> selectPhotoDetail(Long id);
Map<String, Object> selectWishDetail(Long id);
Map<String, Object> selectDiaryDetail(Long id);
Map<String, Object> selectMessageDetail(Long id);
```

禁止使用 `${module}` 动态拼接表名。

- [ ] **Step 3: 添加 Service 的模块白名单**

`AdminContentService`：

```java
private static final Set<String> MODULES = Set.of("albums", "photos", "wishes", "diaries", "messages");

public List<ContentRow> selectList(String module, String keyword, String beginTime, String endTime)
{
    if (!StringUtils.hasText(module))
    {
        List<ContentRow> rows = new ArrayList<>();
        rows.addAll(contentMapper.selectAlbums(keyword, beginTime, endTime));
        rows.addAll(contentMapper.selectPhotos(keyword, beginTime, endTime));
        rows.addAll(contentMapper.selectWishes(keyword, beginTime, endTime));
        rows.addAll(contentMapper.selectDiaries(keyword, beginTime, endTime));
        rows.addAll(contentMapper.selectMessages(keyword, beginTime, endTime));
        rows.sort(Comparator.comparing(ContentRow::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return rows;
    }
    switch (module)
    {
        case "albums": return contentMapper.selectAlbums(keyword, beginTime, endTime);
        case "photos": return contentMapper.selectPhotos(keyword, beginTime, endTime);
        case "wishes": return contentMapper.selectWishes(keyword, beginTime, endTime);
        case "diaries": return contentMapper.selectDiaries(keyword, beginTime, endTime);
        case "messages": return contentMapper.selectMessages(keyword, beginTime, endTime);
        default: throw new IllegalArgumentException("内容模块无效");
    }
}
```

- [ ] **Step 4: 添加 Controller**

`AdminContentController`：

```java
@GetMapping("/admin/content")
public String content()
{
    return "admin/content/list";
}

@PostMapping("/admin/content/list")
@ResponseBody
public TableDataInfo list(String module, String keyword, String beginTime, String endTime)
{
    startPage();
    return getDataTable(contentService.selectList(module, keyword, beginTime, endTime));
}

@GetMapping("/admin/content/view/{module}/{id}")
public String view(@PathVariable String module, @PathVariable Long id, ModelMap mmap)
{
    mmap.put("detail", contentService.selectDetail(module, id));
    return "admin/content/view";
}
```

- [ ] **Step 5: 添加页面**

`list.html` 列：

- 模块
- ID
- 标题/摘要
- 创建人
- 创建时间
- 更新时间
- 状态
- 操作：查看

模块 select：

```html
<option value="">全部</option>
<option value="albums">相册</option>
<option value="photos">照片</option>
<option value="wishes">清单</option>
<option value="diaries">日记</option>
<option value="messages">留言</option>
```

`view.html` 遍历 `detail.fields`，空值显示 `-`。

- [ ] **Step 6: 添加模块校验测试**

`AdminContentServiceTest.java` 使用 fake mapper 验证非法模块抛错：

```java
@Test
void rejectsUnknownModule()
{
    AdminContentService service = new AdminContentService(new EmptyAdminContentMapper());
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> service.selectList("bad", null, null, null));
    assertEquals("内容模块无效", ex.getMessage());
}
```

`EmptyAdminContentMapper` 在测试类内部实现 `AdminContentMapper`，所有查询方法返回空集合或空 map。

- [ ] **Step 7: 验证内容浏览**

手动验证：

1. 全部模块显示相册、照片、清单、日记、留言。
2. 单选 `wishes` 显示 34 条。
3. 单选 `diaries` 显示 19 条。
4. 点击查看详情只展示数据，不出现新增、编辑、删除按钮。

---

## 8. 端到端验证

**Files:** 不新增文件；运行命令和浏览器验证。

- [ ] **Step 1: 执行数据库迁移**

运行前确认连接目标为 `snowlit`，不输出密码：

```powershell
& 'D:\PowerShell-7.6.1\pwsh.exe' -NoLogo -NoProfile -Command '$OutputEncoding=[Console]::OutputEncoding=[System.Text.UTF8Encoding]::new(); $env:MYSQL_PWD=$env:DB_PASSWORD; mysql --protocol=TCP -h $env:SERVER_PUBLIC_IP -P 13306 -u root --default-character-set=utf8mb4 snowlit < sql\snowlit_admin_20260519.sql; Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue'
```

预期：无错误输出。

- [ ] **Step 2: 设置初始管理员密码并启动**

本地启动前设置：

```powershell
$env:SNOWLIT_ADMIN_USERNAME='admin'
$secure = Read-Host '请输入初始管理员密码' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try {
    $env:SNOWLIT_ADMIN_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
}
```

启动：

```powershell
mvn -pl ruoyi-admin -am spring-boot:run
```

预期：如果 `admin_user` 为空，会创建 `admin` 管理员；密码不会写入日志。

- [ ] **Step 3: 运行测试和构建**

运行：

```powershell
& 'D:\PowerShell-7.6.1\pwsh.exe' -NoLogo -NoProfile -Command '$OutputEncoding=[Console]::OutputEncoding=[System.Text.UTF8Encoding]::new(); mvn -pl ruoyi-admin -am test'
```

预期：`AdminPasswordServiceTest` 和 `AdminContentServiceTest` 通过。

运行：

```powershell
& 'D:\PowerShell-7.6.1\pwsh.exe' -NoLogo -NoProfile -Command '$OutputEncoding=[Console]::OutputEncoding=[System.Text.UTF8Encoding]::new(); mvn -pl ruoyi-admin -am -DskipTests package'
```

预期：生成 `ruoyi-admin/target/ruoyi-admin.jar`。

- [ ] **Step 4: 浏览器验收**

访问：

```text
http://localhost/admin/login
```

验收清单：

- 未登录访问 `/admin/dashboard` 跳转 `/admin/login`。
- 使用 `auth_user` 的普通用户账号不能登录后台。
- 使用 `admin_user` 管理员账号可以登录。
- 刷新 `/admin/dashboard` 登录态保持。
- 退出后再次访问 `/admin/dashboard` 会回到登录页。
- Dashboard 显示真实统计。
- 公告新增、编辑、启用、停用、软删除可用。
- 反馈查看、处理、驳回、软删除可用。
- 内容浏览只读。
- 页面不显示 `undefined`、`null`、`NaN`。

---

## 9. 自查清单

- 规格覆盖：
  - 管理端登录：任务 2、3、8。
  - 数据概览：任务 4。
  - 更新公告管理：任务 5。
  - 用户反馈管理：任务 6。
  - 内容数据浏览：任务 7。
  - 单一管理员权限：任务 2。
  - 用户侧账号隔离：任务 2、8。
  - 不引入 RuoYi 角色/菜单权限：任务 1、2。
  - 不 stage、不 commit：计划头部和所有任务均未包含 Git 暂存/提交命令。
- 表数量：
  - 新增 1 张表：`admin_user`。
  - 修改 2 张现有表：`user_feedback`、`update_notices`。
  - 不新增 `sys_*`、`QRTZ_*`、生成器表。
- 安全边界：
  - `/admin/**` 对 Shiro 匿名，但由 `AdminAuthInterceptor` 保护。
  - 后台登录只查 `admin_user`。
  - 数据库密码只从环境变量读取。
