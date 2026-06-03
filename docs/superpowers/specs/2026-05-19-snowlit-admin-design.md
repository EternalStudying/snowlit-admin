# Snowlit Admin Design

Status: Approved for implementation planning  
Date: 2026-05-19  
Product: Snowlit  
Scope: Minimal CRUD-oriented management system

## 1. Product Goal

Build a small management backend for Snowlit, a private two-person memory space. The admin system should support login, dashboard statistics, update notice management, feedback handling, and read-only browsing of user-side content data.

This is not a full RuoYi platform migration. The goal is the simplest useful admin system for Snowlit operations.

## 2. Key Decisions

- Use one admin permission level only: logged-in admin.
- Add one isolated `admin_user` table instead of reusing `auth_user`.
- Do not introduce RuoYi `sys_user`, `sys_role`, `sys_menu`, menu permissions, button permissions, department, post, generator, or Quartz modules for V1.
- Keep user-side accounts in `auth_user` completely separate from admin login.
- Use Spring MVC, Thymeleaf, MyBatis, and the existing Java project structure.
- Protect `/admin/**` with a lightweight session-based admin login interceptor.

## 3. Non-Goals

- No super admin vs normal admin split in V1.
- No role management UI.
- No admin account management UI.
- No button-level permissions.
- No creation, editing, or deletion for user content browsing.
- No separate SPA frontend.
- No `/api/admin/**` REST layer unless needed by the Thymeleaf pages.
- No broad RuoYi template cleanup beyond what is necessary to keep the Snowlit admin clear.

## 4. Database Design

### New Table

Add one admin-only table:

```sql
admin_user
- id bigint primary key auto_increment
- username varchar(60) unique not null
- password_hash varchar(100) not null
- password_salt varchar(64) not null
- display_name varchar(80) not null
- enabled tinyint(1) not null default 1
- last_login_at datetime null
- created_at datetime not null
- updated_at datetime not null
```

The seed data should create one initial enabled admin account.

### Existing Table Changes

Update `user_feedback`:

```sql
- process_remark varchar(1000) null
- processed_by bigint null
- processed_at datetime null
- deleted tinyint(1) not null default 0
- deleted_at datetime null
```

Update `update_notices`:

```sql
- deleted tinyint(1) not null default 0
- deleted_at datetime null
```

No new Snowlit business tables are required for V1.

## 5. Admin Routes

Page routes:

- `GET /admin/login`
- `POST /admin/login`
- `POST /admin/logout`
- `GET /admin`
- `GET /admin/dashboard`
- `GET /admin/update-notices`
- `GET /admin/update-notices/add`
- `GET /admin/update-notices/edit/{id}`
- `GET /admin/update-notices/view/{id}`
- `GET /admin/feedback`
- `GET /admin/feedback/view/{id}`
- `GET /admin/content`
- `GET /admin/content/view/{module}/{id}`

Data/action routes may follow the existing RuoYi table conventions where useful:

- `POST /admin/dashboard/summary`
- `POST /admin/update-notices/list`
- `POST /admin/update-notices/add`
- `POST /admin/update-notices/edit`
- `POST /admin/update-notices/enable/{id}`
- `POST /admin/update-notices/disable/{id}`
- `POST /admin/update-notices/remove`
- `POST /admin/feedback/list`
- `POST /admin/feedback/status`
- `POST /admin/feedback/remove`
- `POST /admin/content/list`

## 6. Authentication Flow

Admin login uses the `admin_user` table only.

Flow:

1. Admin submits username and password on `/admin/login`.
2. Backend validates against `admin_user`.
3. If account is disabled, reject login.
4. On success, store `SNOWLIT_ADMIN_USER_ID` and display name in HTTP session.
5. `/admin/**` requests require this session key, except `/admin/login`.
6. Logout removes admin session keys and redirects to `/admin/login`.
7. User-side `auth_user` credentials are never checked for admin login.

