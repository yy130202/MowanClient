package client.hook.impl;

import client.event.impl.EventSlowdown;
import client.event.impl.EventTick;
import client.hook.HookTemplate;
import net.minecraft.client.player.LocalPlayer;
import org.objectweb.asm.*;

import java.lang.reflect.Method;

public class Tick extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        return LocalPlayer.class;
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
            if ("m_8119_".equals(name) || "tick".equals(name)) {
                return new TickMV(api, mv);
            }
            if ("m_8107_".equals(name) || "aiStep".equals(name)) {
                return new SlowdownMV(api, mv);
            }
            return mv;
        }
    }

    public static class SlowdownMV extends MethodVisitor {
        public SlowdownMV(int api, MethodVisitor methodVisitor) {
            super(api, methodVisitor);
        }

        @Override
        public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {

            if (opcode == Opcodes.INVOKEVIRTUAL) {
                if ("m_6117_".equals(name) || "isUsingItem".equals(name)) {
                    mv.visitInsn(Opcodes.POP);//把this弹出掉

                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Thread.class), "currentThread", Type.getMethodDescriptor(Type.getType(Thread.class)), false);
                    mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Thread.class), "getContextClassLoader", Type.getMethodDescriptor(Type.getType(ClassLoader.class)), false);
                    mv.visitLdcInsn(EventSlowdown.class.getName().replace("/", "."));
                    mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

                    mv.visitLdcInsn(EventSlowdown.class.getDeclaredMethods()[0].getName());

                    mv.visitLdcInsn(1);
                    mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

                    mv.visitInsn(Opcodes.DUP);
                    mv.visitLdcInsn(0);
                    mv.visitLdcInsn(Type.getType(Boolean.class));
                    mv.visitInsn(Opcodes.AASTORE);

                    mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

                    mv.visitInsn(Opcodes.ACONST_NULL);

                    mv.visitLdcInsn(1);
                    mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

                    mv.visitInsn(Opcodes.DUP);
                    mv.visitLdcInsn(0);
                    mv.visitVarInsn(Opcodes.ALOAD, 0);//压回this
                    super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                    mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Boolean.class), "valueOf", Type.getMethodDescriptor(Type.getType(Boolean.class), Type.BOOLEAN_TYPE), false);
                    mv.visitInsn(Opcodes.AASTORE);

                    mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Method.class), "invoke", Type.getMethodDescriptor(Type.getType(Object.class), Type.getType(Object.class), Type.getType(Object[].class)), false);
                    mv.visitTypeInsn(Opcodes.CHECKCAST, Type.getInternalName(Boolean.class));
                    mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Boolean.class), "booleanValue", Type.getMethodDescriptor(Type.BOOLEAN_TYPE), false);

                    return;//避免重复执行super.visitMethodInsn
                }
            }

            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
        }
    }

    public static class TickMV extends MethodVisitor {
        public TickMV(int api, MethodVisitor methodVisitor) {
            super(api, methodVisitor);
        }

        @Override
        public void visitCode() {
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Thread.class), "currentThread", Type.getMethodDescriptor(Type.getType(Thread.class)), false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Thread.class), "getContextClassLoader", Type.getMethodDescriptor(Type.getType(ClassLoader.class)), false);
            mv.visitLdcInsn(EventTick.class.getName().replace("/", "."));
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

            mv.visitLdcInsn(EventTick.class.getDeclaredMethods()[0].getName());

            mv.visitLdcInsn(0);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

            mv.visitInsn(Opcodes.ACONST_NULL);

            mv.visitLdcInsn(0);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Method.class), "invoke", Type.getMethodDescriptor(Type.getType(Object.class), Type.getType(Object.class), Type.getType(Object[].class)), false);
            mv.visitInsn(Opcodes.POP);

            super.visitCode();
        }
    }
}
