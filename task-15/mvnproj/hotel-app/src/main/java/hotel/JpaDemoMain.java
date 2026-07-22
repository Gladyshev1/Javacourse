package hotel;

import hotel.config.FlywayMigrationRunner;
import hotel.db.HotelJpaFacade;
import hotel.model.Room;
import hotel.model.Service;
import hotel.model.ServiceUsage;
import hotel.model.Stay;

import java.time.LocalDate;
import java.util.List;

/**
 * Демонстрационная точка входа для проверки JPA/Hibernate-слоя приложения
 * (аналог {@link JdbcDemoMain}, но поверх {@link HotelJpaFacade}) независимо
 * от консольного UI из {@link Main}.
 * <p>
 * Перед запуском:
 *  1) установить и заполнить БД скриптом db/setup_db.sh (или .bat);
 *  2) проверить настройки подключения в src/main/resources/META-INF/persistence.xml
 *     (они совпадают с db.properties, используемым JDBC-слоем);
 *  3) добавить lib/postgresql-*.jar и Hibernate в classpath проекта
 *     (при сборке через Maven/maven-shade-plugin это делается автоматически).
 */
public final class JpaDemoMain {

    private JpaDemoMain() {
    }

    public static void main(String[] args) {
        FlywayMigrationRunner.migrate();

        HotelJpaFacade facade = new HotelJpaFacade();
        try {
            System.out.println("== Все номера (Criteria API) ==");
            List<Room> rooms = facade.rooms().findAll();
            rooms.forEach(System.out::println);

            System.out.println();
            System.out.println("== Свободные номера (Criteria API) ==");
            facade.getFreeRooms().forEach(System.out::println);

            System.out.println();
            System.out.println("== Все услуги (JPQL/HQL) ==");
            List<Service> services = facade.services().findAll();
            services.forEach(System.out::println);

            System.out.println();
            System.out.println("== CRUD: создание нового номера ==");
            Room newRoom = new Room(501, 5000.0, 2, 4);
            facade.rooms().create(newRoom);
            System.out.println("Создан: " + facade.rooms().findById(501).orElseThrow());

            System.out.println();
            System.out.println("== Транзакция: заселение в новый номер ==");
            Stay stay = facade.checkIn(501, "Тестовый Гость (JPA)", LocalDate.now(), LocalDate.now().plusDays(3));
            System.out.println("Заселён: " + stay);
            System.out.println("Статус номера после заселения: "
                    + facade.rooms().findById(501).orElseThrow().getStatus());

            System.out.println();
            System.out.println("== Транзакция: добавление услуги гостю ==");
            if (!services.isEmpty()) {
                ServiceUsage usage = facade.addServiceUsageToGuest(501, services.get(0).getName(), LocalDate.now());
                System.out.println("Добавлено использование услуги: " + usage);
            }

            System.out.println();
            System.out.println("== Проверка автоматической подгрузки связей Hibernate (@OneToMany) ==");
            Stay reloaded = facade.stays().findById(stay.getId()).orElseThrow();
            System.out.println("Проживание #" + reloaded.getId() + ", использований услуг: "
                    + reloaded.getServiceUsages().size());

            System.out.println();
            System.out.println("== Транзакция: выселение ==");
            Stay closedStay = facade.checkOut(501, LocalDate.now().plusDays(1));
            System.out.println("Выселен: " + closedStay);
            System.out.println("Статус номера после выселения: "
                    + facade.rooms().findById(501).orElseThrow().getStatus());

            System.out.println();
            System.out.println("== Очистка тестовых данных ==");
            // Удаление номера 501, пока с ним связаны проживания, запрещено ограничением
            // внешнего ключа fk_stays_room (ON DELETE RESTRICT) - поэтому сначала удаляем
            // проживание (каскадно, средствами Hibernate, удалятся и связанные с ним
            // использования услуг - см. StayEntity.serviceUsages), затем сам номер.
            facade.stays().delete(closedStay.getId());
            facade.rooms().delete(501);
            System.out.println("Тестовые данные по номеру 501 удалены.");
        } finally {
            facade.shutdown();
        }
    }
}
