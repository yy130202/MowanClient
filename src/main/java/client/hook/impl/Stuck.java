package client.hook.impl;

import client.event.impl.EventStuck;
import client.hook.HookTemplate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.*;

import java.lang.reflect.Method;

public class Stuck extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        return Entity.class;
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
            if ("m_7601_".equals(name) || "makeStuckInBlock".equals(name)) {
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

            mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Thread.class), "currentThread", Type.getMethodDescriptor(Type.getType(Thread.class)), false);
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Thread.class), "getContextClassLoader", Type.getMethodDescriptor(Type.getType(ClassLoader.class)), false);
            mv.visitLdcInsn(EventStuck.class.getName().replace('/', '.'));
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

            mv.visitLdcInsn(EventStuck.class.getDeclaredMethods()[0].getName());

            mv.visitLdcInsn(3);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitLdcInsn(Type.getType(Entity.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(1);
            mv.visitLdcInsn(Type.getType(BlockState.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(2);
            mv.visitLdcInsn(Type.getType(Vec3.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

            mv.visitInsn(Opcodes.ACONST_NULL);

            mv.visitLdcInsn(3);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(1);
            mv.visitVarInsn(Opcodes.ALOAD, 1);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(2);
            mv.visitVarInsn(Opcodes.ALOAD, 2);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Method.class), "invoke", Type.getMethodDescriptor(Type.getType(Object.class), Type.getType(Object.class), Type.getType(Object[].class)), false);
            mv.visitTypeInsn(Opcodes.CHECKCAST, Type.getInternalName(Vec3.class));
            mv.visitVarInsn(Opcodes.ASTORE, 2);

        }
    }
}
