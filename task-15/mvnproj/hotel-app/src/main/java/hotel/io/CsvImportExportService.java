package hotel.io;

import hotel.exception.HotelException;
import hotel.exception.ImportExportException;
import hotel.exception.ValidationException;
import hotel.model.Hotel;
import hotel.model.Room;
import hotel.model.RoomStatus;
import hotel.model.Service;
import hotel.model.ServiceUsage;
import hotel.model.Stay;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Импорт и экспорт данных сущностей (номера, услуги, проживания, использования услуг)
 * в формате CSV.
 *
 * Правила импорта:
 * - Запись с ID, совпадающим с уже существующей сущностью, ОБНОВЛЯЕТ её;
 * - Запись с новым ID ДОБАВЛЯЕТ новую сущность;
 * - Связи между объектами (проживание -> номер, использование услуги -> проживание/услуга)
 *   устанавливаются автоматически по указанным в CSV ID;
 * - Ошибка в одной строке не прерывает импорт остальных строк - все ошибки
 *   собираются и возвращаются пользователю в {@link ImportResult}.
 *
 * Компонент управляется Spring-контейнером (см. {@code hotel.config.SpringConfig}):
 * зависимость на {@link Hotel} внедряется через поле, помеченное {@link Autowired},
 * а не через конструктор.
 */
