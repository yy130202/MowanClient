package client.hook.impl;

import client.event.impl.EventCamera;
import client.hook.HookTemplate;
import org.objectweb.asm.*;

import java.lang.reflect.Method;

public class Camera extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        return net.minecraft.client.Camera.class;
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
            if ("m_90572_".equals(name) || "setRotation".equals(name)) {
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
            super.visitCode();

            //我的天哪，这段是最鸡巴复杂的

            mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Thread.class), "currentThread", Type.getMethodDescriptor(Type.getType(Thread.class)), false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Thread.class), "getContextClassLoader", Type.getMethodDescriptor(Type.getType(ClassLoader.class)), false);
            mv.visitLdcInsn(EventCamera.class.getName().replace('/', '.'));
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

            mv.visitLdcInsn(EventCamera.class.getDeclaredMethods()[0].getName());

            mv.visitLdcInsn(2);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitLdcInsn(Type.getType(Float.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(1);
            mv.visitLdcInsn(Type.getType(Float.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

            mv.visitInsn(Opcodes.ACONST_NULL);

            mv.visitLdcInsn(2);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitVarInsn(Opcodes.FLOAD, 1);
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Float.class), "valueOf", Type.getMethodDescriptor(Type.getType(Float.class), Type.FLOAT_TYPE), false);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(1);
            mv.visitVarInsn(Opcodes.FLOAD, 2);
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Float.class), "valueOf", Type.getMethodDescriptor(Type.getType(Float.class), Type.FLOAT_TYPE), false);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Method.class), "invoke", Type.getMethodDescriptor(Type.getType(Object.class), Type.getType(Object.class), Type.getType(Object[].class)), false);
            mv.visitTypeInsn(Opcodes.CHECKCAST, Type.getType(float[].class).getDescriptor()); // [F 表示float[]数组

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitInsn(Opcodes.FALOAD);
            mv.visitVarInsn(Opcodes.FSTORE, 1);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(1);
            mv.visitInsn(Opcodes.FALOAD);
            mv.visitVarInsn(Opcodes.FSTORE, 2);

            mv.visitInsn(Opcodes.POP);
        }
    }
}
