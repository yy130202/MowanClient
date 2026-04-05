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

public class LoadConfig extends Module {

    public LoadConfig() {
        name = "LoadConfig";
        category = Category.Misc;
    }

    @Override
    public void onEnable() {
        toggle();//务必
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.showOpenDialog(null);
            ConfigManager.load(Files.readString(fileChooser.getSelectedFile().toPath(), StandardCharsets.UTF_8));
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(null, StackTraceGrabber.grab(t));
        }
    }
}