package com.vincent.tutorialmod.util;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class EntityUtils {
    public static void applyHeadRot(ModelPart head, float headYaw, float headPitch) {
        headYaw = Mth.clamp(headYaw, -30F, 30F);
        headPitch = Mth.clamp(headPitch, -25F, 45F);

        head.yRot = headYaw * ((float)Math.PI / 180f);
        head.xRot = headPitch * ((float)Math.PI / 180f);
    }
}
