package a;

import client.feature.ConfigManager;
import client.feature.ModuleManager;
import client.feature.Modules;
import client.hook.HookManager;
import client.hook.HookTemplate;
import client.utils.AsyncEntityFilter;
import client.utils.StackTraceGrabber;
import net.minecraft.client.Minecraft;

import javax.swing.*;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;
import java.math.BigInteger;
import java.util.Comparator;

/**
 * @author 手淫
 */
public class Auth {

    public static BigInteger pub = new BigInteger("126676990099957358115606619719899331907633258408407530498702174790164175164679374745651151759439900924221588823085173929861058821085084146621378430553123205704837945136914358859947679424052271791168943045694382513171791544898902489517842655437291663023746116515149712803345476967927896619822978348007041925793");
    public static BigInteger mod = new BigInteger("10437476153882248472124928230734748827085565398375982128258614710711350239748577476063802105552909463141957071214320159803268048573338033356104638699126872784252734535278065037515888714265499375449412584103092694948700242065498151182595906619036063646765186397153031079206645384422081232047187260686497934584887176252585876802458696550971392949457235748810097814550270979994254978438454073498003214762540892253645058098369368016764088982405509178016563862926800085469113950446237869746933852445683035369787058527974088189577795709603847347643779449574388023758410706402188372413386845376788593928255104093430245267553");

    public static BigInteger mask32 = BigInteger.valueOf(0xFFFFFFFFL);

    public static int nonce;
    public static int deviceID;
    public static BigInteger response;
    public static BigInteger decryptedResponse;
    public static int responseNonce;
    public static int responseDeviceID;

    public static String clientName = "Edge";
    public static int clientVersion = 260101;
    public static long startTime = System.currentTimeMillis();

    public static BigInteger pack(int a, int b) {
        BigInteger bigA = BigInteger.valueOf(a).and(mask32);
        BigInteger bigB = BigInteger.valueOf(b).and(mask32);
        return bigA.shiftLeft(0).or(bigB.shiftLeft(32));
    }

    public static int[] unpack(BigInteger packed) {
        int a = packed.shiftRight(0).and(mask32).intValue();
        int b = packed.shiftRight(32).and(mask32).intValue();
        return new int[]{a, b};
    }

    public static void auth(long eax, long ebx, long ecx, long edx, long rdtsc1, long rdtsc2) {
        System.setProperty("file.encoding", "UTF-8");

        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (Exception e) {
        }

        Minecraft mc = Minecraft.getInstance();

        // Anti-debug and Auth removed


        ModuleManager.modules.addAll(Modules.modules());
        ModuleManager.modules.sort(Comparator.comparing(module -> module.name));

        ConfigManager.loadDefaultConfig();
        Runtime.getRuntime().addShutdownHook(new Thread(ConfigManager::saveDefaultConfig));

        Thread.currentThread().setContextClassLoader(a.class.getClassLoader());

        try {
            for (HookTemplate hook : HookManager.hooks) {
                if (a.RetransformClasses(hook.getTarget()) != 0) {
                    JOptionPane.showMessageDialog(null, hook.getTarget().getName());
                }
            }
            a.FreeLibrary();
        } catch (Throwable t) {
            JOptionPane.showMessageDialog(null, StackTraceGrabber.grab(t));
        }

        AsyncEntityFilter.setup();
    }
}