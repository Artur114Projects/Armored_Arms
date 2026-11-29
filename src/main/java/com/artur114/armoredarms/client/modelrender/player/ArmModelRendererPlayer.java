package com.artur114.armoredarms.client.modelrender.player;

import com.artur114.armoredarms.client.modelrender.IArmModelRendererBase;
import com.artur114.armoredarms.client.util.IModelRenderContext;
import com.artur114.armoredarms.client.util.MultiModelRenderContext;
import com.artur114.armoredarms.core.api.EnumHandSideAA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.player.PlayerModelPart;

public class ArmModelRendererPlayer implements IArmModelRendererBase<ArmModelManagerPlayer> {
    protected final Minecraft mc = Minecraft.getInstance();
    protected final MultiModelRenderContext context;

    public ArmModelRendererPlayer(MultiModelRenderContext context) {
        this.context = context;
    }

    @Override
    public void renderArm(ArmModelManagerPlayer context, EnumHandSideAA side) {
        if (this.mc.player == null) return;
        ModelPart armWear = context.armWear(side);
        ModelPart arm = context.arm(side);
        PlayerModelPart sleeve = side == EnumHandSideAA.RIGHT ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE;
        boolean renderWear = context.shouldRenderWear && this.mc.player.isModelPartShown(sleeve);

        int i = 0;

        for (IModelRenderContext part : this.context) {
            ModelPart modelPart;

            if (i % 2 == 0) {
                modelPart = arm;
            } else {
                modelPart = armWear;
            }

            i++;

            if (modelPart == armWear && !renderWear) {
                continue;
            }

            if (modelPart == armWear) {
                context.afterArmRender(context.model);
            }

            this.renderDefault(part, context.bone(side), modelPart);
        }
    }
}
