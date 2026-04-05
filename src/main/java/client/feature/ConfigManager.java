package client.feature;

import client.ui.web.bean.ConfigData;
import client.ui.web.bean.ModuleData;
import client.ui.web.bean.ValueData;
import client.utils.Keyboard;
import client.value.impl.BoolValue;
import client.value.impl.ModeValue;
import client.value.impl.NumberValue;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.LinkedList;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * @author XY
 * @author 豆包
 * @author 手淫
 */
public class ConfigManager {
    public static Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public static final File configFile = new File("MowanConfig.json");

    public static void saveDefaultConfig() {
        try {
            if (!configFile.exists()) {
                configFile.createNewFile();
            }
            Files.writeString(configFile.toPath(), save(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadDefaultConfig() {
        try {
            if (configFile.exists()) {
                load(Files.readString(configFile.toPath(), StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String save() {

        var config = new ConfigData();
        config.modules = new LinkedList<>();

        for (var module : ModuleManager.modules) {
            var moduleConfig = new ModuleData();
            moduleConfig.name = module.name;
            moduleConfig.enable = module.enable;
            moduleConfig.keyCode = module.keyCode;
            moduleConfig.keyName = Keyboard.get(module.keyCode);
            moduleConfig.values = new LinkedList<>();

            for (var value : ModuleManager.getValues(module)) {
                var valueConfig = new ValueData();
                valueConfig.name = value.name;

                if (value instanceof NumberValue it) {
                    valueConfig.type = "number";
                    valueConfig.numberValue = it.value;
                }
                if (value instanceof ModeValue it) {
                    valueConfig.type = "modes";
                    valueConfig.currentMode = it.value;
                }
                if (value instanceof BoolValue it) {
                    valueConfig.type = "boolean";
                    valueConfig.enable = it.value;
                }

                moduleConfig.values.add(valueConfig);
            }

            config.modules.add(moduleConfig);
        }

        return gson.toJson(config);
    }

    public static void load(String json) {
        var config = gson.fromJson(json, ConfigData.class);

        for (var moduleConfig : config.modules) {
            var module = ModuleManager.getModule(moduleConfig.name);
            if (module == null) continue;

            if (module.enable != moduleConfig.enable) {
                module.toggle();
            }
            if (module.keyCode != moduleConfig.keyCode) {
                module.keyCode = moduleConfig.keyCode;
            }

            for (var valueConfig : moduleConfig.values) {
                var value = ModuleManager.getValue(module, valueConfig.name);
                if (value == null) continue;

                if ("number".equals(valueConfig.type))
                    if (value instanceof NumberValue it) it.setValue(valueConfig.numberValue);
                if ("modes".equals(valueConfig.type))
                    if (value instanceof ModeValue it) it.value = valueConfig.currentMode;
                if ("boolean".equals(valueConfig.type))
                    if (value instanceof BoolValue it) it.value = valueConfig.enable;
            }
        }
    }
}