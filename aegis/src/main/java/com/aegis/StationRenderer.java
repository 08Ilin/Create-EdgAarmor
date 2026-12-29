package com.aegis;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Four jointed arms mounted on top of the corner pillars. */
public class StationRenderer implements BlockEntityRenderer<StationBlockEntity> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath("aegis", "textures/models/armor/aegis_layer_1.png");
    private static final float[] HEIGHT = {0.2F, 0.7F, 1.3F, 1.8F};

    private final ModelPart pedestal = box(0, 32, -7F, 0F, 14F, 5F);
    private final ModelPart turntable = box(96, 0, -5F, 5F, 10F, 4F);
    private final ModelPart upper = box(96, 0, -2.5F, 0F, 5F, 16F);
    private final ModelPart lower = box(0, 0, -2F, 0F, 4F, 16F);
    private final ModelPart joint = box(0, 32, -3.5F, -3.5F, 7F, 7F);
    private final ModelPart wrist = box(96, 0, -2.5F, -1F, 5F, 3F);
    private final ModelPart finger = box(32, 0, -0.6F, -4F, 1.2F, 4F);

    private static ModelPart box(int u, int v, float from, float y, float width, float height) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("c",
            CubeListBuilder.create().texOffs(u, v).addBox(from, y, from, width, height, width), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64).bakeRoot().getChild("c");
    }

    @Override
    public void render(StationBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        VertexConsumer out = buffers.getBuffer(RenderType.entitySolid(TEXTURE));
        int lit = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        var suit = Preview.of(be, 0F);
        var state = be.getBlockState();
        for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var other = be.getLevel().getBlockState(be.getBlockPos().relative(d, 2));
            if (other.is(state.getBlock()) && other.getValue(StationBlock.KIND) == StationBlock.Kind.CONSOLE)
                suit = Preview.of(be, d.toYRot());
        }
        net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher()
            .render(suit, 0.5, 1.0, 0.5, suit.getYRot(), partial, pose, buffers, lit);
        out = buffers.getBuffer(RenderType.entitySolid(TEXTURE));
        float reach = 0F, height = 1.3F;
        if (be.ticks > 0) {
            float done = be.length - be.ticks + partial;
            reach = Mth.clamp(Math.min(done, be.ticks - partial) / 5F, 0F, 1F);
            reach = reach * reach * (3F - 2F * reach);
            float step = be.stage == 4 ? Mth.clamp(done / 10F, 0F, 3F) : be.stage;
            int i = Math.min((int) step, 2);
            height = Mth.lerp(Mth.clamp(step - i, 0F, 1F), HEIGHT[i], HEIGHT[i + 1]);
        }
        for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2) {
            Vector3f foot = new Vector3f(0.5F + x * 2F, 1F, 0.5F + z * 2F);
            Vector3f base = new Vector3f(foot).add(0F, 0.55F, 0F);
            Vector3f rest = new Vector3f(0.5F + x * 1.5F, 2.4F, 0.5F + z * 1.5F);
            Vector3f work = new Vector3f(0.5F + x * 0.45F, 1.15F + height, 0.5F + z * 0.35F);
            Vector3f hand = rest.lerp(work, reach);
            Vector3f elbow = new Vector3f(base).lerp(hand, 0.4F).add(x * 0.35F, 1.3F, z * 0.35F);
            point(pedestal, foot, pose, out, lit, overlay);
            point(turntable, foot, pose, out, lit, overlay);
            segment(upper, base, elbow, pose, out, lit, overlay);
            segment(lower, elbow, hand, pose, out, lit, overlay);
            point(joint, base, pose, out, lit, overlay);
            point(joint, elbow, pose, out, lit, overlay);
            point(wrist, hand, pose, out, lit, overlay);
            float open = reach > 0.95F ? 0.07F : 0.16F;
            point(finger, new Vector3f(hand).add(-open, 0F, 0F), pose, out, lit, overlay);
            point(finger, new Vector3f(hand).add(open, 0F, 0F), pose, out, lit, overlay);
        }
    }

    private static void segment(ModelPart part, Vector3f a, Vector3f b, PoseStack pose, VertexConsumer out, int light, int overlay) {
        Vector3f d = new Vector3f(b).sub(a);
        float length = d.length();
        pose.pushPose();
        pose.translate(a.x, a.y, a.z);
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0F, 1F, 0F), d.normalize()));
        pose.scale(1F, length, 1F);
        part.render(pose, out, light, overlay);
        pose.popPose();
    }

    private static void point(ModelPart part, Vector3f at, PoseStack pose, VertexConsumer out, int light, int overlay) {
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        part.render(pose, out, light, overlay);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(StationBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(3, 4, 3);
    }
}