@Component
public class CsvImportExportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @Autowired
    private Hotel hotel;

    // ============================= Номера (Room) =============================

    public void exportRooms(String path) {
        List<String> lines = new ArrayList<>();
        lines.add(CsvUtil.joinLine(List.of("id", "price", "capacity", "stars", "status")));
        for (Room room : hotel.getAllRooms(null)) {
            lines.add(CsvUtil.joinLine(List.of(
                    String.valueOf(room.getId()),
                    String.valueOf(room.getPrice()),
                    String.valueOf(room.getCapacity()),
                    String.valueOf(room.getStars()),
                    room.getStatus().name())));
        }
        CsvUtil.writeLines(path, lines);
    }

    public ImportResult importRooms(String path) {
        List<String> lines = CsvUtil.readLines(path);
        ImportResult result = new ImportResult();
        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String raw = lines.get(i);
            if (raw.isBlank()) {
                continue;
            }
            try {
                List<String> f = CsvUtil.splitLine(raw);
                requireColumns(f, 5, "номер комнаты");
                int id = parseInt(f.get(0), "id");
                double price = parseDouble(f.get(1), "price");
                int capacity = parseInt(f.get(2), "capacity");
                int stars = parseInt(f.get(3), "stars");
                RoomStatus status = parseEnum(RoomStatus.class, f.get(4), "status");

                Room room = new Room(id, price, capacity, stars);
                room.setStatus(status);
                boolean created = hotel.upsertRoom(room);
                if (created) result.incAdded(); else result.incUpdated();
            } catch (HotelException e) {
                result.addError(lineNumber, e.getMessage());
            }
        }
        return result;
    }

    // ============================= Услуги (Service) =============================

    public void exportServices(String path) {
        List<String> lines = new ArrayList<>();
        lines.add(CsvUtil.joinLine(List.of("id", "name", "price")));
        for (Service service : hotel.getAllServices()) {
            lines.add(CsvUtil.joinLine(List.of(
                    String.valueOf(service.getId()),
                    service.getName(),
                    String.valueOf(service.getPrice()))));
        }
        CsvUtil.writeLines(path, lines);
    }

    public ImportResult importServices(String path) {
        List<String> lines = CsvUtil.readLines(path);
        ImportResult result = new ImportResult();
        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String raw = lines.get(i);
            if (raw.isBlank()) {
                continue;
            }
            try {
                List<String> f = CsvUtil.splitLine(raw);
                requireColumns(f, 3, "услуга");
                int id = parseInt(f.get(0), "id");
                String name = f.get(1);
                double price = parseDouble(f.get(2), "price");

                Service service = new Service(id, name, price);
                boolean created = hotel.upsertService(service);
                if (created) result.incAdded(); else result.incUpdated();
            } catch (HotelException e) {
                result.addError(lineNumber, e.getMessage());
            }
        }
        return result;
    }

    // ============================= Проживания (Stay) =============================

    public void exportStays(String path) {
        List<String> lines = new ArrayList<>();
        lines.add(CsvUtil.joinLine(List.of("id", "guestName", "roomId", "checkInDate", "plannedCheckoutDate", "actualCheckoutDate")));
        for (Stay stay : hotel.getAllStays()) {
            lines.add(CsvUtil.joinLine(List.of(
                    String.valueOf(stay.getId()),
                    stay.getGuestName(),
                    String.valueOf(stay.getRoomNumber()),
                    stay.getCheckInDate().format(DATE_FORMAT),
                    stay.getPlannedCheckoutDate().format(DATE_FORMAT),
                    stay.getActualCheckoutDate() == null ? "" : stay.getActualCheckoutDate().format(DATE_FORMAT))));
        }
        CsvUtil.writeLines(path, lines);
    }

    public ImportResult importStays(String path) {
        List<String> lines = CsvUtil.readLines(path);
        ImportResult result = new ImportResult();
        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String raw = lines.get(i);
            if (raw.isBlank()) {
                continue;
            }
            try {
                List<String> f = CsvUtil.splitLine(raw);
                requireColumns(f, 6, "проживание");
                int id = parseInt(f.get(0), "id");
                String guestName = f.get(1);
                if (guestName.isBlank()) {
                    throw new ValidationException("Имя гостя не может быть пустым.");
                }
                int roomId = parseInt(f.get(2), "roomId");
                LocalDate checkIn = parseDate(f.get(3), "checkInDate");
                LocalDate plannedCheckout = parseDate(f.get(4), "plannedCheckoutDate");
                LocalDate actualCheckout = f.get(5).isBlank() ? null : parseDate(f.get(5), "actualCheckoutDate");

                Stay stay = new Stay(id, guestName, roomId, checkIn, plannedCheckout);
                stay.setActualCheckoutDate(actualCheckout);
                // upsertStay сама найдёт номер по roomId и установит связь (статус номера)
                boolean created = hotel.upsertStay(stay);
                if (created) result.incAdded(); else result.incUpdated();
            } catch (HotelException e) {
                result.addError(lineNumber, e.getMessage());
            }
        }
        return result;
    }

    // ============================= Использования услуг (ServiceUsage) =============================

    public void exportServiceUsages(String path) {
        List<String> lines = new ArrayList<>();
        lines.add(CsvUtil.joinLine(List.of("id", "stayId", "serviceId", "date")));
        for (Stay stay : hotel.getAllStays()) {
            for (ServiceUsage usage : stay.getServiceUsages()) {
                lines.add(CsvUtil.joinLine(List.of(
                        String.valueOf(usage.getId()),
                        String.valueOf(stay.getId()),
                        String.valueOf(usage.getService().getId()),
                        usage.getDate().format(DATE_FORMAT))));
            }
        }
        CsvUtil.writeLines(path, lines);
    }

    public ImportResult importServiceUsages(String path) {
        List<String> lines = CsvUtil.readLines(path);
        ImportResult result = new ImportResult();
        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String raw = lines.get(i);
            if (raw.isBlank()) {
                continue;
            }
            try {
                List<String> f = CsvUtil.splitLine(raw);
                requireColumns(f, 4, "использование услуги");
                int id = parseInt(f.get(0), "id");
                int stayId = parseInt(f.get(1), "stayId");
                int serviceId = parseInt(f.get(2), "serviceId");
                LocalDate date = parseDate(f.get(3), "date");

                // upsertServiceUsage автоматически найдёт и свяжет Stay и Service по их ID
                boolean created = hotel.upsertServiceUsage(id, stayId, serviceId, date);
                if (created) result.incAdded(); else result.incUpdated();
            } catch (HotelException e) {
                result.addError(lineNumber, e.getMessage());
            }
        }
        return result;
    }

    // ============================= Вспомогательные методы разбора =============================

    private void requireColumns(List<String> fields, int expected, String entityLabel) {
        if (fields.size() != expected) {
            throw new ImportExportException("Неверный формат строки для '" + entityLabel + "': ожидается "
                    + expected + " колонок, найдено " + fields.size() + ".");
        }
    }

    private int parseInt(String raw, String fieldName) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Поле '" + fieldName + "' должно быть целым числом, получено: '" + raw + "'.");
        }
    }

    private double parseDouble(String raw, String fieldName) {
        try {
            return Double.parseDouble(raw.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException("Поле '" + fieldName + "' должно быть числом, получено: '" + raw + "'.");
        }
    }

    private LocalDate parseDate(String raw, String fieldName) {
        try {
            return LocalDate.parse(raw.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Поле '" + fieldName + "' должно быть датой в формате дд.мм.гггг, получено: '" + raw + "'.");
        }
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String raw, String fieldName) {
        try {
            return Enum.valueOf(enumClass, raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Недопустимое значение поля '" + fieldName + "': '" + raw + "'.");
        }
    }
}
