package mentor1.menu;

import mentor1.model.Equipment;
import mentor1.model.EquipmentType;
import mentor1.model.User;
import mentor1.service.UpdateResult;

import java.util.List;
import java.util.Optional;

public final class EquipmentScreen implements Menu {
    private static final String EQUIPMENT_NOT_FOUND_MESSAGE = "Ошибка. Техника не найдена";
    private static final String SERIAL_DUPLICATE_MESSAGE = "Техника с таким серийным номером уже существует";
    private static final String INVALID_DATA_MESSAGE = "Недопустимые данные";
    private final Equipment equipment;
    private final MenuContext context;

    public EquipmentScreen(Equipment equipment, MenuContext context) {
        this.equipment = equipment;
        this.context = context;
    }

    private void writeUpdateResult(UpdateResult result, String successMessage) {
        String message = switch (result) {
            case SUCCESS -> successMessage;
            case NOT_FOUND -> EQUIPMENT_NOT_FOUND_MESSAGE;
            case DUPLICATE -> SERIAL_DUPLICATE_MESSAGE;
            case INVALID_DATA -> INVALID_DATA_MESSAGE;
        };
        context.displayReadWriter().write(List.of(message));
    }

    @Override
    public String getInfo() {
        return "\n=== Меню \"Выбранное оборудование\" ===\nИнформация о технике: " +
                String.format("id = %d, type = %s, name = %s, serialNumber = %d, userId = %s%n",
                        equipment.getId(),
                        equipment.getEquipmentType(),
                        equipment.getBrandName(),
                        equipment.getSerialNumber(),
                        //todo проверить юзера на НПЕ
                        equipment.getUser());
    }

    @Override
    public String getCommands() {
        context.displayReadWriter().write(List.of("Закреплена за пользователем:"));
        if (equipment.getUser() == null) {
            context.displayReadWriter().write(List.of("Техника не закреплена"));
        } else {
            context.displayReadWriter().write(List.of(
                    String.format("userId = %s, name = %s, phone = %s%n",
                            equipment.getUser().getId(),
                            equipment.getUser().getName(),
                            equipment.getUser().getPhone())));
        }
        return """
                Доступные команды:
                1 - Закрепить технику
                2 - Открепить технику
                3 - Изменить технику
                4 - Удалить технику
                9 - Назад
                0 - Выход из программы
                """;
    }

