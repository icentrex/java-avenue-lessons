package mentor1.menu;

public interface Menu {
    String getInfo();

    String getCommands();

    String execute(String commandNumber);
}
