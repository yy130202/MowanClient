package client.hook.impl;

import client.hook.HookTemplate;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import oshi.hardware.CentralProcessor;

import java.util.UUID;

public class OshiCPU extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        return CentralProcessor.ProcessorIdentifier.class;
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
            if (name.equals("getVendor") || name.equals("getName") || name.equals("getFamily") || name.equals("getModel") || name.equals("getStepping") || name.equals("getProcessorID") || name.equals("getIdentifier")) {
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
