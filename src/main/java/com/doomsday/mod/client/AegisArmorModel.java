package com.doomsday.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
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

/** Armadura que usa o layout de skin 64x64 (camada base + camada externa). */
@OnlyIn(Dist.CLIENT)
public class AegisArmorModel<T extends LivingEntity> extends HumanoidModel<T> {
    private static final CubeDeformation INNER = new CubeDeformation(0.25F);
    private static final CubeDeformation OUTER = new CubeDeformation(0.55F);

    private final EquipmentSlot slot;
    private final ModelPart cloak;

    public AegisArmorModel(EquipmentSlot slot, boolean hasCloak) {
        super(createLayer(slot).bakeRoot());
        this.slot = slot;
        this.cloak = body.getChild("cloak");
        this.cloak.visible = hasCloak && slot == EquipmentSlot.CHEST;
    }

    public static LayerDefinition createLayer(EquipmentSlot slot) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        part(root, "head", 0, 0, -4, -8, -4, 8, 8, 8, INNER, PartPose.ZERO);
        part(root, "hat", 32, 0, -4, -8, -4, 8, 8, 8, OUTER, PartPose.ZERO);

        PartDefinition body = part(root, "body", 16, 16, -4, 0, -2, 8, 12, 4, INNER, PartPose.ZERO);
        part(body, "jacket", 16, 32, -4, 0, -2, 8, 12, 4, OUTER, PartPose.ZERO);
        // Capa: a face de fora amostra as costas do traje (32,20)
        body.addOrReplaceChild("cloak",
                CubeListBuilder.create().texOffs(22, 19).addBox(-4.0F, 0.0F, 0.0F, 8, 12, 1),
                PartPose.offset(0.0F, 0.0F, 2.8F));

        PartDefinition rightArm = part(root, "right_arm", 40, 16, -3, -2, -2, 4, 12, 4, INNER,
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        part(rightArm, "right_sleeve", 40, 32, -3, -2, -2, 4, 12, 4, OUTER, PartPose.ZERO);
        PartDefinition leftArm = part(root, "left_arm", 32, 48, -1, -2, -2, 4, 12, 4, INNER,
                PartPose.offset(5.0F, 2.0F, 0.0F));
        part(leftArm, "left_sleeve", 48, 48, -1, -2, -2, 4, 12, 4, OUTER, PartPose.ZERO);

        // Calca cobre as 8 linhas de cima da perna; bota, as 4 de baixo (sem sobrepor)
        boolean boots = slot == EquipmentSlot.FEET;
        int top = boots ? 8 : 0;
        int height = boots ? 4 : 8;
        CubeDeformation inner = boots ? INNER.extend(0.02F) : INNER;
        CubeDeformation outer = boots ? OUTER.extend(0.02F) : OUTER;

        PartDefinition rightLeg = part(root, "right_leg", 0, 16 + top, -2, top, -2, 4, height, 4, inner,
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        part(rightLeg, "right_pants", 0, 32 + top, -2, top, -2, 4, height, 4, outer, PartPose.ZERO);
        PartDefinition leftLeg = part(root, "left_leg", 16, 48 + top, -2, top, -2, 4, height, 4, inner,
                PartPose.offset(1.9F, 12.0F, 0.0F));
        part(leftLeg, "left_pants", 0, 48 + top, -2, top, -2, 4, height, 4, outer, PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    private static PartDefinition part(PartDefinition parent, String name, int u, int v,
                                       float x, float y, float z, int w, int h, int d,
                                       CubeDeformation deformation, PartPose pose) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d, deformation), pose);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        float partial = Minecraft.getInstance().getFrameTime();
        float falling = (float) Mth.clamp(entity.yo - entity.getY(), 0.0D, 1.0D);
        float speed = Math.min(entity.walkAnimation.speed(partial), 1.0F);
        float sway = Mth.sin(ageInTicks * 0.15F) * 0.05F * (0.4F + speed);
        cloak.xRot = Math.min(0.1F + speed * 0.8F + falling * 1.6F + sway, 2.2F);
        cloak.xScale = 1.15F;
        cloak.yScale = 1.4F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        // O Forge copia a visibilidade do modelo vanilla antes; aqui ela e redefinida
        head.visible = slot == EquipmentSlot.HEAD;
        hat.visible = slot == EquipmentSlot.HEAD;
        body.visible = slot == EquipmentSlot.CHEST;
        rightArm.visible = slot == EquipmentSlot.CHEST;
        leftArm.visible = slot == EquipmentSlot.CHEST;
        rightLeg.visible = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
        leftLeg.visible = rightLeg.visible;
        super.renderToBuffer(pose, buffer, light, overlay, red, green, blue, alpha);
    }
}