    @Override
    public String execute(String commandNumber) {
        switch (commandNumber) {
            //Закрепить технику
            case "1" -> {
                List<User> usersList = context.userService().getUsersList();
                if (usersList.isEmpty()) {
                    context.displayReadWriter().write(List.of("Список пользователей пуст"));
                    return "";
                }

                List<String> formatted = usersList.stream()
                        .map(user -> String.format("userId = %s, name = %s, phone = %s", user.getId(), user.getName(), user.getPhone()))
                        .toList();
                context.displayReadWriter().write(formatted);

                Optional<Integer> userId = context.displayReadWriter().writeAndReadInt(List.of("Введите id пользователя:"));
                if (userId.isEmpty()) {
                    return "";
                }

                Optional<User> findUserResult = context.userService().findUserById(userId.get());

                if (findUserResult.isEmpty()) {
                    context.displayReadWriter().write(List.of("Пользователя с таким ID не существует"));
                    return "";
                }

                if (context.equipmentService().assignEquipment(findUserResult.get(), equipment.getId())) {
                    equipment.setUser(findUserResult.get());
                    context.displayReadWriter().write(List.of("Техника закреплена"));
                } else {
                    context.displayReadWriter().write(List.of("Не удалось закрепить технику. Техническая ошибка"));
                }
            }
            //Открепить технику
            case "2" -> {
                if (context.equipmentService().detachEquipment(equipment.getId())) {
                    equipment.setUser(null);
                    context.displayReadWriter().write(List.of("Техника откреплена"));
                } else {
                    context.displayReadWriter().write(List.of("Не удалось открепить технику. Техническая ошибка"));
                }
            }
            //Изменить технику
            case "3" -> {
                String choice = context.displayReadWriter()
                        .writeAndRead(List.of(
                                """
                                        Что хотите скорректировать?
                                        1 - Производителя
                                        2 - Серийный номер
                                        3 - Тип устройства
                                        """));
                switch (choice) {
                    //Изменить производителя
                    case "1" -> {
                        String correctBrandName = context.displayReadWriter()
                                .writeAndRead(List.of("Введите корректное наименование производителя:"));
                        if (correctBrandName.isEmpty()) {
                            context.displayReadWriter().write(List.of("Недопустимо пустое имя!"));
                            return "";
                        }

                        Equipment candidate = new Equipment(equipment);
                        candidate.setBrandName(correctBrandName);

                        UpdateResult result = context.equipmentService().updateEquipment(candidate);
                        if (result == UpdateResult.SUCCESS) {
                            equipment.setBrandName(correctBrandName);
                        }
                        writeUpdateResult(result, "Наименование производителя обновлено");
                    }
                    //Изменить серийный номер
                    case "2" -> {
                        Optional<Integer> correctSerialNumber = context.displayReadWriter()
                                .writeAndReadInt(List.of("Введите корректный серийный номер:"));
                        if (correctSerialNumber.isEmpty()) {
                            return "";
                        }

                        Equipment candidate = new Equipment(equipment);
                        candidate.setSerialNumber(correctSerialNumber.get());

                        UpdateResult result = context.equipmentService().updateEquipment(candidate);
                        if (result == UpdateResult.SUCCESS) {
                            equipment.setSerialNumber(correctSerialNumber.get());
                        }
                        writeUpdateResult(result, "Серийный номер обновлен");
                    }
                    //Изменить тип оборудования
                    case "3" -> {
                        context.displayReadWriter().write(List.of("Существующие типы оборудования:"));
                        List<EquipmentType> equipmentTypesList = context.equipmentService().getEquipmentTypesList();
                        context.displayReadWriter().write(equipmentTypesList
                                .stream()
                                .map(equipmentType -> String.format("id = %d, name = %s", equipmentType.getId(), equipmentType.getName()))
                                .toList());

                        Optional<Integer> correctEquipmentTypeId = context.displayReadWriter()
                                .writeAndReadInt(List.of("Выберите корректный тип оборудования (введите ID):"));

                        if (correctEquipmentTypeId.isEmpty()) {
                            return "";
                        }

                        int chosenTypeId = correctEquipmentTypeId.get();
                        Optional<EquipmentType> chosenTypeResult = equipmentTypesList.stream()
                                .filter(equipmentType -> equipmentType.getId() == chosenTypeId)
                                .findFirst();

                        if (chosenTypeResult.isEmpty()) {
                            context.displayReadWriter().write(List.of("Тип оборудования с таким ID не найден"));
                            return "";
                        }

                        Equipment candidate = new Equipment(equipment);
                        candidate.setEquipmentType(chosenTypeResult.get());

                        UpdateResult result = context.equipmentService().updateEquipment(candidate);
                        if (result == UpdateResult.SUCCESS) {
                            equipment.setEquipmentType(chosenTypeResult.get());
                        }
                        writeUpdateResult(result, "Тип оборудования обновлен");
                    }
                    default -> context.displayReadWriter().write(List.of("Команды не существует. Попробуйте еще раз!"));
                }
            }
            //Удалить технику
            case "4" -> {
                context.displayReadWriter()
                        .write(List.of("Удаляю текущую технику...Проверяю закреплена ли она за пользователем..."));
                if (context.equipmentService().deleteEquipmentById(equipment.getId())) {
                    context.displayReadWriter().write(List.of("Техника удалена. Перехожу в меню техники"));
                    return "BACK";
                } else {
                    context.displayReadWriter().write(List.of("Удалить нельзя. Техника закреплена за пользователем"));
                }
            }
            //Выход в меню техники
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
}