package com.example.examplemod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

/** Renders the mirror artwork as a front and back shield plate. */
public final class BombMirrorRenderer extends BlockEntityWithoutLevelRenderer {
    public static final BombMirrorRenderer INSTANCE = new BombMirrorRenderer();
    private static final ResourceLocation TEXTURE = new ResourceLocation(ExampleMod.MODID, "textures/item/bomb_mirror.png");

    private BombMirrorRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                                       MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        VertexConsumer vertices = Minecraft.getInstance().getItemRenderer().getFoilBuffer(
                buffers, RenderType.entityCutoutNoCull(TEXTURE), false, stack.hasFoil());
        var last = pose.last();
        // Shield silhouette in item-local coordinates; texture alpha supplies the pointed outline.
        face(vertices, last, -0.42F, -0.48F, 0.02F, 0.42F, 0.48F, 1.0F, 1.0F, light, overlay);
        face(vertices, last, 0.42F, -0.48F, -0.02F, -0.42F, 0.48F, -1.0F, 1.0F, light, overlay);
        pose.popPose();
    }

    private static void face(VertexConsumer out, PoseStack.Pose pose, float left, float bottom, float z,
                             float right, float top, float normalZ, float uvRight, int light, int overlay) {
        vertex(out, pose, left, bottom, z, 0, 1, normalZ, light, overlay);
        vertex(out, pose, right, bottom, z, uvRight, 1, normalZ, light, overlay);
        vertex(out, pose, right, top, z, uvRight, 0, normalZ, light, overlay);
        vertex(out, pose, left, top, z, 0, 0, normalZ, light, overlay);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z,
                               float u, float v, float normalZ, int light, int overlay) {
        out.vertex(pose.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(overlay).uv2(light).normal(pose.normal(), 0, 0, normalZ).endVertex();
    }
}
