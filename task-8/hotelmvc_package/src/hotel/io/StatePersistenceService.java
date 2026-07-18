package hotel.io;

import hotel.exception.ImportExportException;
import hotel.model.HotelState;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Сохранение и восстановление состояния программы при помощи стандартной
 * сериализации Java (ObjectOutputStream / ObjectInputStream).
 * Сохраняется/загружается единый объект {@link HotelState} - снимок
 * всего изменяемого состояния модели {@link hotel.model.Hotel}.
 */
public final class StatePersistenceService {

    private StatePersistenceService() {
    }

    /** Сериализует состояние в файл по указанному пути. */
    public static void save(String path, HotelState state) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(state);
        } catch (IOException e) {
            throw new ImportExportException("Не удалось сохранить состояние приложения в файл '" + path
                    + "': " + e.getMessage(), e);
        }
    }

    /**
     * Восстанавливает состояние из файла по указанному пути.
     * Если файл не существует (например, первый запуск программы), возвращает {@code null} -
     * это не ошибка, а сигнал о том, что сохранённого состояния ещё нет.
     */
    public static HotelState load(String path) {
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            Object obj = in.readObject();
            if (!(obj instanceof HotelState state)) {
                throw new ImportExportException("Файл состояния '" + path + "' повреждён или имеет неверный формат.");
            }
            return state;
        } catch (IOException | ClassNotFoundException e) {
            throw new ImportExportException("Не удалось загрузить состояние приложения из файла '" + path
                    + "': " + e.getMessage(), e);
        }
    }
}
