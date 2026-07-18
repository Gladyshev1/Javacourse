package hotel.view;

/** Пункты главного меню. Enum задаёт закрытый набор допустимых действий. */
public enum MainMenuOption {
    VIEW(1, "Просмотр информации"),
    ACTIONS(2, "Действия"),
    IMPORT_EXPORT(3, "Импорт / экспорт данных (CSV)"),
    EXIT(0, "Выход");

    private final int code;
    private final String title;

    MainMenuOption(int code, String title) {
        this.code = code;
        this.title = title;
    }

    public int getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public static MainMenuOption byCode(int code) {
        for (MainMenuOption option : values()) {
            if (option.code == code) {
                return option;
            }
        }
        return null;
    }
}
