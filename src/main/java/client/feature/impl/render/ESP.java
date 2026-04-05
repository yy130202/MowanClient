package client.feature.impl.render;

import client.event.impl.EventRender3D;
import client.feature.Category;
import client.feature.Module;
import client.utils.AsyncEntityFilter;
import client.utils.RotationUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class ESP extends Module {

    public ESP() {
        name = "ESP";
        category = Category.Render;
    }

    public static void renderAABB(PoseStack poseStack, AABB aabb, int color) {
        Minecraft mc = Minecraft.getInstance();

        Vec3 cameraPos = mc.gameRenderer.getMainCamera().getPosition();
        aabb = aabb.move(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        drawAABBBox(poseStack, aabb, color);
    }

    public static void renderEntityAABB(PoseStack poseStack, Entity entity) {
        renderAABB(poseStack, RotationUtils.smoothedEntityAABB(entity), getColor(entity));
    }

    //by 氯雷他定
    public static void addQuad(Matrix4f matrix, BufferBuilder buffer, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int color) {
        buffer.vertex(matrix, x1, y1, z1).color(color).endVertex();
        buffer.vertex(matrix, x2, y2, z2).color(color).endVertex();
        buffer.vertex(matrix, x3, y3, z3).color(color).endVertex();
        buffer.vertex(matrix, x4, y4, z4).color(color).endVertex();
    }

    //by 氯雷他定
    public static void drawAABBBox(PoseStack poseStack, AABB aabb, int color) {
        RenderSystem.enableBlend();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f matrix = poseStack.last().pose();

        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        var minX = (float) aabb.minX;
        var minY = (float) aabb.minY;
        var minZ = (float) aabb.minZ;
        var maxX = (float) aabb.maxX;
        var maxY = (float) aabb.maxY;
        var maxZ = (float) aabb.maxZ;

        addQuad(matrix, buffer, maxX, minY, minZ, maxX, minY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, color);
        addQuad(matrix, buffer, minX, maxY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, minX, maxY, maxZ, color);
        addQuad(matrix, buffer, minX, minY, maxZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, minY, maxZ, color);
        addQuad(matrix, buffer, minX, minY, minZ, maxX, minY, minZ, maxX, maxY, minZ, minX, maxY, minZ, color);
        addQuad(matrix, buffer, minX, minY, minZ, minX, maxY, minZ, minX, maxY, maxZ, minX, minY, maxZ, color);
        addQuad(matrix, buffer, minX, minY, minZ, minX, minY, maxZ, maxX, minY, maxZ, maxX, minY, minZ, color);

        Tesselator.getInstance().end();

        RenderSystem.disableBlend();
    }

    public static int getColor(Entity entity) {
        if (entity instanceof LivingEntity le) {
            if (le.hurtTime != 0) {
                return FastColor.ARGB32.color(32, 255, 0, 0);
            }
            if (entity == AsyncEntityFilter.combatPick) {
                return FastColor.ARGB32.color(32, 0, 255, 0);
            }
        }
        return FastColor.ARGB32.color(32, 255, 255, 255);
    }

    @Override
    public void onRender3D(EventRender3D event) {
        for (Entity entity : AsyncEntityFilter.render) {
            renderEntityAABB(event.poseStack, entity);
        }
    }
}