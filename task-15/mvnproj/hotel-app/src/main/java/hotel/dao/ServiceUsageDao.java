package hotel.dao;

import hotel.model.ServiceUsage;

import java.util.List;

/**
 * DAO для сущности {@link ServiceUsage}. Идентификатор - id (Integer).
 * <p>
 * В объектной модели {@link ServiceUsage} не хранит ссылку на проживание
 * (она выражена обратной связью {@code Stay.serviceUsages}), поэтому
 * идентификатор проживания, к которому относится использование услуги,
 * передаётся отдельным параметром в {@link #createForStay(ServiceUsage, int)} -
 * это не нарушает объектно-ориентированный подход (метод по-прежнему
 * принимает и возвращает объект), а лишь явно указывает на связь,
 * которой нет в самой сущности.
 */
public interface ServiceUsageDao extends GenericDao<ServiceUsage, Integer> {

    /** Сохраняет новое использование услуги в рамках указанного проживания. */
    ServiceUsage createForStay(ServiceUsage usage, int stayId);

    /** Возвращает все использования услуг, относящиеся к указанному проживанию. */
    List<ServiceUsage> findByStayId(int stayId);
}
