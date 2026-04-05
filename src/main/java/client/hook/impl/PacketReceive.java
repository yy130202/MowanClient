package client.hook.impl;

import client.event.impl.EventPacketReceive;
import client.hook.HookTemplate;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.objectweb.asm.*;

import java.lang.reflect.Method;

public class PacketReceive extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        return Connection.class;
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

            //不要插channelRead0，会双倍事件，插genericsFtw
            if ("m_129517_".equals(name) || "genericsFtw".equals(name)) {//genericsFtw m_129517_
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
            mv.visitLdcInsn(EventPacketReceive.class.getName().replace('/', '.'));
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

            mv.visitLdcInsn(EventPacketReceive.class.getDeclaredMethods()[0].getName());

            mv.visitLdcInsn(1);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitLdcInsn(Type.getType(Packet.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

            mv.visitInsn(Opcodes.ACONST_NULL);

            mv.visitLdcInsn(1);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Method.class), "invoke", Type.getMethodDescriptor(Type.getType(Object.class), Type.getType(Object.class), Type.getType(Object[].class)), false);
            mv.visitTypeInsn(Opcodes.CHECKCAST, Type.getInternalName(Boolean.class));
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Boolean.class), "booleanValue", Type.getMethodDescriptor(Type.BOOLEAN_TYPE), false);

            Label continueLabel = new Label();
            mv.visitJumpInsn(Opcodes.IFEQ, continueLabel);
            mv.visitInsn(Opcodes.RETURN);
            mv.visitLabel(continueLabel);
        }
    }
}
