package com.artur114.armoredarms.client.integration.emf.modelrender;

import com.artur114.armoredarms.api.ArmoredArmsApi;
import com.artur114.armoredarms.core.api.IPriority;
import com.artur114.armoredarms.core.api.Priority;
import com.artur114.armoredarms.core.util.Bone;
import com.artur114.armoredarms.core.util.IBoneAdapter;
import com.artur114.armoredarms.core.util.ObjectBuff;
import net.minecraft.client.model.geom.ModelPart;

public class BoneAdapterModelPartEMF implements IBoneAdapter<ModelPart> {
    @Override
    public void inject(Bone bone, ObjectBuff data, ModelPart to) {
        to.xRot = data.readFloat();
        to.yRot = data.readFloat();
        to.zRot = data.readFloat();
        to.x = data.readFloat();
        to.y = data.readFloat();
        to.z = data.readFloat();
    }

    @Override
    public void set(Bone bone, ObjectBuff data, ModelPart from) {
        data.writeFloat("xRot", from.xRot);
        data.writeFloat("yRot", from.yRot);
        data.writeFloat("zRot", from.zRot);
        data.writeFloat("x", from.x);
        data.writeFloat("y", from.y);
        data.writeFloat("z", from.z);

        if (EMFArmPose.animated(from)) {
            ArmoredArmsApi.renderArgs().writeObject("NO_FORCE_ROTATIONS");
        }
    }

    @Override
    public Class<ModelPart> targetObjectClass() {
        return ModelPart.class;
    }

    @Override
    public boolean canWork(ModelPart obj) {
        return true;
    }

    @Override
    public IPriority priority() {
        return Priority.HIGHEST;
    }
}
