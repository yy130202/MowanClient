package client.command.impl;

import client.command.Command;
import client.feature.Module;
import client.feature.ModuleManager;
import client.utils.ChatUtils;

public class ToggleCommand extends Command {
    public ToggleCommand() {
        super("toggle", "Toggles a module", ".toggle <module>");
    }
    
    @Override
    public void execute(String[] args) {
        if (args.length < 2) {
            ChatUtils.msg(usage);
            return;
        }
        Module m = ModuleManager.getModule(args[1]);
        if (m == null) {
            ChatUtils.msg("Module not found.");
            return;
        }
        m.toggle();
        ChatUtils.msg(m.name + " was " + (m.enable ? "enabled" : "disabled"));
    }
}
