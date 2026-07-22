package hotel.config;

import hotel.factory.ConsoleUIComponentFactory;
import hotel.factory.InputProvider;
import hotel.factory.OutputRenderer;
import hotel.factory.UIComponentFactory;
import hotel.model.Hotel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.io.FileSystemResource;

/**
 * Java-based конфигурация Spring-контейнера - composition root приложения.
 * Заменяет собой ручную сборку объектного графа через {@code reflectkit.di.DIContainer},
 * которая раньше выполнялась в {@code Main.buildContainer()}.
 *
 * <ul>
 *     <li>{@link ComponentScan} находит все классы пакета {@code hotel}, помеченные
 *     Spring-стереотипами ({@code @Component}) - это {@link AppConfig},
 *     {@link hotel.controller.HotelController}, {@link hotel.view.ConsoleView} и
 *     {@link hotel.io.CsvImportExportService}. Каждый такой бин по умолчанию
 *     существует в контексте в единственном экземпляре (singleton scope);</li>
 *     <li>{@link #propertySourcesPlaceholderConfigurer()} подключает файл
 *     {@value AppConfig#DEFAULT_PATH} как источник значений для внедрения
 *     параметров в бины через аннотацию {@code @Value} (используется в
 *     {@link AppConfig});</li>
 *     <li>{@code @Bean}-методы ниже регистрируют объекты, которые нельзя создать
 *     простым сканированием - готовый Singleton-экземпляр {@link Hotel} и
 *     согласованное семейство UI-компонентов, созданное через паттерн
 *     Abstract Factory ({@link UIComponentFactory}).</li>
 * </ul>
 */
@Configuration
@ComponentScan(basePackages = "hotel")
public class SpringConfig {

    /**
     * Настраивает внедрение параметров в бины из конфигурационного файла
     * {@value AppConfig#DEFAULT_PATH} при помощи аннотации {@code @Value}
     * (см. пункт 3 задания). Метод статический - как того требует Spring
     * для бинов типа {@link PropertySourcesPlaceholderConfigurer}, поскольку
     * он должен быть создан и обработан на самой ранней стадии инициализации
     * контекста, до создания обычных бинов.
     */
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
        configurer.setLocation(new FileSystemResource(AppConfig.DEFAULT_PATH));
        configurer.setIgnoreUnresolvablePlaceholders(false);
        return configurer;
    }

    /**
     * Модель (Model в MVC) - единственный экземпляр (паттерн Singleton, см.
     * {@link Hotel#getInstance()}). Регистрируем уже готовый объект как бин,
     * чтобы Spring мог внедрить его (и внедрить в него самого {@link AppConfig})
     * во все зависимые компоненты через {@code @Autowired}.
     */
    @Bean
    public Hotel hotel() {
        return Hotel.getInstance();
    }

    /**
     * Согласованное семейство UI-компонентов создаётся через абстрактную фабрику
     * (паттерн Abstract Factory) - как и раньше, но сама фабрика теперь тоже бин.
     */
    @Bean
    public UIComponentFactory uiComponentFactory() {
        return new ConsoleUIComponentFactory();
    }

    @Bean
    public InputProvider inputProvider(UIComponentFactory uiComponentFactory) {
        return uiComponentFactory.createInputProvider();
    }

    @Bean
    public OutputRenderer outputRenderer(UIComponentFactory uiComponentFactory) {
        return uiComponentFactory.createOutputRenderer();
    }
}
