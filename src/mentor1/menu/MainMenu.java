package mentor1.menu;

public final class MainMenu implements Menu {
    private final MenuNavigator menuNavigator;
    private final Menu userMenu;
    private final Menu equipmentMenu;

    public MainMenu(MenuNavigator menuNavigator, Menu userMenu, Menu equipmentMenu) {
        this.menuNavigator = menuNavigator;
        this.userMenu = userMenu;
        this.equipmentMenu = equipmentMenu;
    }

    public void run() {
        menuNavigator.run(this);
    }

    @Override
    public String getInfo() {
        return "\n=== Программа \"Учет техники v1.0\" ===\n";
    }

    @Override
    public String getCommands() {
        return """
                Доступные команды:
                1 - Меню "Пользователи"
                2 - Меню "Техника"
                0 - Выход из программы
                """;
    }

    @Override
    public String execute(String commandNumber) {
        switch (commandNumber) {
            case "1" -> menuNavigator.open(userMenu);
            case "2" -> menuNavigator.open(equipmentMenu);
            case "0" -> {
                return "EXIT";
            }
            default -> {
                return "Команды не существует. Попробуйте еще раз!";
            }
        }
        return "";
    }
}