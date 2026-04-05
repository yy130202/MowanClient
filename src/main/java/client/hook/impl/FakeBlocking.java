package client.hook.impl;

import client.event.impl.EventRenderHand;
import client.hook.HookTemplate;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.*;

import java.lang.reflect.Method;

public class FakeBlocking extends HookTemplate {
    @Override
    public Class<?> getTarget() {
        return ItemInHandRenderer.class;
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

            if ("m_109371_".equals(name) || "renderArmWithItem".equals(name)) {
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
            mv.visitLdcInsn(EventRenderHand.class.getName().replace('/', '.'));
            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(ClassLoader.class), "loadClass", Type.getMethodDescriptor(Type.getType(Class.class), Type.getType(String.class)), false);

            mv.visitLdcInsn(EventRenderHand.class.getDeclaredMethods()[0].getName());

            mv.visitLdcInsn(6);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Class.class));

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitLdcInsn(Type.getType(PoseStack.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(1);
            mv.visitLdcInsn(Type.getType(MultiBufferSource.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(2);
            mv.visitLdcInsn(Type.getType(InteractionHand.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(3);
            mv.visitLdcInsn(Type.getType(ItemStack.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(4);
            mv.visitLdcInsn(Type.getType(Float.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(5);
            mv.visitLdcInsn(Type.getType(Integer.class));
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitMethodInsn(Opcodes.INVOKEVIRTUAL, Type.getInternalName(Class.class), "getDeclaredMethod", Type.getMethodDescriptor(Type.getType(Method.class), Type.getType(String.class), Type.getType(Class[].class)), false);

            mv.visitInsn(Opcodes.ACONST_NULL);

            mv.visitLdcInsn(6);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, Type.getInternalName(Object.class));

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(0);
            mv.visitVarInsn(Opcodes.ALOAD, 8);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(1);
            mv.visitVarInsn(Opcodes.ALOAD, 9);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(2);
            mv.visitVarInsn(Opcodes.ALOAD, 4);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(3);
            mv.visitVarInsn(Opcodes.ALOAD, 6);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(4);
            mv.visitVarInsn(Opcodes.FLOAD, 5);
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Float.class), "valueOf", Type.getMethodDescriptor(Type.getType(Float.class), Type.FLOAT_TYPE), false);
            mv.visitInsn(Opcodes.AASTORE);

            mv.visitInsn(Opcodes.DUP);
            mv.visitLdcInsn(5);
            mv.visitVarInsn(Opcodes.ILOAD, 10);
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(Integer.class), "valueOf", Type.getMethodDescriptor(Type.getType(Integer.class), Type.INT_TYPE), false);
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
