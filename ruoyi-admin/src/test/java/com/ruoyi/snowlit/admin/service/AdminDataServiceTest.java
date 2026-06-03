package com.ruoyi.snowlit.admin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.ruoyi.snowlit.admin.domain.DataWriteField;
import com.ruoyi.snowlit.admin.domain.DataWritePayload;
import com.ruoyi.snowlit.admin.domain.ManagedColumn;
import com.ruoyi.snowlit.admin.domain.ManagedTable;
import com.ruoyi.snowlit.admin.mapper.AdminDataMapper;

class AdminDataServiceTest
{
    @Test
    void registersAllRealTables()
    {
        AdminDataService service = service(new RecordingAdminDataMapper());

        Set<String> keys = service.listTables().stream().map(ManagedTable::getTableKey).collect(Collectors.toSet());

        assertEquals(Set.of("admin_user", "users", "couples", "albums", "photos", "album_activity",
                "album_locks", "wishes", "diaries", "diary_uploads", "diary_images", "moments",
                "messages", "notices", "notice_mutes", "feedback", "feedback_images"), keys);
    }

    @Test
    void doesNotRegisterDeprecatedTables()
    {
        AdminDataService service = service(new RecordingAdminDataMapper());
        Set<String> keys = service.listTables().stream().map(ManagedTable::getTableKey).collect(Collectors.toSet());

        assertFalse(keys.contains(join("auth", "user")));
        assertFalse(keys.contains(join("album", "photos")));
        assertFalse(keys.contains(join("diary", "entries")));
        assertFalse(keys.contains(join("update", "notices")));
        assertFalse(keys.contains(join("user", "feedback")));
    }

    @Test
    void rejectsUnknownTableKey()
    {
        AdminDataService service = service(new RecordingAdminDataMapper());

        String deprecatedTable = join("auth", "user");
        assertThrows(IllegalArgumentException.class, () -> service.requireTable(deprecatedTable));
        assertThrows(IllegalArgumentException.class, () -> service.selectList(deprecatedTable, null));
        assertThrows(IllegalArgumentException.class, () -> service.insert(deprecatedTable, new LinkedHashMap<>()));
    }

    @Test
    void ignoresNonWhitelistedAndReadOnlyFields()
    {
        RecordingAdminDataMapper mapper = new RecordingAdminDataMapper();
        AdminDataService service = service(mapper);
        Map<String, String[]> params = params(
                "title", "相册",
                "description", "描述",
                "cover_photo_url", "https://example.test/a.jpg",
                "author_name", "管理员",
                "event_date", "2026-05-24",
                "location", "杭州",
                "visibility", "public",
                "id", "999",
                "created_at", "2000-01-01 00:00:00",
                "deleted", "1",
                "not_a_column", "bad");

        service.insert("albums", params);

        List<String> columns = mapper.lastPayload.getFields().stream().map(DataWriteField::getColumnName)
                .collect(Collectors.toList());
        assertTrue(columns.contains("title"));
        assertFalse(columns.contains("id"));
        assertTrue(mapper.lastPayload.getFields().stream()
                .anyMatch(field -> "created_at".equals(field.getColumnName()) && field.isCurrentTimestamp()));
        assertFalse(columns.contains("deleted"));
        assertFalse(columns.contains("not_a_column"));
    }

    @Test
    void softDeleteTablesUseSoftDelete()
    {
        RecordingAdminDataMapper mapper = new RecordingAdminDataMapper();
        AdminDataService service = service(mapper);

        service.delete("diaries", 9L);
        assertEquals("soft", mapper.lastDelete);
        assertEquals("diaries", mapper.lastTable.getTableName());

        service.delete("moments", 9L);
        assertEquals("soft", mapper.lastDelete);
        assertEquals("moments", mapper.lastTable.getTableName());

        service.delete("messages", 9L);
        assertEquals("soft", mapper.lastDelete);
        assertEquals("messages", mapper.lastTable.getTableName());
    }

    @Test
    void adminUserDoesNotExposePasswordHashOrSalt()
    {
        RecordingAdminDataMapper mapper = new RecordingAdminDataMapper();
        AdminDataService service = service(mapper);
        ManagedTable table = service.requireTable("admin_user");

        assertFalse(table.getListColumns().stream().anyMatch(c -> c.getName().startsWith("password_")));
        assertFalse(table.getDetailColumns().stream().anyMatch(c -> c.getName().startsWith("password_")));
        assertFalse(table.getAddColumns().stream().anyMatch(c -> c.getName().startsWith("password_")));
        assertTrue(table.getAddColumns().stream().anyMatch(c -> "password".equals(c.getName())));

        service.insert("admin_user", params("username", "ops", "password", "plain-password",
                "display_name", "运维", "enabled", "1"));

        Map<String, Object> values = mapper.lastPayload.getFields().stream()
                .collect(Collectors.toMap(DataWriteField::getColumnName, DataWriteField::getValue));
        assertTrue(values.containsKey("password_hash"));
        assertTrue(values.containsKey("password_salt"));
        assertFalse("plain-password".equals(values.get("password_hash")));
    }

