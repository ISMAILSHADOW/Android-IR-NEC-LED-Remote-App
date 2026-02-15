package shadow.nec.ledcontroller;

import java.util.HashMap;
import java.util.Map;

public final class LedCommands {
    private LedCommands() {}

    public static final int ADDRESS = 0xEF00;

    public static final int BRIGHT_UP = 0x00;
    public static final int BRIGHT_DOWN = 0x01;
    public static final int POWER_OFF = 0x02;
    public static final int POWER_ON = 0x03;

    // Some of the codes are not here because i don't care about them in my app.
    public static final int RED = 0x04;
    public static final int GREEN = 0x05;
    public static final int BLUE = 0x06;
    public static final int WHITE = 0x07;
    public static final int ORANGE = 0x08;
    public static final int PURPLE = 0x0A;
    public static final int YELLOW = 0x0C;
    public static final int CYAN = 0x0D;
    public static final int PINK = 0x0E;

    private static final Map<Integer, Integer> commandMap = new HashMap<>();
    private static boolean mapInitialized = false;

    private static void setupCommandMap() {
        commandMap.put(R.id.btn_red, LedCommands.RED);
        commandMap.put(R.id.btn_green, LedCommands.GREEN);
        commandMap.put(R.id.btn_blue, LedCommands.BLUE);
        commandMap.put(R.id.btn_white, LedCommands.WHITE);
        commandMap.put(R.id.btn_orange, LedCommands.ORANGE);
        commandMap.put(R.id.btn_yellow, LedCommands.YELLOW);
        commandMap.put(R.id.btn_cyan, LedCommands.CYAN);
        commandMap.put(R.id.btn_purple, LedCommands.PURPLE);
        commandMap.put(R.id.btn_pink, LedCommands.PINK);
        commandMap.put(R.id.btn_plus, LedCommands.BRIGHT_UP);
        commandMap.put(R.id.btn_minus, LedCommands.BRIGHT_DOWN);
    }

    public static Map<Integer, Integer> getCommandMap() {
        if (!mapInitialized) {
            setupCommandMap();
            mapInitialized = true;
        }
        return commandMap;
    }
}