package mentor1.menu;

import mentor1.service.EquipmentService;
import mentor1.service.UserService;
import mentor1.utils.DisplayReadWriter;

public record MenuContext(
        UserService userService,
        EquipmentService equipmentService,
        DisplayReadWriter displayReadWriter,
        MenuNavigator menuNavigator) {
}