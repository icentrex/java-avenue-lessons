package mentor1;

import mentor1.menu.MenuNavigator;
import mentor1.menu.MenuContext;
import mentor1.menu.Menu;
import mentor1.menu.UserMenu;
import mentor1.menu.EquipmentMenu;
import mentor1.menu.MainMenu;
import mentor1.repository.EquipmentRepository;
import mentor1.repository.EquipmentRepositoryInMemory;
import mentor1.repository.EquipmentTypeRepository;
import mentor1.repository.EquipmentTypeRepositoryInMemory;
import mentor1.repository.UserRepository;
import mentor1.repository.UserRepositoryInMemory;
import mentor1.service.EquipmentService;
import mentor1.service.UserService;
import mentor1.utils.DisplayReadWriter;
import mentor1.utils.DisplayReadWriterImpl;

public class Main {
    public static void main(String[] args) {
        DisplayReadWriter displayReadWriter = new DisplayReadWriterImpl();
        MenuNavigator menuNavigator = new MenuNavigator(displayReadWriter);

        UserRepository userRepository = new UserRepositoryInMemory();
        EquipmentTypeRepository equipmentTypeRepository = new EquipmentTypeRepositoryInMemory();
        EquipmentRepository equipmentRepository = new EquipmentRepositoryInMemory();

        EquipmentService equipmentService = new EquipmentService(equipmentRepository, equipmentTypeRepository);
        UserService userService = new UserService(userRepository, equipmentService);

        MenuContext context = new MenuContext(userService, equipmentService, displayReadWriter, menuNavigator);

        Menu userMenu = new UserMenu(context);
        Menu equipmentMenu = new EquipmentMenu(context);
        Menu mainMenu = new MainMenu(menuNavigator, userMenu, equipmentMenu);

        menuNavigator.run(mainMenu);
    }
}