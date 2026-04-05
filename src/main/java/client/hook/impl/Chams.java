package client.hook.impl;

import client.event.impl.EventEntityChamsAfter;
import client.event.impl.EventEntityChamsPre;
import client.hook.HookTemplate;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import org.objectweb.asm.*;

import java.lang.reflect.Method;

public class Chams extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        return EntityRenderDispatcher.class;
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
            if ("m_114384_".equals(name) || "render".equals(name)) {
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
            // 方法头部插入

            mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Thread.class), "currentThread", Type.getMethodDescriptor(Type.getType(Thread.class)), false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Thread.class), "getContextClassLoader", Type.getMethodDescriptor(Type.getType(ClassLoader.class)), false);
            mv.visitLdcInsn(EventEntityChamsPre.class.getName().replace("/", "."));
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

            mv.visitLdcInsn(EventEntityChamsPre.class.getDeclaredMethods()[0].getName());

            mv.visitLdcInsn(0);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

            mv.visitInsn(Opcodes.ACONST_NULL);

            mv.visitLdcInsn(0);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Method.class), "invoke", Type.getMethodDescriptor(Type.getType(Object.class), Type.getType(Object.class), Type.getType(Object[].class)), false);
            mv.visitInsn(Opcodes.POP);


        }

        @Override
        public void visitInsn(int opcode) {
            // 方法尾部（任意一个返回）前插入
            if (opcode == Opcodes.RETURN) {//注意了我们要hook的方法是void的所以指令是RETURN，如果是返回其他类型，请按鼠标中键点一下RETURN


                mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Thread.class), "currentThread", Type.getMethodDescriptor(Type.getType(Thread.class)), false);
                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Thread.class), "getContextClassLoader", Type.getMethodDescriptor(Type.getType(ClassLoader.class)), false);
                mv.visitLdcInsn(EventEntityChamsAfter.class.getName().replace("/", "."));
                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

                mv.visitLdcInsn(EventEntityChamsAfter.class.getDeclaredMethods()[0].getName());

                mv.visitLdcInsn(0);
                mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

                mv.visitInsn(Opcodes.ACONST_NULL);

                mv.visitLdcInsn(0);
                mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Method.class), "invoke", Type.getMethodDescriptor(Type.getType(Object.class), Type.getType(Object.class), Type.getType(Object[].class)), false);
                mv.visitInsn(Opcodes.POP);

            }
            super.visitInsn(opcode);//visitInsn的super()似乎都是在最后调用
        }
    }
}
