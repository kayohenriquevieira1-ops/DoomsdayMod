package com.doomsday.mod.client;

import com.doomsday.mod.item.HeroSet;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Armadura com pecas em relevo (designs genericos, proprios).
 * As pecas usam a area (32,0)-(64,16) da textura, reservada para detalhes.
 */
@OnlyIn(Dist.CLIENT)
public class ModelMovieArmor extends HumanoidModel<LivingEntity> {
    private final ModelPart cape;

    private ModelMovieArmor(ModelPart root) {
        super(root);
        ModelPart body = root.getChild("body");
        this.cape = body.hasChild("cape") ? body.getChild("cape") : null;
    }

    public static ModelMovieArmor create(HeroSet set, ArmorItem.Type type) {
        float inflate = type == ArmorItem.Type.LEGGINGS ? 0.5F : 1.0F;
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(inflate), 0.0F);
        PartDefinition root = mesh.getRoot();

        switch (type) {
            case HELMET:
                helmet(set, root.getChild("head"));
                break;
            case CHESTPLATE:
                chest(set, root);
                break;
            case LEGGINGS:
                // cinto e joelheiras
                box(root.getChild("body"), "belt", -4.5F, 9.5F, -3.0F, 9, 2, 1, PartPose.ZERO);
                box(root.getChild("right_leg"), "knee", -1.5F, 4.5F, -3.1F, 3, 3, 1, PartPose.ZERO);
                box(root.getChild("left_leg"), "knee", -1.5F, 4.5F, -3.1F, 3, 3, 1, PartPose.ZERO);
                break;
            default:
                // punho das botas
                box(root.getChild("right_leg"), "cuff", -2.5F, 6.0F, -3.5F, 5, 2, 1, PartPose.ZERO);
                box(root.getChild("left_leg"), "cuff", -2.5F, 6.0F, -3.5F, 5, 2, 1, PartPose.ZERO);
                break;
        }
        return new ModelMovieArmor(LayerDefinition.create(mesh, 64, 32).bakeRoot());
    }

    private static void helmet(HeroSet set, PartDefinition head) {
        box(head, "brow", -4.5F, -7.0F, -5.6F, 9, 1, 1, PartPose.ZERO);
        switch (set) {
            case DOOM: // crista central
                box(head, "crest", -0.5F, -11.0F, -4.0F, 1, 2, 8, PartPose.ZERO);
                break;
            case IRON_MAN: // antenas laterais
                box(head, "antenna_r", -6.0F, -10.0F, 0.0F, 1, 4, 1, PartPose.ZERO);
                box(head, "antenna_l", 5.0F, -10.0F, 0.0F, 1, 4, 1, PartPose.ZERO);
                break;
            case CAPTAIN: // aba frontal
                box(head, "visor", -4.0F, -9.5F, -6.5F, 8, 1, 2, PartPose.ZERO);
                break;
            default: // diadema com tres pontas
                box(head, "spike_c", -0.5F, -12.0F, -5.0F, 1, 3, 1, PartPose.ZERO);
                box(head, "spike_r", -3.5F, -11.0F, -5.0F, 1, 2, 1, PartPose.ZERO);
                box(head, "spike_l", 2.5F, -11.0F, -5.0F, 1, 2, 1, PartPose.ZERO);
                break;
        }
    }

    private static void chest(HeroSet set, PartDefinition root) {
        PartDefinition body = root.getChild("body");
        // joia central em relevo, com area propria na textura (56,16)
        if (set != HeroSet.IRON_MAN) {
            body.addOrReplaceChild("gem",
                    CubeListBuilder.create().texOffs(56, 16).addBox(-1.0F, 2.0F, -3.6F, 2, 2, 1),
                    PartPose.ZERO);
        }

        // ombreiras anguladas
        box(root.getChild("right_arm"), "pauldron", -5.0F, -4.0F, -3.0F, 6, 2, 6,
                PartPose.rotation(0.0F, 0.0F, -0.15F));
        box(root.getChild("left_arm"), "pauldron", -1.0F, -4.0F, -3.0F, 6, 2, 6,
                PartPose.rotation(0.0F, 0.0F, 0.15F));

        if (set == HeroSet.DOOM || set == HeroSet.THOR) {
            box(body, "cape", -5.0F, 0.0F, 0.0F, 10, 14, 1, PartPose.offset(0.0F, 0.0F, 3.2F));
        } else {
            box(body, "backpack", -3.0F, 2.0F, 3.0F, 6, 6, 2, PartPose.ZERO);
        }
    }

    private static void box(PartDefinition parent, String name, float x, float y, float z,
                            int w, int h, int d, PartPose pose) {
        parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(32, 0).addBox(x, y, z, w, h, d), pose);
    }

    /** Balanco da capa conforme a velocidade de caminhada. */
    public void animateCape(LivingEntity entity) {
        if (cape == null) {
            return;
        }
        float speed = Math.min(entity.walkAnimation.speed(), 1.0F);
        float flutter = (float) Math.sin(entity.tickCount * 0.25F) * 0.05F * (0.3F + speed);
        cape.xRot = 0.08F + speed * 0.9F + flutter;
    }
}
