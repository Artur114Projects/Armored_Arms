package com.artur114.armoredarms.client.integration.curios.layers;

import com.artur114.armoredarms.client.engines.AbstractRenderEngineForge;
import com.artur114.armoredarms.client.integration.geckolib.modelrender.PSGeoBone;
import com.artur114.armoredarms.core.api.EnumHandSideAA;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class CuriosGeoRenderer {
    public static boolean isGeoModel(Model model) {
        return model instanceof GeoArmorRenderer<?>;
    }

    public static void render(AbstractRenderEngineForge<?, ?> engine, Model rawModel, PoseStack matrixStack, EnumHandSideAA side, ItemStack stack) {
        renderGeo(engine, (GeoArmorRenderer<?>) rawModel, matrixStack, side, stack);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Item & GeoItem> void renderGeo(AbstractRenderEngineForge<?, ?> engine, GeoArmorRenderer<?> rawModel, PoseStack matrixStack, EnumHandSideAA side, ItemStack stack) {
        GeoArmorRenderer<T> model = (GeoArmorRenderer<T>) rawModel;
        T item = (T) stack.getItem();
        BakedGeoModel baked = model.getGeoModel().getBakedModel(model.getGeoModel().getModelResource(item, model));
        GeoBone arm = side.sided(baked.getBone("armorRightArm").orElse(null), baked.getBone("armorLeftArm").orElse(null));

        if (arm == null) return;

        MultiBufferSource renderTypeBuffer = engine.renderContext.multiBufferSource;
        float partialTick = Minecraft.getInstance().getPartialTick();
        RenderType renderType = model.getRenderType(item, model.getTextureLocation(item), renderTypeBuffer, partialTick);
        VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, renderType, false, stack.hasFoil());

        model.attackTime = 0.0F;
        model.crouching = false;
        model.swimAmount = 0.0F;

        PSGeoBone bone = new PSGeoBone();
        bone.stack = matrixStack;
        bone.side = side;
        bone.arm = arm;

        boolean hidden = arm.isHidden();
        arm.setHidden(false);

        matrixStack.pushPose();
        matrixStack.translate(0.0F, 1.5F, 0.0F);
        matrixStack.scale(-1.0F, -1.0F, 1.0F);
        engine.mainBones().bySide(side).injectTo(bone);
        model.renderRecursively(matrixStack, item, arm, renderType, renderTypeBuffer, vertexConsumer, false, partialTick, engine.renderContext.packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        matrixStack.popPose();

        arm.setHidden(hidden);
    }
}
