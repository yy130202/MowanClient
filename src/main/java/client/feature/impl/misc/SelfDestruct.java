package client.feature.impl.misc;

import a.a;
import client.feature.Category;
import client.feature.Module;
import client.feature.ModuleManager;
import client.hook.HookManager;
import client.hook.HookTemplate;
import client.utils.AsyncEntityFilter;

import java.net.URLClassLoader;

public class SelfDestruct extends Module {
    public SelfDestruct() {
        name = "SelfDestruct";
        category = Category.Misc;
    }

    @Override
    public void onEnable() {
        HookManager.restore = true;
        for (Module module : ModuleManager.modules) {
            if (module.enable) module.toggle();
        }
        for (HookTemplate hook : HookManager.hooks) {
            a.RetransformClasses(hook.getTarget());
        }
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if (thread.getContextClassLoader() == SelfDestruct.class.getClassLoader()) {
                thread.setContextClassLoader(SelfDestruct.class.getClassLoader().getParent());
            }
        }
        AsyncEntityFilter.close();
        if (SelfDestruct.class.getClassLoader() instanceof URLClassLoader it) {
            try {
                it.close();
            } catch (Exception e) {
            }
        }
        System.gc();
    }
}