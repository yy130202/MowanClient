package client.feature;

import client.value.Value;

import java.util.LinkedList;
import java.util.List;

public class ModuleManager {
    public static List<Module> modules = new LinkedList<>();

    public static List<Module> getModules(Category category) {
        var result = new LinkedList<Module>();
        for (var module : modules) {
            if (module.category.equals(category)) result.add(module);
        }
        return result;
    }

    public static <T extends Module> T getModule(Class<T> want) {
        for (var module : modules) {
            if (want.isInstance(module)) {
                return want.cast(module);
            }
        }
        return null;
    }

    public static Module getModule(String want) {
        for (var module : modules) {
            if (module.name.equals(want)) {
                return module;
            }
        }
        return null;
    }

    public static List<Value<?>> getValues(Module moduleIn) {
        for (var module : modules) {
            if (module == moduleIn) {
                return module.values;
            }
        }
        return List.of();
    }

    public static Value<?> getValue(Module module, String name) {
        for (var value : getValues(module)) {
            if (value.name.equals(name)) return value;
        }
        return null;
    }
}