    @Test
    void usersDoesNotExposePasswordHash()
    {
        RecordingAdminDataMapper mapper = new RecordingAdminDataMapper();
        AdminDataService service = service(mapper);
        ManagedTable table = service.requireTable("users");

        assertFalse(table.getListColumns().stream().anyMatch(c -> c.getName().equals("password_hash")));
        assertFalse(table.getDetailColumns().stream().anyMatch(c -> c.getName().equals("password_hash")));
        assertFalse(table.getAddColumns().stream().anyMatch(c -> c.getName().equals("password_hash")));
        assertTrue(table.getAddColumns().stream().anyMatch(c -> "password".equals(c.getName())));
    }

    @Test
    void usersPasswordIsSavedWithBCrypt()
    {
        RecordingAdminDataMapper mapper = new RecordingAdminDataMapper();
        AdminDataService service = service(mapper);

        service.insert("users", params("username", "codex-user", "display_name", "Codex User",
                "password", "plain-password"));

        Map<String, Object> values = mapper.lastPayload.getFields().stream()
                .collect(Collectors.toMap(DataWriteField::getColumnName, DataWriteField::getValue));
        String passwordHash = String.valueOf(values.get("password_hash"));
        assertTrue(passwordHash.startsWith("$2"));
        assertTrue(new BCryptPasswordEncoder().matches("plain-password", passwordHash));
        assertFalse(passwordHash.matches("[0-9a-f]{64}"));
    }

    @Test
    void foreignKeyDeleteFailureReturnsFriendlyMessage()
    {
        RecordingAdminDataMapper mapper = new RecordingAdminDataMapper();
        mapper.failDeleteWithForeignKey = true;
        AdminDataService service = service(mapper);

        AdminDataResult result = service.delete("albums", 1L);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("关联数据"));
    }

    @Test
    void hardDeleteWithExistingReferencesFailsBeforeDelete()
    {
        RecordingAdminDataMapper mapper = new RecordingAdminDataMapper();
        mapper.referenceCount = 2;
        AdminDataService service = service(mapper);

        AdminDataResult result = service.delete("albums", 1L);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("照片"));
        assertTrue(result.getMessage().contains("2"));
        assertFalse(mapper.hardDeleteCalled);
    }

    @Test
    void invalidDateFailsBeforeWriting()
    {
        RecordingAdminDataMapper mapper = new RecordingAdminDataMapper();
        AdminDataService service = service(mapper);
        Map<String, String[]> params = params(
                "title", "相册",
                "description", "描述",
                "cover_photo_url", "https://example.test/a.jpg",
                "author_name", "管理员",
                "event_date", "not-a-date",
                "location", "杭州",
                "visibility", "public");

        AdminDataResult result = service.insert("albums", params);

        assertFalse(result.isSuccess());
        assertEquals("事件日期格式无效", result.getMessage());
        assertFalse(mapper.insertCalled);
    }

    private static AdminDataService service(RecordingAdminDataMapper mapper)
    {
        return new AdminDataService(mapper, new AdminPasswordService());
    }

    private static Map<String, String[]> params(String... pairs)
    {
        Map<String, String[]> params = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2)
        {
            params.put(pairs[i], new String[] { pairs[i + 1] });
        }
        return params;
    }

    private static String join(String... parts)
    {
        return String.join("_", parts);
    }

    private static class RecordingAdminDataMapper implements AdminDataMapper
    {
        private DataWritePayload lastPayload;
        private ManagedTable lastTable;
        private String lastDelete;
        private boolean failDeleteWithForeignKey;
        private boolean hardDeleteCalled;
        private boolean insertCalled;
        private int referenceCount;

        @Override
        public List<Map<String, Object>> selectList(ManagedTable table, List<?> columns, String keyword)
        {
            lastTable = table;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put(table.getPkColumn(), 1L);
            return new ArrayList<>(Arrays.asList(row));
        }

        @Override
        public Map<String, Object> selectDetail(ManagedTable table, List<?> columns, Long id)
        {
            lastTable = table;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put(table.getPkColumn(), id);
            return row;
        }

        @Override
        public int insert(DataWritePayload payload)
        {
            insertCalled = true;
            lastPayload = payload;
            return 1;
        }

        @Override
        public int update(DataWritePayload payload)
        {
            lastPayload = payload;
            return 1;
        }

        @Override
        public int hardDelete(ManagedTable table, Long id)
        {
            hardDeleteCalled = true;
            lastTable = table;
            lastDelete = "hard";
            if (failDeleteWithForeignKey)
            {
                throw new DataIntegrityViolationException("foreign key");
            }
            return 1;
        }

        @Override
        public int softDelete(ManagedTable table, Long id)
        {
            lastTable = table;
            lastDelete = "soft";
            return 1;
        }

        @Override
        public int countReferences(ManagedTable table, ManagedColumn column, Long id)
        {
            return referenceCount;
        }
    }
}
