package com.artur114.armoredarms.client.integration.curios.layers;

import com.artur114.armoredarms.client.engines.AbstractRenderEngineForge;
import com.artur114.armoredarms.client.util.EnumMods;
import com.artur114.armoredarms.core.api.EnumHandSideAA;
import com.artur114.armoredarms.core.api.IPriority;
import com.artur114.armoredarms.core.api.Priority;
import com.artur114.armoredarms.core.api.layer.IArmRenderLayer;
import com.artur114.armoredarms.core.util.IAAModContainer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.function.BiConsumer;

public class ArmRenderLayerCurio implements IArmRenderLayer<AbstractRenderEngineForge<?, ?>> {
    public final Minecraft mc = Minecraft.getInstance();
    public AbstractRenderEngineForge<?, ?> engine;
    private boolean isDeactivated = false;
    private boolean render = false;

    @Override
    public void update(AbstractRenderEngineForge<?, ?> engine) {
        this.render = this.hasArmWork();
    }

    @Override
    public void render(AbstractRenderEngineForge<?, ?> engine, EnumHandSideAA handSide) {
        if (this.mc.player == null) return;

        PoseStack matrixStack = engine.renderContext.poseStack;
        matrixStack.pushPose();
        this.forEachCurioStack((stack, slotContext) -> {
            ICurioRenderer registered = CuriosRendererRegistry.getRenderer(stack.getItem()).orElse(null);

            if (registered instanceof ICurioRenderer.ModelRender<?> modelRender) {
                Model rawModel = modelRender.getModel(stack, slotContext);

                if (EnumMods.GECKO_LIB.isLoaded() && CuriosGeoRenderer.isGeoModel(rawModel)) {
                    CuriosGeoRenderer.render(engine, rawModel, matrixStack, handSide, stack);
                } else if (rawModel instanceof HumanoidModel<?> model) {
                    ModelPart arm = handSide.sided(model.rightArm, model.leftArm);
                    MultiBufferSource renderTypeBuffer = engine.renderContext.multiBufferSource;

                    RenderType renderType = model.renderType(modelRender.getModelTexture(stack, slotContext));
                    VertexConsumer vertexConsumer;
                    if (stack.hasFoil()) {
                        vertexConsumer = VertexMultiConsumer.create(renderTypeBuffer.getBuffer(RenderType.entityGlint()), renderTypeBuffer.getBuffer(renderType));
                    } else {
                        vertexConsumer = renderTypeBuffer.getBuffer(renderType);
                    }

                    engine.mainBones().bySide(handSide).injectTo(arm);
                    boolean s = arm.skipDraw;
                    boolean v = arm.visible;
                    arm.skipDraw = false;
                    arm.visible = true;
                    arm.render(matrixStack, vertexConsumer, engine.renderContext.packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                    arm.skipDraw = s;
                    arm.visible = v;
                }
            } else if (stack.getItem() instanceof ArmorItem armorItem && EnumMods.GECKO_LIB.isLoaded()) {
                Model model = ForgeHooksClient.getArmorModel(this.mc.player, stack, armorItem.getEquipmentSlot(), engine.actualHumanoidModel());

                if (CuriosGeoRenderer.isGeoModel(model)) {
                    CuriosGeoRenderer.render(engine, model, matrixStack, handSide, stack);
                }
            }
        });
        matrixStack.popPose();
    }

    private boolean hasArmWork() {
        if (this.mc.player == null) return false;

        boolean[] ret = new boolean[1];

        this.forEachCurioStack((stack, slotContext) -> {
            ICurioRenderer registered = CuriosRendererRegistry.getRenderer(stack.getItem()).orElse(null);

            if (registered instanceof ICurioRenderer.ModelRender<?>) {
                ret[0] = true;
            } else if (stack.getItem() instanceof ArmorItem && EnumMods.GECKO_LIB.isLoaded()) {
                ret[0] = true;
            }
        });

        return ret[0];
    }

    private void forEachCurioStack(BiConsumer<ItemStack, SlotContext> action) {
        CuriosApi.getCuriosInventory(this.mc.player).ifPresent((handler) -> handler.getCurios().forEach((id, stacksHandler) -> {
            if (!stacksHandler.isVisible()) return;

            IDynamicStackHandler stackHandler = stacksHandler.getStacks();
            IDynamicStackHandler cosmeticStacksHandler = stacksHandler.getCosmeticStacks();

            for (int i = 0; i < stackHandler.getSlots(); ++i) {
                ItemStack stack = cosmeticStacksHandler.getStackInSlot(i);
                boolean cosmetic = true;
                NonNullList<Boolean> renderStates = stacksHandler.getRenders();
                boolean renderable = renderStates.size() > i && (Boolean) renderStates.get(i);
                if (stack.isEmpty() && renderable) {
                    stack = stackHandler.getStackInSlot(i);
                    cosmetic = false;
                }

                if (stack.isEmpty()) continue;

                action.accept(stack, new SlotContext(id, this.mc.player, i, cosmetic, renderable));
            }
        }));
    }

    @Override
    public void init(AbstractRenderEngineForge<?, ?> engine, IAAModContainer mod) {
        this.engine = engine;
    }

    @Override
    public boolean needRender(AbstractRenderEngineForge<?, ?> engine, boolean renderEngineState) {
        return this.render;
    }

    @Override
    public Class<AbstractRenderEngineForge<?, ?>> targetEngine() {
        return AbstractRenderEngineForge.clazz();
    }

    @Override
    public AbstractRenderEngineForge<?, ?> engine() {
        return this.engine;
    }

    @Override
    public boolean isDeactivated() {
        return this.isDeactivated;
    }

    @Override
    public void deactivate() {
        this.isDeactivated = true;
    }

    @Override
    public IPriority priority() {
        return Priority.NORMAL;
    }
}
