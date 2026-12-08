package mentor1.menu;

import mentor1.model.Equipment;
import mentor1.model.User;
import mentor1.service.UpdateResult;
import mentor1.utils.Menu;

import java.util.List;
import java.util.Optional;

public final class UserScreen implements Menu {
    private static final String USER_NOT_FOUND_MESSAGE = "Ошибка. Пользователь не найден";
    private static final String PHONE_DUPLICATE_MESSAGE = "Такой телефон уже занят другим пользователем";
    private static final String INVALID_DATA_MESSAGE = "Недопустимые данные";
    private final User user;
    private final MenuContext context;

    public UserScreen(User user, MenuContext context) {
        this.user = user;
        this.context = context;
    }

    private void showUserEquipments() {
        List<Equipment> userEquipments = context.equipmentService().getUserEquipments(user.getId());
        if (userEquipments.isEmpty()) {
            context.displayReadWriter().write(List.of("У пользователя нет техники"));
            return;
        }

        List<String> formatted = userEquipments.stream()
                .map(equipment -> String.format("id = %d, name = %s, serialNumber = %d, user = %s%n",
                        equipment.getId(),
                        equipment.getBrandName(),
                        equipment.getSerialNumber(),
                        equipment.getUser()))
                .toList();
        context.displayReadWriter().write(formatted);
    }

    private void writeUpdateResult(UpdateResult result, String successMessage) {
        String message = switch (result) {
            case SUCCESS -> successMessage;
            case DUPLICATE -> PHONE_DUPLICATE_MESSAGE;
            case NOT_FOUND -> USER_NOT_FOUND_MESSAGE;
            case INVALID_DATA -> INVALID_DATA_MESSAGE;
        };
        context.displayReadWriter().write(List.of(message));
    }

    @Override
    public String getInfo() {
        return "\n=== Меню \"Выбранный пользователь\" ===\nИнформация о пользователе: "
                + String.format("userId = %s, name = %s, phone = %s%n",
                user.getId(), user.getName(), user.getPhone());
    }

    @Override
    public String getCommands() {
        context.displayReadWriter().write(List.of("Закрепленная техника:"));
        showUserEquipments();
        return """
                Доступные команды:
                1 - Закрепить технику
                2 - Открепить технику
                3 - Изменить пользователя
                4 - Удалить пользователя
                9 - Назад
                0 - Выход из программы
                """;
    }

    @Override
    public String execute(String commandNumber) {
        switch (commandNumber) {
            //Закрепить технику
            case "1" -> {
                List<Equipment> freeEquipments = context.equipmentService().getFreeEquipments();
                if (freeEquipments.isEmpty()) {
                    context.displayReadWriter().write(List.of("Нет свободной техники"));
                    return "";
                }

                List<String> formatted = freeEquipments.stream()
                        .map(equipment -> String.format("id = %d, type = %s, name = %s, serialNumber = %d, userId = %s%n",
                                equipment.getId(),
                                equipment.getEquipmentType().getName(),
                                equipment.getBrandName(),
                                equipment.getSerialNumber(),
                                equipment.getUser()))
                        .toList();
                context.displayReadWriter().write(formatted);

                Optional<Integer> equipmentId = context.displayReadWriter()
                        .writeAndReadInt(List.of("Введите id техники:"));

                if (equipmentId.isEmpty()) {
                    return "";
                }

                if (context.equipmentService().assignEquipment(user, equipmentId.get())) {
                    context.displayReadWriter().write(List.of("Техника закреплена"));
                } else {
                    context.displayReadWriter().write(List.of("Ошибка. Техника не найдена"));
                }
            }
            //Открепить технику
            case "2" -> {
                showUserEquipments();
                Optional<Integer> equipmentId = context.displayReadWriter()
                        .writeAndReadInt(List.of("Введите id техники:"));

                if (equipmentId.isEmpty()) {
                    return "";
                }

                if (context.equipmentService().detachEquipment(equipmentId.get())) {
                    context.displayReadWriter().write(List.of("Техника откреплена"));
                } else {
                    context.displayReadWriter().write(List.of("Ошибка. Техника не найдена"));
                }
            }
            //Изменить пользователя
            case "3" -> {
                String choice = context.displayReadWriter()
                        .writeAndRead(List.of(
                                """
                                        Что хотите скорректировать?
                                        1 - Имя
                                        2 - Телефон
                                        """));
                switch (choice) {
                    case "1" -> {
                        String correctName = context.displayReadWriter()
                                .writeAndRead(List.of("Введите корректное имя пользователя:"));
                        if (correctName.isEmpty()) {
                            context.displayReadWriter()
                                    .write(List.of("Недопустимо пустое имя!"));
                            return "";
                        }

                        User candidate = new User(user);
                        candidate.setName(correctName);

                        UpdateResult result = context.userService().updateUser(candidate);
                        if (result == UpdateResult.SUCCESS) {
                            user.setName(correctName);
                        }
                        writeUpdateResult(result, "Имя обновлено");
                    }
                    case "2" -> {
                        String correctPhone = context.displayReadWriter()
                                .writeAndRead(List.of("Введите корректный телефон пользователя:"));
                        if (correctPhone.isEmpty()) {
                            context.displayReadWriter().write(List.of("Недопустим пустой телефон"));
                            return "";
                        }

                        User candidate = new User(user);
                        candidate.setPhone(correctPhone);

                        UpdateResult result = context.userService().updateUser(candidate);
                        if (result == UpdateResult.SUCCESS) {
                            user.setPhone(correctPhone);
                        }
                        writeUpdateResult(result, "Телефон обновлен");
                    }
                    default -> context.displayReadWriter().write(List.of("Команды не существует. Попробуйте еще раз"));
                }
            }
            //Удалить пользователя
            case "4" -> {
                context.displayReadWriter()
                        .write(List.of("Удаляю текущего пользователя...Проверяю есть ли закрепленная техника..."));
                if (context.userService().deleteUserById(user.getId())) {
                    context.displayReadWriter().write(List.of("Пользователь удален. Перехожу в меню пользователей"));
                    return "BACK";
                } else {
                    context.displayReadWriter().write(List.of("Удалить нельзя. За пользователем закреплена техника"));
                }
            }
            //Выход в меню пользователей
            case "9" -> {
                return "BACK";
            }
            //Выход из программы
            case "0" -> {
                return "EXIT";
            }
            default -> context.displayReadWriter()
                    .write(List.of("Команды не существует. Попробуйте еще раз!"));
        }
        return "";
    }
}