Password hashing should use Shiro's existing hashing support with a per-admin random salt stored in `admin_user.password_salt`. Do not reuse RuoYi's `SysPasswordService`, because it is coupled to `SysUser` and the removed `sys_user` model.

## 7. Pages And Behavior

### Admin Login

Fields:

- Username
- Password

Behavior:

- Successful login redirects to `/admin`.
- Failed login shows a clear error.
- Expired or missing session redirects to `/admin/login`.

### Dashboard

Cards:

- User count
- Album count
- Photo count
- Wish/checklist count
- Diary count
- Message count
- Pending feedback count
- Current enabled update notice title

Also show latest 5 feedback items with title, type, status, submitter, and submit time.

Actions:

- Jump to update notice management
- Jump to feedback management
- Jump to content browsing
- Refresh statistics

### Update Notice Management

Backed by `update_notices`.

Fields:

- ID
- Title
- Version
- Items JSON/content
- Enabled
- Published at
- Created at
- Updated at

Filters:

- Enabled status: all, enabled, disabled
- Keyword across title and items/content

Actions:

- Add
- Edit
- Enable
- Disable
- View detail
- Soft delete

Enable rule:

- Enabling one notice should disable other non-deleted notices so user-side latest notice remains unambiguous.

### Feedback Management

Backed by `user_feedback`.

Fields:

- ID
- Type
- Status
- Title
- Content
- Contact
- Submit user
- Page URL
- User Agent
- Screenshot URL list from `screenshot_urls_json`
- Created at
- Process remark
- Processed by
- Processed at

Filters:

- Type
- Status
- Keyword across title, content, and contact
- Created time range

Actions:

- View detail
- Open screenshot links
- Change status
- Fill process remark
- Mark resolved
- Mark rejected
- Soft delete

Status values:

- `pending`
- `processing`
- `resolved`
- `rejected`

### Content Data Browsing

Read-only list over these modules:

- Albums: `albums`
- Photos: `album_photos`
- Wishes/checklists: `wishes`
- Diary: `diary_entries`
- Messages: `messages`

Fields:

- Module
- ID
- Title or summary
- Creator/author if available
- Created time
- Updated time if available
- Status

Filters:

- Module
- Keyword
- Created time range

Actions:

- View detail only

No add, edit, delete, or moderation action in V1.

## 8. UI Direction

Use a restrained Snowlit admin style:

- Warm paper-like visual tone.
- Clearer and denser than the user-facing Snowlit experience.
- Left navigation, top account area, main table/detail area.
- Tables with filters, pagination, status tags, and modal or drawer-style details.
- Desktop admin experience is the priority.

The first screen after login is the usable dashboard, not a marketing page.

## 9. Error And Empty States

- Never render `undefined`, `null`, or `NaN`.
- Empty tables should show a neutral empty state.
- Missing optional fields should render as `-`.
- Invalid actions should return a clear message and leave data unchanged.
- Soft-deleted records should be excluded from normal lists.

## 10. Verification Criteria

- Admin can log in and log out.
- Refresh preserves admin login while session is valid.
- Expired or missing session redirects `/admin/**` to `/admin/login`.
- User-side `auth_user` accounts cannot log in to admin.
- Dashboard shows real counts from the Snowlit database.
- Update notices can be added, edited, enabled, disabled, viewed, and soft-deleted.
- User-side latest update notice remains readable from the existing user-facing path after admin edits.
- Feedback can be listed, viewed, processed, rejected, and soft-deleted.
- Content data browsing lists albums, photos, wishes, diary entries, and messages read-only.
- Build passes.
- No staging or committing is performed unless explicitly requested.

## 11. Implementation Notes

- Keep changes surgical and avoid broad RuoYi cleanup in V1.
- Prefer adding Snowlit-specific packages/classes rather than modifying unrelated RuoYi system modules.
- Do not print database secrets or server IP values in logs or documentation.
- SQL migration should be kept as a separate file so it can be reviewed before applying to the remote database.
