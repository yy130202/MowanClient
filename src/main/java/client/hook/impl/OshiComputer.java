package client.hook.impl;

import client.hook.HookTemplate;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.UUID;

public class OshiComputer extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        try {
            return Class.forName("oshi.hardware.platform.windows.WindowsComputerSystem");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ClassVisitor createVisitor(ClassWriter writer) {
        return new CV(Opcodes.ASM9, writer);
    }

    public static class CV extends ClassVisitor {
        public CV(int api, ClassVisitor classVisitor) {
            super(api, classVisitor);
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
            if (name.equals("getManufacturer") || name.equals("getModel") || name.equals("getSerialNumber") || name.equals("getHardwareUUID")) {
                return new MV(api, mv);
            }
            return mv;
        }
    }

    public static class MV extends MethodVisitor {
        public MV(int api, MethodVisitor methodVisitor) {
            super(api, methodVisitor);
        }

        @Override
        public void visitCode() {
            mv.visitLdcInsn(UUID.randomUUID().toString().replace("-", ""));
            mv.visitInsn(Opcodes.ARETURN);
            mv.visitEnd();
        }
    }
}
