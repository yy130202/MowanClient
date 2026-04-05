package client.feature.impl.misc;

import client.feature.Category;
import client.feature.Module;
import client.event.impl.EventPacketSend;
import client.command.Command;
import client.command.impl.*;
import client.utils.ChatUtils;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import java.util.ArrayList;
import java.util.List;

public class CommandSystem extends Module {
    public List<Command> commands = new ArrayList<>();
    
    public CommandSystem() {
        name = "CommandSystem";
        category = Category.Misc;
        commands.add(new ToggleCommand());
        commands.add(new BindCommand());
        enable = true; // Always on
    }
    
    @Override
    public void onPacketSend(EventPacketSend event) {
        if (event.packet instanceof ServerboundChatPacket packet) {
            String message = packet.message();
            if (message.startsWith(".")) {
                event.cancel = true;
                String[] args = message.substring(1).split(" ");
                if (args.length > 0) {
                    for (Command c : commands) {
                        if (c.name.equalsIgnoreCase(args[0])) {
                            c.execute(args);
                            return;
                        }
                    }
                    ChatUtils.msg("Unknown command.");
                }
            }
        }
    }
}
