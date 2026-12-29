package com.aegis;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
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
    /** Height of each part: helmet, torso, arms, legs. */
    private static final float[] HEIGHT = {1.75F, 1.2F, 1.2F, 1.2F, 0.45F, 0.45F};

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
        int lit = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        Direction front = Direction.SOUTH;
        for (var d : Direction.Plane.HORIZONTAL) {
            var other = be.getLevel().getBlockState(be.getBlockPos().relative(d, 2));
            if (other.is(AegisMod.STATION.get()) && other.getValue(StationBlock.KIND) == StationBlock.Kind.CONSOLE) front = d;
        }
        // local axes of the station: back (away from the console) and side
        Vector3f back = new Vector3f(-front.getStepX(), 0F, -front.getStepZ());
        Vector3f side = new Vector3f(back.z, 0F, -back.x);
        Vector3f center = new Vector3f(0.5F, 1F, 0.5F);
        Vector3f stand = at(center, side, 0F, back, 1.6F, 0F);

        Minecraft mc = Minecraft.getInstance();
        if (!be.parts.stream().allMatch(ItemStack::isEmpty))
            mc.getEntityRenderDispatcher().render(Preview.of(be, front.toYRot()),
                stand.x, stand.y, stand.z, front.toYRot(), partial, pose, buffers, lit);

        float done = be.length - be.ticks + partial;
        boolean busy = be.ticks > 0;
        float reach = busy ? smooth(Math.min(done, be.ticks - partial) / 5F) : 0F;

        // parts travel from a side depot to the stand, or from the stand to the player
        if (busy && be.stage < 6) {
            float way = smooth(done / be.length);
            Vector3f depot = at(center, side, be.stage % 2 == 0 ? 1.7F : -1.7F, back, 0.6F, 0.6F);
            Vector3f to = new Vector3f(stand).add(0F, HEIGHT[be.stage], 0F);
            if (!be.parts.get(be.stage).isEmpty()) flying(be, be.stage, depot.lerp(to, way), pose, buffers, lit, overlay);
        } else if (busy && be.stage == 6) {
            int group = Math.min((int) (done / 10F), 2);
            int[][] used = {{4, 5}, {1, 2, 3}, {0}};
            for (int i : used[group]) {
                if (be.parts.get(i).isEmpty()) continue;
                Vector3f from = new Vector3f(stand).add(0F, HEIGHT[i], 0F);
                Vector3f to = new Vector3f(center).add(0F, HEIGHT[i], 0F);
                flying(be, i, from.lerp(to, smooth(done / 10F - group)), pose, buffers, lit, overlay);
            }
        }

        VertexConsumer out = buffers.getBuffer(RenderType.entitySolid(TEXTURE));
        // two depots at the sides and the stand with its mast at the back
        for (float x : new float[]{-1.7F, 1.7F}) point(pedestal, at(center, side, x, back, 0.6F, 0F), pose, out, lit, overlay);
        point(pedestal, stand, pose, out, lit, overlay);
        Vector3f mast = at(center, side, 0F, back, 2.05F, 0F);
        segment(upper, mast, new Vector3f(mast).add(0F, 2.1F, 0F), pose, out, lit, overlay);

        float height = !busy ? 1.3F : be.stage < 6 ? HEIGHT[be.stage]
            : done < 10F ? 0.5F : done < 20F ? 1.3F : 1.8F;
        Vector3f target = be.stage < 6 ? stand : center;
        for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2) {
            Vector3f foot = new Vector3f(0.5F + x * 2F, 1F, 0.5F + z * 2F);
            Vector3f base = new Vector3f(foot).add(0F, 0.55F, 0F);
            Vector3f rest = new Vector3f(0.5F + x * 1.6F, 2.4F, 0.5F + z * 1.6F);
            Vector3f work = new Vector3f(target).add(x * 0.45F, height, z * 0.35F);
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

    private static float smooth(float v) {
        float c = Mth.clamp(v, 0F, 1F);
        return c * c * (3F - 2F * c);
    }

    private static Vector3f at(Vector3f center, Vector3f side, float x, Vector3f back, float z, float y) {
        return new Vector3f(center).add(side.x * x + back.x * z, y, side.z * x + back.z * z);
    }

    private static void flying(StationBlockEntity be, int part, Vector3f at, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        pose.scale(1.4F, 1.4F, 1.4F);
        Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(StationMenu.item(part)),
            ItemDisplayContext.FIXED, light, overlay, pose, buffers, be.getLevel(), 0);
        pose.popPose();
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
