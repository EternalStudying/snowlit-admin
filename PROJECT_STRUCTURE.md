# Snowlit Admin Project Structure

Last updated: 2026-05-19

This repository is a Snowlit-focused admin application built on RuoYi 4.8.3,
Spring Boot 3.5.11, Java 17, Spring MVC, Thymeleaf, MyBatis, Shiro, Druid, and
bundled RuoYi/Bootstrap Table frontend assets.

## Local Agent Rules

- Use `D:\PowerShell-7.6.1\pwsh.exe` with UTF-8 when running PowerShell.
- Use `C:\Users\Acer\.codex\tools\ripgrep\rg.exe` explicitly for searches.
- Do not stage or commit unless the user explicitly asks.
- Keep changes surgical; this repo contains many vendored static assets.
- Snowlit admin does not use RuoYi `sys_user`, `sys_role`, or `sys_menu` as its
  permission model.

## Root Layout

| Path | Purpose |
| --- | --- |
| `pom.xml` | Parent Maven POM. Active modules are `ruoyi-admin`, `ruoyi-framework`, `ruoyi-system`, and `ruoyi-common`. |
| `ruoyi-admin/` | Boot application, Snowlit admin controllers/services/mappers, Thymeleaf templates, static assets, config, and tests. |
| `ruoyi-framework/` | Shared web framework glue: Shiro, datasource setup, interceptors, exception handling, async manager, and mapper scanning. |
| `ruoyi-system/` | Remaining RuoYi system domain/services/mappers needed by framework startup and shared utilities. |
| `ruoyi-common/` | Shared constants, response objects, utilities, annotations, validation, and base domain classes. |
| `sql/` | Database scripts, including `snowlit_admin_20260519.sql`. |
| `docs/superpowers/specs/` | Snowlit admin design specification. |
| `docs/superpowers/plans/` | Snowlit admin implementation plan. |
| `codex-work/` | Temporary local verification logs/scripts. Do not treat as source. |

## Active Maven Modules

```text
ruoyi-admin
  -> ruoyi-framework

ruoyi-framework
  -> ruoyi-system

ruoyi-system
  -> ruoyi-common
```

Legacy `ruoyi-quartz` and `ruoyi-generator` modules were removed from this
workspace because Snowlit admin does not use scheduled jobs or code generation.

## Snowlit Admin Code Map

| Area | Path |
| --- | --- |
| Session constants | `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/constant/` |
| Domain/request objects | `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/domain/` |
| Mapper interfaces | `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/mapper/` |
| Services | `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/service/` |
| Web config | `ruoyi-admin/src/main/java/com/ruoyi/web/core/config/SnowlitAdminWebConfig.java` |
| Admin session interceptor | `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/web/AdminAuthInterceptor.java` |
| Seed runner | `ruoyi-admin/src/main/java/com/ruoyi/snowlit/admin/bootstrap/` |
| MVC controllers | `ruoyi-admin/src/main/java/com/ruoyi/web/controller/snowlit/` |
| MyBatis XML | `ruoyi-admin/src/main/resources/mapper/snowlit/admin/` |
| Thymeleaf pages | `ruoyi-admin/src/main/resources/templates/admin/` |
| Admin CSS | `ruoyi-admin/src/main/resources/static/snowlit/admin.css` |
| Focused tests | `ruoyi-admin/src/test/java/com/ruoyi/snowlit/admin/service/` |

## Runtime Config

- Main class: `ruoyi-admin/src/main/java/com/ruoyi/RuoYiApplication.java`.
- Main config: `ruoyi-admin/src/main/resources/application.yml`.
- Druid datasource config: `ruoyi-admin/src/main/resources/application-druid.yml`.
- Database connection is environment-driven:
  - `SERVER_PUBLIC_IP`
  - `DB_PORT` default `13306`
  - `DB_NAME` default `snowlit`
  - `DB_USERNAME` default `root`
  - `DB_PASSWORD`
- Admin bootstrap user is created only when `SNOWLIT_ADMIN_PASSWORD` is present
  and `admin_user` is empty. `SNOWLIT_ADMIN_USERNAME` defaults to `admin`.

## Web Entry Points

- `GET /admin/login`: admin login page.
- `POST /admin/login`: admin login action using independent session state.
- `POST /admin/logout`: clears admin session.
- `GET /admin`: redirects to dashboard.
- `GET /admin/dashboard`: dashboard page.
- `POST /admin/dashboard/summary`: dashboard JSON summary.
- `GET /admin/update-notice`: update notice management.
- `GET /admin/feedback`: feedback management.
- `GET /admin/content`: read-only content browser.

`/admin/**` is anonymous to RuoYi Shiro and protected by the Snowlit
`AdminAuthInterceptor` with independent `HttpSession` attributes.

## Data Model Notes

- Added table: `admin_user`.
- Extended existing tables:
  - `user_feedback`: process remark/operator/time and soft delete fields.
  - `update_notices`: soft delete fields.
- Reused existing Snowlit business tables:
  - `auth_user`
  - `albums`
  - `album_photos`
  - `wishes`
  - `diary_entries`
  - optional `messages`
- Content browsing uses Java/MyBatis whitelisted methods per module; it does not
  concatenate table names dynamically.

## Build And Verify

```powershell
D:\PowerShell-7.6.1\pwsh.exe -NoLogo -NoProfile -Command '$OutputEncoding=[Console]::OutputEncoding=[System.Text.UTF8Encoding]::new(); [Console]::InputEncoding=[System.Text.Encoding]::UTF8; mvn -pl ruoyi-admin -am test'
```

```powershell
D:\PowerShell-7.6.1\pwsh.exe -NoLogo -NoProfile -Command '$OutputEncoding=[Console]::OutputEncoding=[System.Text.UTF8Encoding]::new(); [Console]::InputEncoding=[System.Text.Encoding]::UTF8; mvn -pl ruoyi-admin -am -DskipTests package'
```

Run packaged jar:

```powershell
D:\PowerShell-7.6.1\pwsh.exe -NoLogo -NoProfile -Command '$OutputEncoding=[Console]::OutputEncoding=[System.Text.UTF8Encoding]::new(); [Console]::InputEncoding=[System.Text.Encoding]::UTF8; & "E:\Java\jdk-21\bin\java.exe" -jar ruoyi-admin\target\ruoyi-admin.jar'
```
