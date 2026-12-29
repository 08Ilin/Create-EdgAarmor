package com.aegis;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public final class AegisModels {
    public static LayerDefinition head() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition root = mesh.getRoot();
        for (String n : new String[]{"head","hat","body","right_arm","left_arm","right_leg","left_leg"}) {
            float x = n.equals("right_arm") ? -5F : n.equals("left_arm") ? 5F : n.equals("right_leg") ? -1.9F : n.equals("left_leg") ? 1.9F : 0F;
            float y = n.endsWith("_arm") ? 2F : n.endsWith("_leg") ? 12F : 0F;
            root.addOrReplaceChild(n, CubeListBuilder.create(), PartPose.offset(x, y, 0F));
        }
        {
        PartDefinition p = root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0,0).addBox(-4.000F,-8.000F,-4.000F,8.000F,8.000F,8.000F,new CubeDeformation(0.300F))
            .texOffs(32,0).addBox(-1.000F,-8.700F,-3.500F,2.000F,1.200F,8.000F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-4.300F,-6.600F,-4.600F,8.600F,1.400F,1.000F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-3.600F,-5.000F,-4.400F,7.200F,1.100F,0.500F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-0.600F,-4.000F,-4.500F,1.200F,2.200F,0.600F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(1.000F,-3.600F,-4.700F,2.800F,3.000F,1.000F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-3.800F,-3.600F,-4.700F,2.800F,3.000F,1.000F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-1.800F,-1.400F,-4.800F,3.600F,1.600F,1.400F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(4.000F,-5.000F,-1.500F,0.900F,3.000F,3.000F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-4.900F,-5.000F,-1.500F,0.900F,3.000F,3.000F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-2.800F,-7.000F,3.900F,5.600F,2.600F,0.700F,new CubeDeformation(0.000F))
            .texOffs(0,32).addBox(-2.200F,-3.800F,3.900F,4.400F,2.400F,0.600F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-1.600F,-2.050F,4.450F,3.200F,0.250F,0.300F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-1.600F,-2.700F,4.450F,3.200F,0.250F,0.300F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-1.600F,-3.350F,4.450F,3.200F,0.250F,0.300F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(2.900F,-6.500F,3.900F,0.800F,5.500F,0.500F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-3.700F,-6.500F,3.900F,0.800F,5.500F,0.500F,new CubeDeformation(0.000F)),
            PartPose.offset(0F, 0F, 0F));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }
    public static LayerDefinition chest() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition root = mesh.getRoot();
        for (String n : new String[]{"head","hat","body","right_arm","left_arm","right_leg","left_leg"}) {
            float x = n.equals("right_arm") ? -5F : n.equals("left_arm") ? 5F : n.equals("right_leg") ? -1.9F : n.equals("left_leg") ? 1.9F : 0F;
            float y = n.endsWith("_arm") ? 2F : n.endsWith("_leg") ? 12F : 0F;
            root.addOrReplaceChild(n, CubeListBuilder.create(), PartPose.offset(x, y, 0F));
        }
        {
        PartDefinition p = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0,32).addBox(-2.000F,-0.200F,-2.000F,4.000F,1.400F,4.000F,new CubeDeformation(0.300F))
            .texOffs(0,32).addBox(-4.000F,1.000F,-2.000F,8.000F,11.000F,4.000F,new CubeDeformation(0.300F))
            .texOffs(0,0).addBox(0.300F,1.500F,-2.800F,4.200F,4.200F,1.200F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-4.500F,1.500F,-2.800F,4.200F,4.200F,1.200F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(0.800F,1.000F,-3.000F,3.600F,1.000F,1.800F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-4.400F,1.000F,-3.000F,3.600F,1.000F,1.800F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(2.800F,2.000F,-3.100F,0.600F,3.200F,0.500F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-3.400F,2.000F,-3.100F,0.600F,3.200F,0.500F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(0.600F,6.500F,-2.600F,3.400F,1.500F,0.900F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-4.000F,6.500F,-2.600F,3.400F,1.500F,0.900F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(0.600F,8.300F,-2.600F,3.000F,1.500F,0.900F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-3.600F,8.300F,-2.600F,3.000F,1.500F,0.900F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(0.600F,10.100F,-2.600F,2.700F,1.500F,0.900F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-3.300F,10.100F,-2.600F,2.700F,1.500F,0.900F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-1.300F,2.700F,-3.300F,2.600F,2.600F,0.500F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-0.350F,1.900F,-3.320F,0.700F,4.200F,0.500F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-2.100F,3.650F,-3.340F,4.200F,0.700F,0.500F,new CubeDeformation(0.000F))
            .texOffs(32,32).addBox(-0.450F,3.550F,-3.500F,0.900F,0.900F,0.400F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-3.000F,2.500F,2.000F,6.000F,6.500F,1.400F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(1.200F,9.000F,2.400F,1.200F,1.000F,0.900F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-2.400F,9.000F,2.400F,1.200F,1.000F,0.900F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-0.650F,10.100F,2.100F,1.300F,1.100F,0.800F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-0.650F,8.550F,2.100F,1.300F,1.100F,0.800F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-0.650F,7.000F,3.200F,1.300F,1.100F,0.800F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-0.650F,5.450F,3.200F,1.300F,1.100F,0.800F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-0.650F,3.900F,3.200F,1.300F,1.100F,0.800F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-0.650F,2.350F,3.200F,1.300F,1.100F,0.800F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(1.000F,1.100F,2.000F,2.900F,1.300F,0.900F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-3.900F,1.100F,2.000F,2.900F,1.300F,0.900F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(2.200F,10.950F,1.950F,1.600F,0.350F,0.500F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-3.800F,10.950F,1.950F,1.600F,0.350F,0.500F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(2.200F,10.200F,1.950F,1.600F,0.350F,0.500F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-3.800F,10.200F,1.950F,1.600F,0.350F,0.500F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(2.200F,9.450F,1.950F,1.600F,0.350F,0.500F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-3.800F,9.450F,1.950F,1.600F,0.350F,0.500F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(2.050F,5.650F,3.300F,0.800F,0.350F,0.350F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-2.850F,5.650F,3.300F,0.800F,0.350F,0.350F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(2.050F,4.650F,3.300F,0.800F,0.350F,0.350F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-2.850F,4.650F,3.300F,0.800F,0.350F,0.350F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(2.050F,3.650F,3.300F,0.800F,0.350F,0.350F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-2.850F,3.650F,3.300F,0.800F,0.350F,0.350F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(3.600F,4.700F,-3.100F,0.400F,0.400F,0.250F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-4.000F,4.700F,-3.100F,0.400F,0.400F,0.250F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(3.600F,2.700F,-3.100F,0.400F,0.400F,0.250F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-4.000F,2.700F,-3.100F,0.400F,0.400F,0.250F,new CubeDeformation(0.000F)),
            PartPose.offset(0F, 0F, 0F));
        p.addOrReplaceChild("flap1",CubeListBuilder.create().texOffs(32,0).addBox(0.800F,0.000F,0.000F,2.700F,6.000F,0.350F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,2.600F,3.650F,0.419F,0F,0F));
        p.addOrReplaceChild("flap2",CubeListBuilder.create().texOffs(32,0).addBox(-3.500F,0.000F,0.000F,2.700F,6.000F,0.350F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,2.600F,3.650F,0.419F,0F,0F));
        p.addOrReplaceChild("flap3",CubeListBuilder.create().texOffs(96,0).addBox(1.000F,5.550F,0.300F,2.300F,0.300F,0.150F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,2.600F,3.650F,0.419F,0F,0F));
        p.addOrReplaceChild("flap4",CubeListBuilder.create().texOffs(96,0).addBox(-3.300F,5.550F,0.300F,2.300F,0.300F,0.150F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,2.600F,3.650F,0.419F,0F,0F));
        p.addOrReplaceChild("flap5",CubeListBuilder.create().texOffs(32,0).addBox(3.500F,0.000F,0.000F,1.500F,3.200F,0.350F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,2.600F,3.650F,0.419F,0F,0F));
        p.addOrReplaceChild("flap6",CubeListBuilder.create().texOffs(32,0).addBox(-5.000F,0.000F,0.000F,1.500F,3.200F,0.350F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,2.600F,3.650F,0.419F,0F,0F));
        p.addOrReplaceChild("flap7",CubeListBuilder.create().texOffs(96,0).addBox(3.700F,2.750F,0.300F,1.100F,0.300F,0.150F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,2.600F,3.650F,0.419F,0F,0F));
        p.addOrReplaceChild("flap8",CubeListBuilder.create().texOffs(96,0).addBox(-4.800F,2.750F,0.300F,1.100F,0.300F,0.150F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,2.600F,3.650F,0.419F,0F,0F));
        }
        {
        PartDefinition p = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(0,0).addBox(-0.400F,-1.600F,-2.600F,4.200F,2.600F,5.200F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(0.000F,-2.200F,-2.000F,3.200F,0.800F,4.000F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(1.000F,-0.400F,-2.900F,2.000F,0.600F,0.300F,new CubeDeformation(0.000F))
            .texOffs(0,32).addBox(-1.000F,0.000F,-2.000F,4.000F,10.000F,4.000F,new CubeDeformation(0.300F))
            .texOffs(96,0).addBox(-0.700F,3.924F,-1.800F,3.200F,0.816F,3.600F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-0.800F,4.740F,-2.000F,3.600F,3.672F,4.000F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-0.300F,5.148F,-2.500F,2.600F,2.856F,0.600F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(0.700F,5.692F,-2.700F,0.600F,1.768F,0.200F,new CubeDeformation(0.000F))
            .texOffs(0,32).addBox(-1.000F,8.412F,-2.000F,4.000F,1.632F,4.000F,new CubeDeformation(0.300F))
            .texOffs(32,0).addBox(-0.200F,8.548F,-1.900F,2.400F,1.088F,0.400F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(0.000F,-1.200F,2.500F,3.000F,1.800F,0.600F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-0.100F,1.408F,1.500F,2.000F,2.040F,0.600F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-0.300F,5.216F,1.900F,2.600F,2.584F,0.700F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(0.200F,7.188F,2.550F,1.600F,0.272F,0.250F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(0.200F,6.474F,2.550F,1.600F,0.272F,0.250F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(0.200F,5.760F,2.550F,1.600F,0.272F,0.250F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(2.750F,5.828F,-1.200F,0.350F,2.720F,2.400F,new CubeDeformation(0.000F)),
            PartPose.offset(5F, 2F, 0F));
        }
        {
        PartDefinition p = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(0,0).addBox(-3.800F,-1.600F,-2.600F,4.200F,2.600F,5.200F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-3.200F,-2.200F,-2.000F,3.200F,0.800F,4.000F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-3.000F,-0.400F,-2.900F,2.000F,0.600F,0.300F,new CubeDeformation(0.000F))
            .texOffs(0,32).addBox(-3.000F,0.000F,-2.000F,4.000F,10.000F,4.000F,new CubeDeformation(0.300F))
            .texOffs(96,0).addBox(-2.500F,3.924F,-1.800F,3.200F,0.816F,3.600F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-2.800F,4.740F,-2.000F,3.600F,3.672F,4.000F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-2.300F,5.148F,-2.500F,2.600F,2.856F,0.600F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-1.300F,5.692F,-2.700F,0.600F,1.768F,0.200F,new CubeDeformation(0.000F))
            .texOffs(0,32).addBox(-2.400F,8.412F,-1.500F,2.800F,1.632F,3.000F,new CubeDeformation(0.300F))
            .texOffs(32,0).addBox(-2.200F,8.548F,-1.900F,2.400F,1.088F,0.400F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-3.000F,-1.200F,2.500F,3.000F,1.800F,0.600F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-1.900F,1.408F,1.500F,2.000F,2.040F,0.600F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-2.300F,5.216F,1.900F,2.600F,2.584F,0.700F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-1.800F,7.188F,2.550F,1.600F,0.272F,0.250F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-1.800F,6.474F,2.550F,1.600F,0.272F,0.250F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-1.800F,5.760F,2.550F,1.600F,0.272F,0.250F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-3.100F,5.828F,-1.200F,0.350F,2.720F,2.400F,new CubeDeformation(0.000F)),
            PartPose.offset(-5F, 2F, 0F));
        }
        root.getChild("right_arm").addOrReplaceChild("pulse", CubeListBuilder.create().texOffs(64, 0).addBox(-2.5F, 6F, -3.6F, 3F, 3F, 1.4F), PartPose.ZERO);
        root.getChild("right_arm").addOrReplaceChild("blade", CubeListBuilder.create().texOffs(32, 0).addBox(-4.2F, 5F, -0.5F, 1F, 12F, 1F), PartPose.ZERO);
        root.getChild("left_arm").addOrReplaceChild("pulse", CubeListBuilder.create().texOffs(64, 0).addBox(-0.5F, 6F, -3.6F, 3F, 3F, 1.4F), PartPose.ZERO);
        root.getChild("left_arm").addOrReplaceChild("blade", CubeListBuilder.create().texOffs(32, 0).addBox(3.2F, 5F, -0.5F, 1F, 12F, 1F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }
    public static LayerDefinition legs() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition root = mesh.getRoot();
        for (String n : new String[]{"head","hat","body","right_arm","left_arm","right_leg","left_leg"}) {
            float x = n.equals("right_arm") ? -5F : n.equals("left_arm") ? 5F : n.equals("right_leg") ? -1.9F : n.equals("left_leg") ? 1.9F : 0F;
            float y = n.endsWith("_arm") ? 2F : n.endsWith("_leg") ? 12F : 0F;
            root.addOrReplaceChild(n, CubeListBuilder.create(), PartPose.offset(x, y, 0F));
        }
        {
        PartDefinition p = root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(96,0).addBox(-4.200F,11.500F,-2.300F,8.400F,0.900F,4.600F,new CubeDeformation(0.000F)),
            PartPose.offset(0F, 0F, 0F));
        }
        {
        PartDefinition p = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(0,0).addBox(-1.500F,0.400F,-2.100F,4.000F,1.600F,4.200F,new CubeDeformation(0.000F))
            .texOffs(0,32).addBox(-1.900F,2.000F,-2.000F,4.000F,3.400F,4.000F,new CubeDeformation(0.300F))
            .texOffs(32,0).addBox(-1.000F,1.900F,-2.400F,2.800F,3.200F,0.700F,new CubeDeformation(0.300F))
            .texOffs(96,0).addBox(-1.100F,5.200F,-2.600F,3.000F,1.600F,4.200F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-1.500F,6.800F,-2.000F,3.800F,3.400F,4.000F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-0.700F,6.900F,-2.500F,2.200F,3.000F,0.600F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(0.100F,7.400F,-2.700F,0.600F,2.000F,0.200F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-1.700F,10.200F,-3.200F,4.200F,1.800F,5.400F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-1.300F,10.800F,-3.800F,3.400F,1.000F,0.700F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-1.100F,0.600F,2.000F,3.000F,1.200F,0.700F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-0.900F,2.200F,1.700F,2.600F,2.800F,0.700F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(0.100F,2.600F,2.350F,0.500F,2.000F,0.250F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-1.000F,7.000F,1.900F,2.800F,2.600F,0.900F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-0.400F,9.600F,2.000F,1.600F,0.800F,0.700F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-0.900F,10.500F,2.100F,2.600F,1.200F,0.800F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-0.600F,4.350F,-2.550F,0.350F,0.350F,0.200F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-0.600F,2.450F,-2.550F,0.350F,0.350F,0.200F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(2.250F,7.300F,-1.000F,0.350F,2.400F,2.000F,new CubeDeformation(0.000F)),
            PartPose.offset(1.9F, 12F, 0F));
        p.addOrReplaceChild("flap9",CubeListBuilder.create().texOffs(0,0).addBox(-0.900F,0.000F,0.000F,2.600F,2.200F,0.350F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,6.800F,3.050F,0.559F,0F,0F));
        p.addOrReplaceChild("flap11",CubeListBuilder.create().texOffs(96,0).addBox(-0.700F,1.750F,0.300F,2.200F,0.300F,0.150F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,6.800F,3.050F,0.559F,0F,0F));
        }
        {
        PartDefinition p = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(0,0).addBox(-2.500F,0.400F,-2.100F,4.000F,1.600F,4.200F,new CubeDeformation(0.000F))
            .texOffs(0,32).addBox(-2.100F,2.000F,-2.000F,4.000F,3.400F,4.000F,new CubeDeformation(0.300F))
            .texOffs(32,0).addBox(-1.800F,1.900F,-2.400F,2.800F,3.200F,0.700F,new CubeDeformation(0.300F))
            .texOffs(96,0).addBox(-1.900F,5.200F,-2.600F,3.000F,1.600F,4.200F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-2.300F,6.800F,-2.000F,3.800F,3.400F,4.000F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-1.500F,6.900F,-2.500F,2.200F,3.000F,0.600F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-0.700F,7.400F,-2.700F,0.600F,2.000F,0.200F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-2.500F,10.200F,-3.200F,4.200F,1.800F,5.400F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-2.100F,10.800F,-3.800F,3.400F,1.000F,0.700F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-1.900F,0.600F,2.000F,3.000F,1.200F,0.700F,new CubeDeformation(0.000F))
            .texOffs(0,0).addBox(-1.700F,2.200F,1.700F,2.600F,2.800F,0.700F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-0.600F,2.600F,2.350F,0.500F,2.000F,0.250F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-1.800F,7.000F,1.900F,2.800F,2.600F,0.900F,new CubeDeformation(0.000F))
            .texOffs(64,0).addBox(-1.200F,9.600F,2.000F,1.600F,0.800F,0.700F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(-1.700F,10.500F,2.100F,2.600F,1.200F,0.800F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(0.250F,4.350F,-2.550F,0.350F,0.350F,0.200F,new CubeDeformation(0.000F))
            .texOffs(96,0).addBox(0.250F,2.450F,-2.550F,0.350F,0.350F,0.200F,new CubeDeformation(0.000F))
            .texOffs(32,0).addBox(-2.600F,7.300F,-1.000F,0.350F,2.400F,2.000F,new CubeDeformation(0.000F)),
            PartPose.offset(-1.9F, 12F, 0F));
        p.addOrReplaceChild("flap10",CubeListBuilder.create().texOffs(0,0).addBox(-1.700F,0.000F,0.000F,2.600F,2.200F,0.350F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,6.800F,3.050F,0.559F,0F,0F));
        p.addOrReplaceChild("flap12",CubeListBuilder.create().texOffs(96,0).addBox(-1.500F,1.750F,0.300F,2.200F,0.300F,0.150F,new CubeDeformation(0.000F)),PartPose.offsetAndRotation(0F,6.800F,3.050F,0.559F,0F,0F));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }
    public static LayerDefinition feet() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0F);
        PartDefinition root = mesh.getRoot();
        for (String n : new String[]{"head","hat","body","right_arm","left_arm","right_leg","left_leg"}) {
            float x = n.equals("right_arm") ? -5F : n.equals("left_arm") ? 5F : n.equals("right_leg") ? -1.9F : n.equals("left_leg") ? 1.9F : 0F;
            float y = n.endsWith("_arm") ? 2F : n.endsWith("_leg") ? 12F : 0F;
            root.addOrReplaceChild(n, CubeListBuilder.create(), PartPose.offset(x, y, 0F));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }
}
