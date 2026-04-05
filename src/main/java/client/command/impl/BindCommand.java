package client.command.impl;

import client.command.Command;
import client.feature.Module;
import client.feature.ModuleManager;
import client.utils.ChatUtils;
import client.utils.Keyboard;

public class BindCommand extends Command {
    public BindCommand() {
        super("bind", "Binds a module to a key", ".bind <module> <key>");
    }
    
    @Override
    public void execute(String[] args) {
        if (args.length < 3) {
            ChatUtils.msg(usage);
            return;
        }
        Module m = ModuleManager.getModule(args[1]);
        if (m == null) {
            ChatUtils.msg("Module not found.");
            return;
        }
        String keyName = args[2].toUpperCase();
        int key = Keyboard.get(keyName);
        if (key == 0 && !keyName.equals("NONE")) {
             ChatUtils.msg("Unknown key: " + keyName);
             return;
        }
        m.keyCode = key;
        ChatUtils.msg("Bound " + m.name + " to " + (key == 0 ? "None" : Keyboard.get(key)));
    }
}
