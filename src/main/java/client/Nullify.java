package client;

import java.lang.reflect.Field;

public class Nullify {
    public static void makeNull(Object object) {
        for (Field field : object.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                field.set(object, null);
            } catch (Throwable t) {
            }
        }
    }
}