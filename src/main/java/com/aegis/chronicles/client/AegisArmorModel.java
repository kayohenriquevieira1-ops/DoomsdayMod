package com.aegis.chronicles.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Modelo de armadura que utiliza directamente o atlas Skin 64x64 do Minecraft.
 * A camada externa usa a mesma disposição UV da segunda camada da skin.
 */
@OnlyIn(Dist.CLIENT)
public class AegisArmorModel<T extends LivingEntity> extends HumanoidModel<T> {
    private static final CubeDeformation INNER = new CubeDeformation(0.25F);
    private static final CubeDeformation OUTER = new CubeDeformation(0.55F);

    private final EquipmentSlot renderedSlot;
    private final boolean hasCloak;
    private final net.minecraft.client.model.geom.ModelPart cloak;

    public AegisArmorModel(EquipmentSlot slot, boolean hasCloak) {
        super(createLayer(slot).bakeRoot());
        this.renderedSlot = slot;
        this.hasCloak = hasCloak;
        this.cloak = body.getChild("cloak");
        this.cloak.visible = hasCloak && slot == EquipmentSlot.CHEST;
    }

    public static LayerDefinition createLayer(EquipmentSlot slot) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Cabeça: camada base e hat (segunda camada da skin).
        part(root, "head", 0, 0, -4, -8, -4, 8, 8, 8, INNER, PartPose.ZERO);
        part(root, "hat", 32, 0, -4, -8, -4, 8, 8, 8, OUTER, PartPose.ZERO);

        // Tronco: body + jacket.
        PartDefinition body = part(root, "body", 16, 16, -4, 0, -2, 8, 12, 4,
                INNER, PartPose.ZERO);
        part(body, "jacket", 16, 32, -4, 0, -2, 8, 12, 4, OUTER, PartPose.ZERO);

        // A capa usa a área traseira do torso no atlas e só fica visível em Doom/Thor.
        body.addOrReplaceChild("cloak",
                CubeListBuilder.create().texOffs(32, 20)
                        .addBox(-4.0F, 0.0F, 0.0F, 8.0F, 12.0F, 1.0F),
                PartPose.offset(0.0F, 0.0F, 2.8F));

        // Braço direito: (40,16); braço esquerdo sem espelhamento: (32,48).
        PartDefinition rightArm = part(root, "right_arm", 40, 16, -3, -2, -2, 4, 12, 4,
                INNER, PartPose.offset(-5.0F, 2.0F, 0.0F));
        part(rightArm, "right_sleeve", 40, 32, -3, -2, -2, 4, 12, 4, OUTER, PartPose.ZERO);

        PartDefinition leftArm = part(root, "left_arm", 32, 48, -1, -2, -2, 4, 12, 4,
                INNER, PartPose.offset(5.0F, 2.0F, 0.0F));
        part(leftArm, "left_sleeve", 48, 48, -1, -2, -2, 4, 12, 4, OUTER, PartPose.ZERO);

        // Calças usam os 8 px superiores; botas usam os 4 px inferiores.
        boolean bootsOnly = slot == EquipmentSlot.FEET;
        int yOffset = bootsOnly ? 8 : 0;
        int height = bootsOnly ? 4 : 8;
        CubeDeformation legInner = bootsOnly ? INNER.extend(0.02F) : INNER;
        CubeDeformation legOuter = bootsOnly ? OUTER.extend(0.02F) : OUTER;

        PartDefinition rightLeg = part(root, "right_leg", 0, 16 + yOffset,
                -2, yOffset, -2, 4, height, 4, legInner,
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        part(rightLeg, "right_pants", 0, 32 + yOffset,
                -2, yOffset, -2, 4, height, 4, legOuter, PartPose.ZERO);

        // UV padrão da perna esquerda da skin 64x64: (16,48), sem espelhamento.
        PartDefinition leftLeg = part(root, "left_leg", 16, 48 + yOffset,
                -2, yOffset, -2, 4, height, 4, legInner,
                PartPose.offset(1.9F, 12.0F, 0.0F));
        part(leftLeg, "left_pants", 0, 48 + yOffset,
                -2, yOffset, -2, 4, height, 4, legOuter, PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static PartDefinition part(PartDefinition parent, String name, int u, int v,
                                       float x, float y, float z, int width, int height, int depth,
                                       CubeDeformation deformation, PartPose pose) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v)
                        .addBox(x, y, z, width, height, depth, deformation), pose);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        if (!hasCloak || renderedSlot != EquipmentSlot.CHEST) {
            return;
        }

        float speed = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float downwardMotion = Mth.clamp((float) -entity.getDeltaMovement().y * 2.0F, 0.0F, 1.0F);
        float sway = Mth.sin(ageInTicks * 0.12F) * (0.035F + speed * 0.045F);

        cloak.xRot = Mth.clamp(0.10F + speed * 0.55F + downwardMotion * 1.15F + sway,
                0.05F, 1.95F);
        cloak.yRot = Mth.sin(ageInTicks * 0.08F) * 0.035F;
        cloak.zRot = Mth.cos(ageInTicks * 0.10F) * 0.025F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        boolean headSlot = renderedSlot == EquipmentSlot.HEAD;
        boolean chestSlot = renderedSlot == EquipmentSlot.CHEST;
        boolean legSlot = renderedSlot == EquipmentSlot.LEGS || renderedSlot == EquipmentSlot.FEET;

        head.visible = headSlot;
        hat.visible = headSlot;

        body.visible = chestSlot;
        rightArm.visible = chestSlot;
        leftArm.visible = chestSlot;
        cloak.visible = chestSlot && hasCloak;

        rightLeg.visible = legSlot;
        leftLeg.visible = legSlot;

        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha);
    }
}
