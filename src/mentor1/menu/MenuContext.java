package mentor1.menu;

import mentor1.service.EquipmentService;
import mentor1.service.UserService;
import mentor1.utils.DisplayReadWriter;
import mentor1.utils.MenuNavigator;

public record MenuContext(
        UserService userService,
        EquipmentService equipmentService,
        DisplayReadWriter displayReadWriter,
        MenuNavigator menuNavigator) {
}