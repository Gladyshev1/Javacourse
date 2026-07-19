package hotel.io;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Результат операции импорта: сколько записей добавлено, сколько обновлено,
 * и список ошибок по конкретным строкам файла (импорт не прерывается на первой
 * ошибке - "плохие" строки пропускаются, а обо всех проблемах сообщается разом).
 */
public class ImportResult {
    private int added = 0;
    private int updated = 0;
    private final List<String> errors = new ArrayList<>();

    public void incAdded() {
        added++;
    }
    public void incUpdated() {
        updated++;
    }
    public void addError(int lineNumber, String message) {
        errors.add("Строка " + lineNumber + ": " + message);
    }

    public int getAdded() {
        return added;
    }
    public int getUpdated() {
        return updated;
    }
    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public String summary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Добавлено: ").append(added).append(", обновлено: ").append(updated);
        if (hasErrors()) {
            sb.append(", ошибок: ").append(errors.size());
        }
        return sb.toString();
    }
}
