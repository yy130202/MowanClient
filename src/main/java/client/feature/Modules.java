package client.feature;

import client.feature.impl.hud.*;
import client.feature.impl.inventory.*;
import client.feature.impl.misc.*;
import client.feature.impl.combat.*;
import client.feature.impl.render.*;
import client.feature.impl.player.*;
import client.feature.impl.movement.*;
import client.utils.StackTraceGrabber;

import javax.swing.*;
import java.util.List;

public class Modules {
    public static List<Module> modules() {
        try {
            return List.of(
                    new AutoArmor(),
                    new ChestStealer(),
                    new InvManager(),
                    new QuickHotbar(),

                    new AntiBot(),
                    new BypassClientInfoUpdater(),
                    new BypassScreenShot(),
                    new CameraManager(),
                    new ClickManager(),
                    new CommandSystem(),
                    new CombatManager(),
                    new IQBoost(),
                    new KeyManager(),
                    new LoadConfig(),
                    new MidClickFriend(),
                    new SaveConfig(),
                    new SelfDestruct(),
                    new TargetManager(), 
                    new Teams(),
                    new TrueHealth(),

                    new Velocity(),
                    new BackTrack(),
                    new BedBreaker(),
                    new Blink(),
                    new BulletTime(),
                    new FakeLag(),
                    new FastPlace(),
                    new FireballFly(),
                    new GhostHand(),
                    new InvMove(),
                    new KeepSprint(),
                    new NoPacketInbound(),
                    new NoSlow(),
                    new NoWeb(),
                    new Reach(),
                    new AutoCobweb(),
                    new Chams(),
                    new ChestESP(),
                    new ESP(),
                    new FakeAutoBlock(),
                    new FreeCam(),
                    new FreeLook(),
                    new Chinese(),
                    new Info(),
                    new FullBright(),
                    new GlowESP(),
                    new InternalHUD(),
                    new InternalMenu(),
                    new ModernHUD(),
                    new InternalNameTags(),
                    new PotionEffectHUD(),

                    new AimAssist(),
                    new AntiAFK(),
                    new AutoClicker(),
                    new AutoFishing(),
                    new AutoHead(),
                    new AutoSoup(),
                    new AutoThrow(),
                    new AutoTool(),
                    new AutoWaterBucket(),
                    new AutoWeapon(),
                    new Eagle(),
                    new FastInvClick(),
                    new JumpReset(),
                    new KeepRange(),
                    new KillAura(),
                    new MidClickPearl(),
                    new Scaffold(),
                    new Sprint(),
                    new TriggerBot()
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, StackTraceGrabber.grab(e));
        }
        return List.of();
    }
}
