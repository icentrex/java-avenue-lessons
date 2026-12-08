package mentor1.menu;

import mentor1.model.Equipment;
import mentor1.model.EquipmentType;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class EquipmentMenu implements Menu {
    private final MenuContext context;

    public EquipmentMenu(MenuContext context) {
        this.context = context;
    }

    public void showEquipmentsList() {
        List<Equipment> catalog = context.equipmentService().getEquipmentsList();

        if (catalog.isEmpty()) {
            context.displayReadWriter().write(List.of("Список техники пустой"));
            return;
        }

        List<String> formatted = catalog.stream()
                .map(equipment -> String.format("id = %d, type= %s, name = %s, serialNumber = %d, user = %s%n",
                        equipment.getId(),
                        equipment.getEquipmentType(),
                        equipment.getBrandName(),
                        equipment.getSerialNumber(),
                        equipment.getUser()))
                .toList();
        context.displayReadWriter().write(formatted);
    }

    @Override
    public String getInfo() {
        return "\n=== Меню \"Техника\" ===";
    }

    @Override
    public String getCommands() {
        if (context.equipmentService().getEquipmentsList().isEmpty()) {
            return """
                    Доступные команды:
                    1 - Добавить технику
                    9 - Назад
                    0 - Выход из программы
                    """;
        } else {
            return """
                    Доступные команды:
                    1 - Добавить технику
                    2 - Выбрать технику
                    9 - Назад
                    0 - Выход из программы
                    """;
        }
    }

    @Override
    public String execute(String commandNumber) {
        switch (commandNumber) {
            //Добавить технику
            case "1" -> {
                context.displayReadWriter().write(List.of("Существующие типы оборудования:"));
                List<EquipmentType> equipmentTypesList = context.equipmentService().getEquipmentTypesList();
                context.displayReadWriter().write(equipmentTypesList
                        .stream()
                        .map(equipmentType -> String.format("id = %d, name = %s", equipmentType.getId(), equipmentType.getName()))
                        .toList());

                Optional<Integer> typeId = context.displayReadWriter()
                        .writeAndReadInt(List.of("Выберите тип оборудования (введите ID):"));

                if (typeId.isEmpty()) {
                    return "";
                }

                int chosenTypeId = typeId.get();
                Optional<EquipmentType> chosenTypeResult = equipmentTypesList.stream()
                        .filter(equipmentType -> equipmentType.getId() == chosenTypeId)
                        .findFirst();

                if (chosenTypeResult.isEmpty()) {
                    context.displayReadWriter().write(List.of("Тип оборудования с таким ID не найден"));
                    return "";
                }

                String brandName = context.displayReadWriter().writeAndRead(List.of("Введите производителя:"));
                Optional<Integer> serialNumber = context.displayReadWriter().
                        writeAndReadInt(List.of("Введите серийный номер:"));

                if (serialNumber.isEmpty()) {
                    return "";
                }

                Optional<Equipment> createEquipmentResult = context.equipmentService().createEquipment(
                        chosenTypeResult.get(),
                        brandName,
                        serialNumber.get());

                if (createEquipmentResult.isEmpty()) {
                    context.displayReadWriter().write(List.of("Техника с таким серийным номером уже существует!"));
                    return "";
                }

                context.menuNavigator().open(new EquipmentScreen(createEquipmentResult.get(), context));
                context.displayReadWriter().write(List.of("Техника добавлена и выбрана!"));
            }
            //Выбрать технику
            case "2" -> {
                showEquipmentsList();
                Optional<Integer> equipmentId = context.displayReadWriter().writeAndReadInt(List.of("Введите id оборудования:"));
                if (equipmentId.isEmpty()) {
                    return "";
                }

                Optional<Equipment> findEquipmentResult = context.equipmentService().findEquipmentById(equipmentId.get());

                if (findEquipmentResult.isEmpty()) {
                    context.displayReadWriter().write(List.of("Техника с таким ID не существует"));
                    return "";
                }
                context.menuNavigator().open(new EquipmentScreen(findEquipmentResult.get(), context));
            }
            case "9" -> {
                return "BACK";
            }
            case "0" -> {
                return "EXIT";
            }
            default -> context.displayReadWriter().write(List.of("Команды не существует. Попробуйте еще раз!"));
        }
        return "";
    }

    @Override
    public String toString() {
        return "EquipmentMenu{" +
                "context=" + context +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        EquipmentMenu that = (EquipmentMenu) o;
        return Objects.equals(context, that.context);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(context);
    }
}
