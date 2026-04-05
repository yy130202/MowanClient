package client.feature.impl.misc;

import client.feature.Category;
import client.feature.ConfigManager;
import client.feature.Module;
import client.utils.StackTraceGrabber;

import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SaveConfig extends Module {

    public SaveConfig() {
        name = "SaveConfig";
        category = Category.Misc;
    }

    @Override
    public void onEnable() {
        toggle();//务必
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.showSaveDialog(null);
            Files.writeString(fileChooser.getSelectedFile().toPath(), ConfigManager.save(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(null, StackTraceGrabber.grab(t));
        }
    }
}