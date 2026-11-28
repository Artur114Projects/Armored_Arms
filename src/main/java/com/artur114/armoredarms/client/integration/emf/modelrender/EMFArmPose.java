package com.artur114.armoredarms.client.integration.emf.modelrender;

import traben.entity_model_features.models.parts.EMFModelPartVanilla;
import com.artur114.armoredarms.core.util.ArmsBone;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;

import java.lang.reflect.Method;

final class EMFArmPose {
    private static final String PARTS = "traben.entity_model_features.models.parts.";
    private static final Class<?> EMF_MODEL_PART = classOf(PARTS + "EMFModelPart");
    private static final Class<?> EMF_MODEL_PART_ROOT = classOf(PARTS + "EMFModelPartRoot");
    private static final Method GET_ROOT = method(EMF_MODEL_PART, "getRoot");
    private static final Method HAS_ANIMATION = method(EMF_MODEL_PART_ROOT, "hasAnimation");

    private EMFArmPose() {}

    static boolean animated(ModelPart part) {
        if (!(part instanceof EMFModelPartVanilla)) {
            return false;
        }

        Object root = part == null ? null : invoke(GET_ROOT, part);

        return Boolean.TRUE.equals(invoke(HAS_ANIMATION, root));
    }

    static void refreshBones(ArmsBone bones, PlayerModel<AbstractClientPlayer> model) {
        if (bones == null || model == null || !(animated(model.rightArm) || animated(model.leftArm))) {
            return;
        }

        bones.updateBones(model.rightArm, model.leftArm);
    }

    private static Object invoke(Method method, Object receiver, Object... args) {
        if (method == null || receiver == null) {
            return null;
        }

        try {
            return method.invoke(receiver, args);
        } catch (ReflectiveOperationException | RuntimeException | Error e) {
            return null;
        }
    }

    private static Class<?> classOf(String name) {
        try {
            return Class.forName(name, false, EMFArmPose.class.getClassLoader());
        } catch (Throwable e) {
            return null;
        }
    }

    private static Method method(Class<?> owner, String name, Class<?>... params) {
        if (owner == null) {
            return null;
        }

        try {
            return owner.getMethod(name, params);
        } catch (Throwable e) {
            return null;
        }
    }
}
