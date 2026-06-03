package com.ruoyi.snowlit.admin.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.ruoyi.snowlit.admin.domain.ColumnType;
import com.ruoyi.snowlit.admin.domain.DeleteStrategy;
import com.ruoyi.snowlit.admin.domain.ManagedColumn;
import com.ruoyi.snowlit.admin.domain.ManagedTable;

public final class AdminDataRegistry
{
    private AdminDataRegistry()
    {
    }

    public static List<ManagedTable> tables()
    {
        List<ManagedTable> tables = new ArrayList<>();
        tables.add(adminUser());
        tables.add(users());
        tables.add(couples());
        tables.add(albums());
        tables.add(photos());
        tables.add(albumActivity());
        tables.add(albumLocks());
        tables.add(wishes());
        tables.add(diaries());
        tables.add(diaryUploads());
        tables.add(diaryImages());
        tables.add(moments());
        tables.add(messages());
        tables.add(notices());
        tables.add(noticeMutes());
        tables.add(feedback());
        tables.add(feedbackImages());
        return tables;
    }

    private static ManagedTable adminUser()
    {
        return table("admin_user", "管理员账号", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                text("username", "用户名", true).list().search().add(),
                ManagedColumn.formOnly("password", "密码", ColumnType.PASSWORD).requiredOnAdd().add().edit(),
                text("display_name", "显示名", true).list().search().write(),
                bool("enabled", "启用").list().write(),
                dt("last_login_at", "最后登录时间").nullable().list().readOnly(),
                dt("created_at", "创建时间").list().readOnly(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable users()
    {
        return table("users", "用户账号", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                text("username", "用户名", true).list().search().write(),
                text("display_name", "显示名", true).list().search().write(),
                ManagedColumn.formOnly("password", "密码", ColumnType.PASSWORD).requiredOnAdd().add().edit(),
                text("avatar_url", "头像 URL", false).nullable().write(),
                text("bio", "简介", false).nullable().search().write(),
                text("mood", "心情", false).nullable().write(),
                text("couple_role", "情侣角色", false).nullable().list().search().write(),
                decimal("home_latitude", "首页纬度", false).nullable().write(),
                decimal("home_longitude", "首页经度", false).nullable().write(),
                text("home_city", "首页城市", false).nullable().list().search().write(),
                text("home_district", "首页区县", false).nullable().write(),
                text("home_province", "首页省份", false).nullable().write(),
                text("home_country", "首页国家", false).nullable().write(),
                text("home_weather", "首页天气", false).nullable().write(),
                decimal("home_temperature", "首页温度", false).nullable().write(),
                dt("last_online_at", "最后在线时间").nullable().write(),
                text("wechat_openid", "微信 OpenID", false).nullable().write(),
                text("wechat_unionid", "微信 UnionID", false).nullable().write(),
                dt("wechat_bound_at", "微信绑定时间").nullable().write(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable couples()
    {
        return table("couples", "情侣资料", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                text("partner_a_name", "成员 A", true).list().search().write(),
                text("partner_b_name", "成员 B", true).list().search().write(),
                date("started_on", "开始日期", true).list().write(),
                date("anniversary_on", "纪念日", true).list().write(),
                text("slogan", "标语", true).search().write());
    }

    private static ManagedTable albums()
    {
        return table("albums", "相册", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                text("title", "标题", true).list().search().write(),
                area("description", "描述", true).search().write(),
                text("cover_photo_url", "封面图 URL", true).write(),
                text("author_name", "作者", true).list().search().write(),
                dt("created_at", "创建时间").list().readOnly(),
                date("event_date", "事件日期", true).list().write(),
                text("location", "地点", true).list().search().write(),
                lng("view_count", "浏览数", false).list().write(),
                lng("like_count", "点赞数", false).list().write(),
                text("visibility", "可见性", true).list().write(),
                text("private_password_hash", "私密密码哈希", false).nullable().write(),
                bool("pinned", "置顶").list().write(),
                integer("sort_order", "排序", false).write(),
                text("status", "状态", false).list().write(),
                dt("published_at", "发布时间").nullable().write(),
                lng("created_by_user_id", "创建用户 ID", false).nullable().write().reference("users.id"));
    }

    private static ManagedTable photos()
    {
        return table("photos", "照片", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                lng("album_id", "相册 ID", true).list().write().reference("albums.id"),
                text("caption", "标题", true).list().search().write(),
                area("description", "描述", true).search().write(),
                date("taken_at", "拍摄日期", true).list().write(),
                text("location", "地点", true).list().search().write(),
                integer("sort_order", "排序", false).write(),
                integer("width", "宽度", true).write(),
                integer("height", "高度", true).write(),
                text("original_url", "原图 URL", false).nullable().write(),
                text("original_object_name", "原图对象名", false).nullable().write(),
                text("original_content_type", "原图内容类型", false).nullable().write(),
                lng("original_size_bytes", "原图字节数", false).nullable().write(),
                text("preview_url", "预览图 URL", true).list().write(),
                text("preview_object_name", "预览图对象名", false).nullable().write(),
                text("preview_content_type", "预览图内容类型", false).nullable().write(),
                lng("preview_size_bytes", "预览图字节数", false).nullable().write());
    }

    private static ManagedTable albumActivity()
    {
        return table("album_activity", "相册活动", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                lng("album_id", "相册 ID", true).list().write().reference("albums.id"),
                lng("user_id", "用户 ID", true).list().write().reference("users.id"),
                date("activity_date", "活动日期", true).list().write(),
                bool("viewed", "已浏览").list().write(),
                bool("liked", "已点赞").list().write(),
                dt("first_viewed_at", "首次浏览时间").nullable().write(),
                dt("liked_at", "点赞时间").nullable().write(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable albumLocks()
    {
        return table("album_locks", "相册锁定", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                lng("album_id", "相册 ID", true).list().write().reference("albums.id"),
                lng("user_id", "用户 ID", true).list().write().reference("users.id"),
                integer("failure_count", "失败次数", false).list().write(),
                dt("locked_until", "锁定到").nullable().write(),
                dt("last_failed_at", "最后失败时间").list().write(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable wishes()
    {
        return table("wishes", "清单", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                text("title", "标题", true).list().search().write(),
                area("description", "描述", true).search().write(),
                text("category", "分类", true).list().write(),
                bool("completed", "已完成").list().write(),
                text("image_url", "图片 URL", false).nullable().write(),
                text("location_name", "地点名称", false).nullable().search().write(),
                decimal("latitude", "纬度", false).nullable().write(),
                decimal("longitude", "经度", false).nullable().write(),
                area("note", "备注", false).nullable().write(),
                dt("expected_completed_at", "预计完成时间").nullable().write(),
                dt("completed_at", "完成时间").nullable().write(),
                dt("created_at", "创建时间").list().readOnly(),
                dt("updated_at", "更新时间").list().readOnly(),
                lng("last_operated_by_user_id", "最后操作用户 ID", false).nullable().write().reference("users.id"),
                dt("last_operated_at", "最后操作时间").nullable().write());
    }

    private static ManagedTable diaries()
    {
        return table("diaries", "日记", "id", DeleteStrategy.SOFT_FLAG_AND_TIME,
                pkAuto("id", "ID"),
                text("role", "角色", true).list().search().write(),
                lng("author_user_id", "作者用户 ID", true).list().write().reference("users.id"),
                area("content_markdown", "正文 Markdown", true).search().write(),
                text("title", "标题", true).list().search().write(),
                text("summary", "摘要", true).list().search().write(),
                text("visibility", "可见性", true).list().write(),
                text("mood_key", "心情", true).write(),
                date("entry_date", "日期", true).list().write(),
                text("weather", "天气", false).nullable().write(),
                text("raw_weather", "原始天气", false).nullable().write(),
                decimal("temperature", "温度", false).nullable().write(),
                text("wind_direction", "风向", false).nullable().write(),
                text("wind_power", "风力", false).nullable().write(),
                text("humidity", "湿度", false).nullable().write(),
                text("province", "省份", false).nullable().write(),
                text("city", "城市", false).nullable().search().write(),
                text("district", "区县", false).nullable().write(),
                text("location_name", "地点名称", false).nullable().search().write(),
                decimal("latitude", "纬度", false).nullable().write(),
                decimal("longitude", "经度", false).nullable().write(),
                dt("created_at", "创建时间").list().readOnly(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable diaryUploads()
    {
        return table("diary_uploads", "日记上传", "id", DeleteStrategy.SOFT_FLAG_AND_TIME,
                pkAuto("id", "ID"),
                lng("user_id", "用户 ID", true).list().write().reference("users.id"),
                text("object_name", "对象名", true).search().write(),
                text("url", "URL", true).list().search().write(),
                text("content_type", "内容类型", true).list().write(),
                lng("size_bytes", "大小字节", true).list().write(),
                bool("temporary", "临时").list().write(),
                dt("created_at", "创建时间").list().readOnly(),
                dt("promoted_at", "转正时间").nullable().write());
    }

    private static ManagedTable diaryImages()
    {
        return table("diary_images", "日记图片引用", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                lng("diary_id", "日记 ID", true).list().write().reference("diaries.id"),
                lng("upload_id", "上传 ID", false).nullable().list().write().reference("diary_uploads.id"),
                text("image_url", "图片 URL", true).list().search().write(),
                dt("created_at", "创建时间").list().readOnly());
    }

    private static ManagedTable moments()
    {
        return table("moments", "故事时间线", "id", DeleteStrategy.SOFT_TIME_ONLY,
                pkAuto("id", "ID"),
                text("title", "标题", true).list().search().write(),
                area("content", "内容", true).search().write(),
                dt("event_time", "事件时间").list().write(),
                dt("end_time", "结束时间").nullable().write(),
                text("location_name", "地点名称", true).list().search().write(),
                text("address", "地址", false).nullable().write(),
                decimal("longitude", "经度", true).write(),
                decimal("latitude", "纬度", true).write(),
                text("category", "分类", true).list().write(),
                area("images_json", "图片 JSON", true).write(),
                lng("created_by_user_id", "创建用户 ID", true).list().write().reference("users.id"),
                dt("created_at", "创建时间").list().readOnly(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable messages()
    {
        return table("messages", "留言", "id", DeleteStrategy.SOFT_TIME_ONLY,
                pkAuto("id", "ID"),
                lng("author_user_id", "作者用户 ID", true).list().write().reference("users.id"),
                area("content", "内容", true).list().search().write(),
                text("image_url", "图片 URL", false).nullable().write(),
                text("image_object_name", "图片对象名", false).nullable().write(),
                text("image_content_type", "图片内容类型", false).nullable().write(),
                lng("image_size_bytes", "图片字节数", false).nullable().write(),
                dt("created_at", "创建时间").list().readOnly());
    }

    private static ManagedTable notices()
    {
        return table("notices", "更新公告", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                text("client_type", "客户端类型", true).list().search().write(),
                text("title", "标题", true).list().search().write(),
                text("version", "版本", true).list().search().write(),
                area("items_json", "更新内容 JSON", true).write(),
                bool("enabled", "启用").list().write(),
                dt("published_at", "发布时间").list().write(),
                dt("created_at", "创建时间").list().readOnly(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable noticeMutes()
    {
        return table("notice_mutes", "公告免打扰", "user_id", DeleteStrategy.HARD,
                pkManual("user_id", "用户 ID").reference("users.id"),
                text("client_type", "客户端类型", true).list().search().write(),
                dt("muted_until", "免打扰到").list().write(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable feedback()
    {
        return table("feedback", "用户反馈", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                lng("user_id", "用户 ID", true).list().write().reference("users.id"),
                text("type", "类型", true).list().write(),
                text("title", "标题", true).list().search().write(),
                area("content", "内容", true).search().write(),
                text("contact", "联系方式", false).nullable().write(),
                area("image_urls_json", "图片 URL JSON", true).write(),
                text("page_url", "页面 URL", false).nullable().write(),
                text("user_agent", "User Agent", false).nullable().write(),
                text("status", "状态", true).list().write(),
                dt("created_at", "创建时间").list().readOnly(),
                dt("updated_at", "更新时间").list().readOnly());
    }

    private static ManagedTable feedbackImages()
    {
        return table("feedback_images", "反馈图片", "id", DeleteStrategy.HARD,
                pkAuto("id", "ID"),
                lng("user_id", "用户 ID", true).list().write().reference("users.id"),
                text("object_name", "对象名", true).search().write(),
                text("url", "URL", true).list().search().write(),
                text("content_type", "内容类型", true).list().write(),
                lng("size_bytes", "大小字节", true).list().write(),
                dt("created_at", "创建时间").list().readOnly());
    }

    private static ManagedTable table(String tableKey, String displayName, String pkColumn,
            DeleteStrategy deleteStrategy, ManagedColumn... columns)
    {
        return new ManagedTable(tableKey, displayName, tableKey, pkColumn, deleteStrategy, Arrays.asList(columns));
    }

    private static ManagedColumn pkAuto(String name, String label)
    {
        return ManagedColumn.of(name, label, ColumnType.LONG).list().readOnly();
    }

    private static ManagedColumn pkManual(String name, String label)
    {
        return ManagedColumn.of(name, label, ColumnType.LONG).required().list().add();
    }

    private static ManagedColumn text(String name, String label, boolean required)
    {
        ManagedColumn column = ManagedColumn.of(name, label, ColumnType.TEXT);
        return required ? column.required() : column;
    }

    private static ManagedColumn area(String name, String label, boolean required)
    {
        ManagedColumn column = ManagedColumn.of(name, label, ColumnType.TEXTAREA);
        return required ? column.required() : column;
    }

    private static ManagedColumn lng(String name, String label, boolean required)
    {
        ManagedColumn column = ManagedColumn.of(name, label, ColumnType.LONG);
        return required ? column.required() : column;
    }

    private static ManagedColumn integer(String name, String label, boolean required)
    {
        ManagedColumn column = ManagedColumn.of(name, label, ColumnType.INTEGER);
        return required ? column.required() : column;
    }

    private static ManagedColumn decimal(String name, String label, boolean required)
    {
        ManagedColumn column = ManagedColumn.of(name, label, ColumnType.DECIMAL);
        return required ? column.required() : column;
    }

    private static ManagedColumn bool(String name, String label)
    {
        return ManagedColumn.of(name, label, ColumnType.BOOLEAN);
    }

    private static ManagedColumn date(String name, String label, boolean required)
    {
        ManagedColumn column = ManagedColumn.of(name, label, ColumnType.DATE);
        return required ? column.required() : column;
    }

    private static ManagedColumn dt(String name, String label)
    {
        return ManagedColumn.of(name, label, ColumnType.DATETIME);
    }
}
