package hotel.model;

import java.io.Serializable;
import java.util.List;

/**
 * Снимок (снапшот) всего изменяемого состояния {@link Hotel}, пригодный для сериализации.
 *
 * Сама модель {@link Hotel} - Singleton с приватным конструктором, поэтому она не
 * сериализуется напрямую: вместо этого её данные "выгружаются" в этот отдельный
 * простой объект-контейнер (Serializable), который и сохраняется/восстанавливается
 * стандартными средствами сериализации Java (ObjectOutputStream/ObjectInputStream).
 */
public class HotelState implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Room> rooms;
    private final List<Service> services;
    private final List<Stay> stayHistory;
    private final int serviceIdSeq;
    private final int stayIdSeq;
    private final int serviceUsageIdSeq;

    public HotelState(List<Room> rooms, List<Service> services, List<Stay> stayHistory,
                       int serviceIdSeq, int stayIdSeq, int serviceUsageIdSeq) {
        this.rooms = rooms;
        this.services = services;
        this.stayHistory = stayHistory;
        this.serviceIdSeq = serviceIdSeq;
        this.stayIdSeq = stayIdSeq;
        this.serviceUsageIdSeq = serviceUsageIdSeq;
    }

    public List<Room> getRooms() {
        return rooms;
    }
    public List<Service> getServices() {
        return services;
    }
    public List<Stay> getStayHistory() {
        return stayHistory;
    }
    public int getServiceIdSeq() {
        return serviceIdSeq;
    }
    public int getStayIdSeq() {
        return stayIdSeq;
    }
    public int getServiceUsageIdSeq() {
        return serviceUsageIdSeq;
    }
}
