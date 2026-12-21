package io.github.santiagosantofimio.grimoria.client.model;

import net.minecraft.util.Mth;

public final class VoxelPoses {

    private static final float STRIDE = 0.6662F;

    private VoxelPoses() {
    }

    public static VoxelPose mage(float floatHeight) {
        return (part, aggressive, limbSwing, limbSwingAmount, age, attackTime) -> {
            float step = Mth.cos(limbSwing * STRIDE) * limbSwingAmount;
            float breath = Mth.sin(age * 0.067F);
            float cast = Mth.sin(attackTime * (float) Math.PI);
            part.lift = (Mth.sin(age * 0.05F) - 1.0F) * floatHeight;
            switch (part.name) {
                case "right_leg":
                    part.xRot = step * 0.6F;
                    break;
                case "left_leg":
                    part.xRot = -step * 0.6F;
                    break;
                case "right_arm":
                    part.xRot = -step * 0.2F - cast * 1.1F - (aggressive ? 0.35F : 0.0F);
                    part.zRot = 0.02F + breath * 0.02F;
                    break;
                case "left_arm":
                    part.xRot = step * 0.7F - (aggressive ? 1.2F + breath * 0.1F : 0.0F);
                    part.zRot = -0.03F - breath * 0.03F;
                    break;
                default:
                    break;
            }
        };
    }

    public static VoxelPose wisp() {
        return (part, aggressive, limbSwing, limbSwingAmount, age, attackTime) -> {
            float bob = Mth.sin(age * 0.15F) * 1.2F;
            if (part.name.equals("halo")) {
                part.lift = -bob * 0.5F;
                part.yRot = -age * 0.12F;
            } else {
                part.lift = bob;
                part.yRot = Mth.sin(age * 0.05F) * 0.35F;
            }
        };
    }

    public static VoxelPose tome() {
        return (part, aggressive, limbSwing, limbSwingAmount, age, attackTime) -> {
            float flap = Mth.sin(age * 0.9F) * 0.7F;
            part.lift = Mth.sin(age * 0.12F) * 0.8F;
            if (part.name.equals("right_wing")) {
                part.zRot = -flap;
            } else if (part.name.equals("left_wing")) {
                part.zRot = flap;
            }
        };
    }

    public static VoxelPose golem() {
        return (part, aggressive, limbSwing, limbSwingAmount, age, attackTime) -> {
            float step = Mth.cos(limbSwing * 0.5F) * limbSwingAmount;
            float swing = Mth.sin(attackTime * (float) Math.PI);
            switch (part.name) {
                case "right_leg":
                    part.xRot = step * 0.7F;
                    break;
                case "left_leg":
                    part.xRot = -step * 0.7F;
                    break;
                case "right_arm":
                    part.xRot = -step * 0.4F - swing * 1.6F - (aggressive ? 0.5F : 0.0F);
                    break;
                case "left_arm":
                    part.xRot = step * 0.4F - swing * 1.6F - (aggressive ? 0.5F : 0.0F);
                    break;
                default:
                    break;
            }
        };
    }
}
