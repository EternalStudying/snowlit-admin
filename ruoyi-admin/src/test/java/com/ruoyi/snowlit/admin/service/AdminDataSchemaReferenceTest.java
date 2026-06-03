package com.ruoyi.snowlit.admin.service;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class AdminDataSchemaReferenceTest
{
    private static final List<String> DEPRECATED_TABLES = List.of(join("auth", "user"), join("couple", "profile"),
            join("user", "couple", "role"), join("home", "user", "location"), join("album", "photos"),
            join("album", "daily", "views"), join("album", "unlock", "failures"), join("diary", "entries"),
            join("diary", "image", "references"), join("story", "moments"), join("update", "notices"),
            join("update", "notice", "mutes"), join("user", "feedback"), join("feedback", "screenshots"));

    @Test
    void adminRuntimeFilesDoNotReferenceDeprecatedTables()
            throws IOException
    {
        Path adminRoot = Path.of(System.getProperty("user.dir"), "src", "main").normalize();
        StringBuilder content = new StringBuilder();
        try (Stream<Path> paths = Files.walk(adminRoot))
        {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java") || path.toString().endsWith(".xml")
                            || path.toString().endsWith(".html"))
                    .forEach(path -> append(content, path));
        }
        String allRuntimeText = content.toString();
        for (String table : DEPRECATED_TABLES)
        {
            assertFalse(allRuntimeText.contains(table), table + " should not be referenced by admin runtime files");
        }
    }

    private static void append(StringBuilder content, Path path)
    {
        try
        {
            content.append(Files.readString(path)).append('\n');
        }
        catch (IOException e)
        {
            throw new IllegalStateException(e);
        }
    }

    private static String join(String... parts)
    {
        return String.join("_", parts);
    }
}
