package hotel.io;

import hotel.exception.ImportExportException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Небольшой набор утилит для чтения и записи CSV-файлов.
 * Поддерживает простое экранирование значений, содержащих запятую, кавычки
 * или перенос строки (значение оборачивается в двойные кавычки,
 * внутренние кавычки удваиваются - стандартное правило формата CSV).
 * Все ошибки ввода-вывода оборачиваются в {@link ImportExportException},
 * чтобы верхний уровень (View) мог единообразно их обработать.
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuoting = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuoting ? "\"" + escaped + "\"" : escaped;
    }

    public static String joinLine(List<String> fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(fields.get(i)));
        }
        return sb.toString();
    }

    /** Разбирает одну строку CSV в список значений полей (с учётом кавычек). */
    public static List<String> splitLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    result.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
            i++;
        }
        result.add(current.toString());
        return result;
    }

    public static void writeLines(String path, List<String> lines) {
        try {
            Path filePath = Path.of(path);
            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ImportExportException("Не удалось записать файл '" + path + "': " + e.getMessage(), e);
        } catch (java.nio.file.InvalidPathException e) {
            throw new ImportExportException("Некорректный путь к файлу: '" + path + "'.", e);
        }
    }

    public static List<String> readLines(String path) {
        try {
            Path filePath = Path.of(path);
            if (!Files.exists(filePath)) {
                throw new ImportExportException("Файл не найден: '" + path + "'.");
            }
            return Files.readAllLines(filePath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ImportExportException("Не удалось прочитать файл '" + path + "': " + e.getMessage(), e);
        } catch (java.nio.file.InvalidPathException e) {
            throw new ImportExportException("Некорректный путь к файлу: '" + path + "'.", e);
        }
    }
}
