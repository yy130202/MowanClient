package a;

import a.Auth;
import client.feature.ModuleManager;
import client.feature.Modules;
import client.hook.HookManager;
import client.hook.HookTemplate;
import client.utils.AltManager;
import client.utils.AsyncEntityFilter;
import client.utils.StackTraceGrabber;
import net.minecraftforge.fml.common.Mod;

import javax.swing.*;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;

@Mod("mod")
public class a {

    static {
        try (var dll = a.class.getClassLoader().getResourceAsStream("redefine.dll")) {
            if (dll != null) {
                var currentPath = Paths.get("").toAbsolutePath();
                var dllPath = currentPath.resolve("redefine.dll");

                Files.write(dllPath, dll.readAllBytes());
                System.load(dllPath.toString());
            }
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(null, StackTraceGrabber.grab(t));
        }
    }

    public a() {//idea debug entry
        new Thread(() -> {
            System.setProperty("java.awt.headless", "false");
            System.setProperty("file.encoding", "UTF-8");
            AltManager.login();

            try {
                Thread.sleep(5000);
            } catch (Throwable t) {
            }

            try {
                UIManager.setLookAndFeel(new NimbusLookAndFeel());
            } catch (Throwable t) {
            }

            ModuleManager.modules.addAll(Modules.modules());
            ModuleManager.modules.sort(Comparator.comparing(module -> module.name));

            try {
                {
                    JFileChooser fileChooser = new JFileChooser();
                    fileChooser.showOpenDialog(null);
                    System.load(fileChooser.getSelectedFile().getPath());
                }
                for (HookTemplate hook : HookManager.hooks) {
                    if (a.RetransformClasses(hook.getTarget()) != 0) {
                        JOptionPane.showMessageDialog(null, hook.getTarget().getName());
                    }
                }
            } catch (Throwable t) {
                JOptionPane.showMessageDialog(null, StackTraceGrabber.grab(t));
            }

            AsyncEntityFilter.setup();

        }).start();
    }

    public a(long eax, long ebx, long ecx, long edx, long rdtsc1, long rdtsc2) {//inject entry
        try {//leak exception to jni will hide exception info and crash jvm
            Auth.auth(eax, ebx, ecx, edx, rdtsc1, rdtsc2);
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(null, StackTraceGrabber.grab(t));
        }
    }

    public static byte[] ClassFileLoadHook(Class<?> captured, byte[] itsData) {
        try {//leak exception to jni will hide exception info and crash jvm
            return HookManager.process(captured, itsData);
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(null, StackTraceGrabber.grab(t));
        }
        return itsData;
    }

    public static native Class<?> DefineClass(ClassLoader classLoader, byte[] classData);

    public static native int RedefineClasses(Class<?> cls, byte[] classData);

    public static native int RetransformClasses(Class<?> cls);

    public static native void FreeLibrary();
}