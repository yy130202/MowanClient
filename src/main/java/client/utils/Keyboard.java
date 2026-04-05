package client.utils;

import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

//com.mojang.blaze3d.platform.InputConstants
public class Keyboard {

    public static Map<String, Integer> keyCode = new HashMap<>();
    public static Map<Integer, String> keyName = new HashMap<>();

    static {
        try {
            for (Field field : GLFW.class.getFields()) {
                if (field.getName().startsWith("GLFW_KEY_")) {
                    String name = field.getName().substring("GLFW_KEY_".length());
                    int key = field.getInt(null);
                    keyCode.put(name, key);
                    keyName.put(key, name);
                }
            }
        } catch (Exception e) {
        }
    }

    public static String get(int keyCode) {
        String result = keyName.get(keyCode);
        if (result == null) {
            return "None";
        }
        return result;
    }

    public static int get(String keyName) {
        Integer result = Keyboard.keyCode.get(keyName);
        if (result == null) {
            return 0;
        }
        return result;
    }

}
