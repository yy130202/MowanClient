package client.hook;

import client.hook.impl.*;

import java.util.List;

public class HookManager {
    public static List<HookTemplate> hooks = List.of(
            new Headless(),
            new ScreenShot(),
            new OshiComputer(),
            new OshiBoard(),
            new OshiCPU(),
            new OshiDisk(),
            new OshiNetIF(),
            new Key(),
            new Tick(),
            new Stuck(),
            new Attack(),
            new MoveInput(),
            new PacketSend(),
            new PacketReceive(),
            new Resize(),
            new Chams(),
            new Camera(),
            new Render2D(),
            new Render3D(),
            new FakeBlocking());
    public static boolean restore;

    public static byte[] process(Class<?> captured, byte[] itsData) {
        if (restore) {
            return unhook(captured, itsData);
        } else {
            return hook(captured, itsData);
        }
    }

    public static byte[] hook(Class<?> captured, byte[] itsData) {
        for (HookTemplate hook : hooks) {
            if (captured == hook.getTarget()) {
                return hook.edit(itsData);
            }
        }
        return itsData;
    }

    public static byte[] unhook(Class<?> captured, byte[] itsData) {
        for (HookTemplate hook : hooks) {
            if (captured == hook.getTarget()) {
                return hook.oldData;
            }
        }
        return itsData;
    }
}