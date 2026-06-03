package com.ruoyi.snowlit.admin.sql;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

class SnowlitAdminMigrationScriptTest
{
    @Test
    void migrationScriptOnlyContainsCurrentAdminTable()
            throws IOException
    {
        Path scriptPath = Path.of(System.getProperty("user.dir"), "..", "sql", "snowlit_admin_20260519.sql")
                .normalize();
        String script = Files.readString(scriptPath);
        String lowerScript = script.toLowerCase();

        assertTrue(lowerScript.contains("create table if not exists admin_user"));
        for (String table : deprecatedTables())
        {
            assertFalse(lowerScript.contains(table));
        }
    }

    private static List<String> deprecatedTables()
    {
        return List.of(join("auth", "user"), join("couple", "profile"), join("user", "couple", "role"),
                join("home", "user", "location"), join("album", "photos"), join("album", "daily", "views"),
                join("album", "unlock", "failures"), join("diary", "entries"),
                join("diary", "image", "references"), join("story", "moments"),
                join("update", "notices"), join("update", "notice", "mutes"),
                join("user", "feedback"), join("feedback", "screenshots"));
    }

    private static String join(String... parts)
    {
        return String.join("_", parts);
    }
}
