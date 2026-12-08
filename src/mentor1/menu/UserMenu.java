package mentor1.menu;

import mentor1.model.User;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class UserMenu implements Menu {
    private final MenuContext context;

    public UserMenu(MenuContext context) {
        this.context = context;
    }

    private void showUsersList() {
        List<User> usersList = context.userService().getUsersList();
        if (usersList.isEmpty()) {
            context.displayReadWriter().write(List.of("Список пользователей пустой"));
            return;
        }

        List<String> formatted = usersList.stream()
                .map(user -> String.format("userId = %s, name = %s, phone = %s",
                        user.getId(),
                        user.getName(),
                        user.getPhone()))
                .toList();
        context.displayReadWriter().write(formatted);
    }

    @Override
    public String getInfo() {
        return "\n=== Меню \"Пользователи\" ===";
    }

    @Override
    public String getCommands() {
        showUsersList();
        if (context.userService().getUsersList().isEmpty()) {
            return """
                    Доступные команды:
                    1 - Создать пользователя
                    9 - Назад
                    0 - Выход из программы
                    """;
        } else {
            return """
                    Доступные команды:
                    1 - Создать пользователя
                    2 - Выбрать пользователя
                    9 - Назад
                    0 - Выход из программы
                    """;
        }
    }

    @Override
    public String execute(String commandNumber) {
        switch (commandNumber) {
            //Создать пользователя
            case "1" -> {
                String name = context.displayReadWriter()
                        .writeAndRead(List.of("Введите имя пользователя:"));
                String phone = context.displayReadWriter()
                        .writeAndRead(List.of("Введите телефон пользователя:"));

                Optional<User> createUserResult = context.userService().createUser(name, phone);
                if (createUserResult.isEmpty()) {
                    context.displayReadWriter().write(List.of("Пользователь с таким телефоном уже существует!"));
                    return "";
                }

                context.menuNavigator().open(new UserScreen(createUserResult.get(), context));
                context.displayReadWriter().write(List.of("Пользователь создан и выбран."));
            }
            //Выбрать пользователя
            case "2" -> {
                showUsersList();
                Optional<Integer> userId = context.displayReadWriter().writeAndReadInt(List.of("Введите id пользователя:"));
                if (userId.isEmpty()) {
                    return "";
                }
                Optional<User> findUserResult = context.userService().findUserById(userId.get());

                if (findUserResult.isEmpty()) {
                    context.displayReadWriter().write(List.of("Пользователя с таким ID не существует"));
                    return "";
                }
                context.menuNavigator().open(new UserScreen(findUserResult.get(), context));
            }
            //Выход в меню пользователей
            case "9" -> {
                return "BACK";
            }
            //Выход из программы
            case "0" -> {
                return "EXIT";
            }
            default -> context.displayReadWriter().write(List.of("Команды не существует. Попробуйте еще раз!"));
        }
        return "";
    }

    @Override
    public String toString() {
        return "UserMenu{" +
                "context=" + context +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserMenu userMenu = (UserMenu) o;
        return Objects.equals(context, userMenu.context);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(context);
    }
}