package client.hook.impl;

import client.event.impl.EventAfterAttack;
import client.hook.HookTemplate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.*;

import java.lang.reflect.Method;

public class Attack extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        return Player.class;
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
            if ("m_5706_".equals(name) || "attack".equals(name)) {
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
        public void visitInsn(int opcode) {
            if (opcode == Opcodes.RETURN) {//void方法，普通return


                mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Thread.class), "currentThread", Type.getMethodDescriptor(Type.getType(Thread.class)), false);
                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Thread.class), "getContextClassLoader", Type.getMethodDescriptor(Type.getType(ClassLoader.class)), false);
                mv.visitLdcInsn(EventAfterAttack.class.getName().replace('/', '.'));
                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

                mv.visitLdcInsn(EventAfterAttack.class.getDeclaredMethods()[0].getName());

                mv.visitLdcInsn(1);
                mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

                mv.visitInsn(Opcodes.DUP);
                mv.visitLdcInsn(0);
                mv.visitLdcInsn(Type.getType(Entity.class));
                mv.visitInsn(Opcodes.AASTORE);

                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

                mv.visitInsn(Opcodes.ACONST_NULL);

                mv.visitLdcInsn(1);
                mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

                mv.visitInsn(Opcodes.DUP);
                mv.visitLdcInsn(0);
                mv.visitVarInsn(Opcodes.ALOAD, 1);
                mv.visitInsn(Opcodes.AASTORE);

                mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Method.class), "invoke", Type.getMethodDescriptor(Type.getType(Object.class), Type.getType(Object.class), Type.getType(Object[].class)), false);

                mv.visitInsn(Opcodes.POP);
            }

            super.visitInsn(opcode);//注意这个super的位置，若是往前挪，该功能会失效
        }
    }
}
