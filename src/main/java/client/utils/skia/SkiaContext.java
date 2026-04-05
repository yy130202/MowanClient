package client.utils.skia;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import io.github.humbleui.skija.*;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL33;

public class SkiaContext {

    public static DirectContext context;
    public static BackendRenderTarget renderTarget;
    public static Surface surface;
    public static Canvas canvas;

    static {
        setup();
    }

    public static int lastWidth, lastHeight, lastFramebufferId;

    public static void setup() {
        if (context != null) context.close();
        if (renderTarget != null) renderTarget.close();
        if (surface != null) surface.close();
        if (canvas != null) canvas.close();

        int width = Minecraft.getInstance().getWindow().getWidth();
        int height = Minecraft.getInstance().getWindow().getHeight();
        int framebufferId = Minecraft.getInstance().getMainRenderTarget().frameBufferId;

        context = DirectContext.makeGL();
        renderTarget = BackendRenderTarget.makeGL(width, height, 0, 0, framebufferId, GL11.GL_RGBA8);
        surface = Surface.wrapBackendRenderTarget(context, renderTarget, SurfaceOrigin.BOTTOM_LEFT, ColorType.RGBA_8888, ColorSpace.getSRGB());
        canvas = surface.getCanvas();

        lastWidth = width;
        lastHeight = height;
        lastFramebufferId = framebufferId;
    }

    public static void draw(Runnable drawingLogic) {
        if (Minecraft.getInstance().getWindow().getWidth() != lastWidth
                || Minecraft.getInstance().getWindow().getHeight() != lastHeight
                || Minecraft.getInstance().getMainRenderTarget().frameBufferId != lastFramebufferId) {
            setup();
        }

        RenderSystem.pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, 0);
        RenderSystem.pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, 0);
        RenderSystem.pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, 0);
        RenderSystem.pixelStore(GlConst.GL_UNPACK_ALIGNMENT, 4);
        RenderSystem.clearColor(0f, 0f, 0f, 0f);
        context.resetGLAll();
        drawingLogic.run();
        context.flush();
        BufferUploader.reset();
        GL33.glBindSampler(0, 0);
        RenderSystem.disableBlend();
        GL11.glDisable(GL11.GL_BLEND);
        RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        RenderSystem.blendEquation(GL33.GL_FUNC_ADD);
        GL33.glBlendEquation(GL33.GL_FUNC_ADD);
        RenderSystem.colorMask(true, true, true, true);
        GL11.glColorMask(true, true, true, true);
        RenderSystem.depthMask(true);
        GL11.glDepthMask(true);
        RenderSystem.disableScissor();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL11.glDisable(GL11.GL_STENCIL_TEST);
        RenderSystem.disableDepthTest();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        RenderSystem.disableCull();
    }
}