package client.feature.impl.render;

import client.event.impl.EventTick;
import client.feature.Category;
import client.feature.Module;
import client.feature.ModuleManager;

public class Chinese extends Module {

    public Chinese() {
        name = "Chinese";
        category = Category.Render;
    }

    @Override
    public void onEnable() {
        for (Category category : Category.values()) {
            switch (category) {
                case Misc: category.displayName = "杂项"; break;
                case Inventory: category.displayName = "背包类"; break;
                case Combat: category.displayName = "攻击类"; break;
                case Movement: category.displayName = "移动类"; break;
                case Player: category.displayName = "玩家类"; break;
                case Render: category.displayName = "渲染类"; break;
            }
        }

        for (Module module : ModuleManager.modules) {
            String cnName = getChineseName(module.name);
            if (cnName != null) {
                module.displayName = cnName;
            }
        }
    }

    @Override
    public void onDisable() {
        for (Category category : Category.values()) {
            category.displayName = category.name().substring(0, 1).toUpperCase() + category.name().substring(1);
        }

        for (Module module : ModuleManager.modules) {
            module.displayName = module.name;
        }
    }
    
    private String getChineseName(String original) {
        switch (original) {
            case "AutoTool": return "自动工具";
            case "AntiAFK": return "反挂机检测";
            case "AutoWaterBucket": return "自动水桶";
            case "MidClickPearl": return "中键珍珠";
            case "Eagle": return "蹲起搭路";
            case "FastInvClick": return "快速背包点击";
            case "Sprint": return "强制疾跑";
            case "AutoThrow": return "自动投掷";
            case "AutoSoup": return "自动喝汤";
            case "AutoHead": return "自动吃金头";
            case "UltraAutoFishing": return "自动钓鱼";
            case "JumpReset": return "跳跃重置";
            case "AimAssist": return "自瞄";
            case "AutoClicker": return "连点器";
            case "AutoWeapon": return "自动武器";
            case "KeepRange": return "自动控距";
            case "KillAura": return "杀戮光环";
            case "Scaffold": return "自动搭路";
            case "TriggerBot": return "自动攻击";

            case "Elytra": return "鞘翅飞行";
            case "InvMove": return "背包移动";
            case "FakeLag": return "假延迟";
            case "KillEffect": return "击杀慢放";
            case "Noxz": return "反击退";
            case "FireballFly": return "火球飞行";
            case "FastPlace": return "快速放置";
            case "Blink": return "瞬移";
            case "BedBreaker": return "自动挖床";
            case "BackTrack": return "回溯";
            case "AttackReduce": return "攻击减少击退";
            case "ColorBlindParty": return "无发包（色盲派对使用）";
            case "KeepSprint": return "保持疾跑";
            case "GrimVelocity": return "Grim反击退";
            case "GhostHand": return "鬼手";
            case "NoWeb": return "无蜘蛛网";
            case "NoSlow": return "吃东西无减速";
            case "Reach": return "距离";

            case "AutoTotem": return "自动图腾";
            case "AutoArmor": return "自动穿甲";
            case "ChestStealer": return "自动偷箱";
            case "InvManager": return "背包整理";
            case "QuickHotbar": return "快捷栏";

            case "Info": return "提示信息";
            case "Chinese": return "汉化";
            case "FreeCam": return "灵魂出窍";
            case "FreeLook": return "自由视角";
            case "PotionEffectHUD": return "药水效果显示";
            case "ChestESP": return "箱子透视";
            case "ESP": return "方框透视";
            case "RPGNameTags": return "名字标签";
            case "FakeAutoBlock": return "假防砍";
            case "ClickGUI": return "拉参界面";
            case "Chams": return "透视";
            case "GlowESP": return "发光透视";
            case "FullBright": return "夜视";
            case "HUD": return "界面";

            case "CommandSystem": return "命令系统";
            case "KeyManager": return "按键管理";
            case "IQBoost": return "降智光环";
            case "SelfDestruct": return "自我销毁";
            case "TrueHealth": return "真实血量";
            case "Teams": return "队伍";
            case "ClickManager": return "点击管理";
            case "CameraManager": return "相机管理";
            case "SaveConfig": return "保存配置";
            case "BypassScreenShot": return "绕过截图";
            case "MidClickFriend": return "中键添加好友";
            case "BypassClientInfoUpdater": return "绕过信息更新";
            case "LoadConfig": return "加载配置";
            case "AntiBot": return "反机器人";
            case "CombatManager": return "战斗管理";
            case "TargetManager": return "目标管理";
            
            default: return null;
        }
    }
}
