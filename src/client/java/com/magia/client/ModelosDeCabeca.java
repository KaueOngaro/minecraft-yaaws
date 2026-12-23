package com.magia.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.BipedEntityModel;

/**
 * Modelos 3D dos itens de cabeça. Cada peça é filha da cabeça (frente = -z, cima = -y).
 * Arquivo gerado por script junto com as texturas em textures/entity/c/ (o mapa UV de cada peça casa com elas).
 */
final class ModelosDeCabeca {
	private ModelosDeCabeca() {
	}

	/** chapeu_do_necromante */
	static TexturedModelData chapeuDoNecromante() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("aba", ModelPartBuilder.create().uv(0, 16).cuboid(-7f, -6.4f, -7f, 14, 1, 14), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("base", ModelPartBuilder.create().uv(0, 31).cuboid(-4.6f, -10.2f, -4.6f, 9, 4, 9), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("caveira", ModelPartBuilder.create().uv(36, 31).cuboid(-1.5f, -9.2f, -5.25f, 3, 3, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("cone0", ModelPartBuilder.create().uv(0, 44).cuboid(-3.5f, -3f, -3.5f, 7, 3, 7), ModelTransform.of(0f, -10.0f, 0f, -0.06f, 0f, 0f));
		c.addChild("cone1", ModelPartBuilder.create().uv(28, 44).cuboid(-2.5f, -3f, -2.5f, 5, 3, 5), ModelTransform.of(0f, -12.695f, 0.162f, -0.2f, 0f, 0f));
		c.addChild("cone2", ModelPartBuilder.create().uv(48, 44).cuboid(-2.0f, -2f, -2.0f, 4, 2, 4), ModelTransform.of(0f, -15.341f, 0.698f, -0.42f, 0f, 0f));
		c.addChild("cone3", ModelPartBuilder.create().uv(0, 54).cuboid(-1.5f, -2f, -1.5f, 3, 2, 3), ModelTransform.of(0f, -16.894f, 1.392f, -0.7f, 0f, 0f));
		c.addChild("cone4", ModelPartBuilder.create().uv(12, 54).cuboid(-1.0f, -2f, -1.0f, 2, 2, 2), ModelTransform.of(0f, -18.194f, 2.487f, -1.0f, 0f, 0f));
		c.addChild("cone5", ModelPartBuilder.create().uv(20, 54).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(0f, -19.112f, 3.917f, -1.35f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** coroa_ignea */
	static TexturedModelData coroaIgnea() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
		ModelPartData chama0 = c.addChild("chama0", ModelPartBuilder.create(), ModelTransform.of(0f, -8.6f, -4.5f, 0.16f, 0f, 0f));
		ModelPartData chama1 = c.addChild("chama1", ModelPartBuilder.create(), ModelTransform.of(2.9f, -8.6f, -4.4f, 0.16f, 0f, 0f));
		ModelPartData chama2 = c.addChild("chama2", ModelPartBuilder.create(), ModelTransform.of(4.4f, -8.6f, -4.4f, 0.16f, -0.785f, 0f));
		ModelPartData chama3 = c.addChild("chama3", ModelPartBuilder.create(), ModelTransform.of(4.5f, -8.6f, -1.5f, 0.16f, -1.571f, 0f));
		ModelPartData chama4 = c.addChild("chama4", ModelPartBuilder.create(), ModelTransform.of(4.5f, -8.6f, 1.6f, 0.16f, -1.571f, 0f));
		ModelPartData chama5 = c.addChild("chama5", ModelPartBuilder.create(), ModelTransform.of(4.4f, -8.6f, 4.4f, 0.16f, -2.356f, 0f));
		ModelPartData chama6 = c.addChild("chama6", ModelPartBuilder.create(), ModelTransform.of(2.2f, -8.6f, 4.5f, 0.16f, 3.142f, 0f));
		ModelPartData chama7 = c.addChild("chama7", ModelPartBuilder.create(), ModelTransform.of(-2.2f, -8.6f, 4.5f, 0.16f, 3.142f, 0f));
		ModelPartData chama8 = c.addChild("chama8", ModelPartBuilder.create(), ModelTransform.of(-4.4f, -8.6f, 4.4f, 0.16f, 2.356f, 0f));
		ModelPartData chama9 = c.addChild("chama9", ModelPartBuilder.create(), ModelTransform.of(-4.5f, -8.6f, 1.6f, 0.16f, 1.571f, 0f));
		ModelPartData chama10 = c.addChild("chama10", ModelPartBuilder.create(), ModelTransform.of(-4.5f, -8.6f, -1.5f, 0.16f, 1.571f, 0f));
		ModelPartData chama11 = c.addChild("chama11", ModelPartBuilder.create(), ModelTransform.of(-4.4f, -8.6f, -4.4f, 0.16f, 0.785f, 0f));
		ModelPartData chama12 = c.addChild("chama12", ModelPartBuilder.create(), ModelTransform.of(-2.9f, -8.6f, -4.4f, 0.16f, 0f, 0f));
		c.addChild("p0", ModelPartBuilder.create().uv(36, 18).cuboid(-5f, -8.75f, -4.975f, 10, 2, 1, new Dilation(-0.05f, -0.05f, -0.025f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p1", ModelPartBuilder.create().uv(0, 19).cuboid(-5f, -8.75f, 3.975f, 10, 2, 1, new Dilation(-0.015f, -0.015f, 0.01f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p2", ModelPartBuilder.create().uv(0, 0).cuboid(3.975f, -8.75f, -4f, 1, 2, 8, new Dilation(-0.005f, -0.03f, 0.02f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p3", ModelPartBuilder.create().uv(18, 0).cuboid(-4.975f, -8.75f, -4f, 1, 2, 8, new Dilation(-0.02f, -0.045f, 0.005f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p4", ModelPartBuilder.create().uv(32, 27).cuboid(-5f, -9.2f, -4.98f, 10, 1, 1, new Dilation(0.17f, -0.16f, 0.19f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p5", ModelPartBuilder.create().uv(0, 28).cuboid(-5f, -9.2f, 3.98f, 10, 1, 1, new Dilation(0.155f, -0.175f, 0.175f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p6", ModelPartBuilder.create().uv(36, 0).cuboid(3.98f, -9.2f, -4f, 1, 1, 8, new Dilation(0.16f, -0.19f, -0.16f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p7", ModelPartBuilder.create().uv(36, 9).cuboid(-4.98f, -9.2f, -4f, 1, 1, 8, new Dilation(0.195f, -0.155f, -0.125f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p8", ModelPartBuilder.create().uv(22, 29).cuboid(-5f, -7.325f, -5.03f, 10, 1, 1, new Dilation(0.16f, -0.195f, 0.13f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p9", ModelPartBuilder.create().uv(0, 30).cuboid(-5f, -7.325f, 4.03f, 10, 1, 1, new Dilation(0.145f, -0.21f, 0.115f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p10", ModelPartBuilder.create().uv(0, 10).cuboid(4.03f, -7.325f, -4f, 1, 1, 8, new Dilation(0.1f, -0.225f, -0.07f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p11", ModelPartBuilder.create().uv(18, 10).cuboid(-5.03f, -7.325f, -4f, 1, 1, 8, new Dilation(0.135f, -0.19f, -0.035f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama0.addChild("p12", ModelPartBuilder.create().uv(58, 25).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.22f, 0.12f, 0.14f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama0.addChild("p13", ModelPartBuilder.create().uv(54, 4).cuboid(-1f, -2.706f, -0.5f, 2, 3, 1, new Dilation(-0.045f, 0.211f, 0.005f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama0.addChild("p14", ModelPartBuilder.create().uv(60, 4).cuboid(-0.62f, -4.692f, -0.5f, 1, 3, 1, new Dilation(0.224f, -0.06f, -0.08f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama0.addChild("p15", ModelPartBuilder.create().uv(18, 22).cuboid(-0.8f, -5.724f, -0.5f, 1, 2, 1, new Dilation(-0.095f, 0.201f, -0.215f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama0.addChild("p16", ModelPartBuilder.create().uv(60, 8).cuboid(-1.332f, -3.712f, -0.5f, 1, 3, 1, new Dilation(-0.19f, -0.23f, -0.19f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama1.addChild("p17", ModelPartBuilder.create().uv(54, 27).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.245f, 0.145f, 0.165f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama1.addChild("p18", ModelPartBuilder.create().uv(58, 16).cuboid(-1f, -1.686f, -0.5f, 2, 2, 1, new Dilation(-0.02f, 0.216f, 0.03f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama1.addChild("p19", ModelPartBuilder.create().uv(22, 22).cuboid(-0.38f, -3.052f, -0.5f, 1, 2, 1, new Dilation(0.199f, -0.085f, -0.105f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama1.addChild("p20", ModelPartBuilder.create().uv(26, 22).cuboid(-0.2f, -4.144f, -0.5f, 1, 2, 1, new Dilation(-0.12f, -0.244f, -0.24f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama1.addChild("p21", ModelPartBuilder.create().uv(30, 22).cuboid(0.332f, -2.422f, -0.5f, 1, 2, 1, new Dilation(-0.165f, -0.155f, -0.165f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama2.addChild("p22", ModelPartBuilder.create().uv(44, 29).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.02f, 0.12f, 0.14f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama2.addChild("p23", ModelPartBuilder.create().uv(22, 19).cuboid(-1f, -1.374f, -0.5f, 2, 2, 1, new Dilation(-0.245f, -0.121f, 0.005f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama2.addChild("p24", ModelPartBuilder.create().uv(6, 32).cuboid(-0.62f, -1.868f, -0.5f, 1, 1, 1, new Dilation(0.08f, 0.14f, -0.08f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama2.addChild("p25", ModelPartBuilder.create().uv(10, 32).cuboid(-0.8f, -2.696f, -0.5f, 1, 1, 1, new Dilation(-0.175f, 0.029f, -0.215f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama3.addChild("p26", ModelPartBuilder.create().uv(50, 29).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.21f, 0.11f, 0.13f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama3.addChild("p27", ModelPartBuilder.create().uv(54, 8).cuboid(-1f, -2.29f, -0.5f, 2, 3, 1, new Dilation(-0.005f, -0.165f, 0.045f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama3.addChild("p28", ModelPartBuilder.create().uv(58, 22).cuboid(-0.38f, -3.28f, -0.5f, 1, 2, 1, new Dilation(0.214f, 0.03f, -0.09f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama3.addChild("p29", ModelPartBuilder.create().uv(34, 24).cuboid(-0.2f, -4.46f, -0.5f, 1, 2, 1, new Dilation(-0.105f, -0.145f, -0.225f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama3.addChild("p30", ModelPartBuilder.create().uv(38, 24).cuboid(0.332f, -2.58f, -0.5f, 1, 2, 1, new Dilation(-0.2f, -0.1f, -0.2f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama4.addChild("p31", ModelPartBuilder.create().uv(56, 29).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.235f, 0.135f, 0.155f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama4.addChild("p32", ModelPartBuilder.create().uv(28, 19).cuboid(-1f, -1.582f, -0.5f, 2, 2, 1, new Dilation(-0.03f, 0.102f, 0.02f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama4.addChild("p33", ModelPartBuilder.create().uv(42, 24).cuboid(-0.62f, -2.824f, -0.5f, 1, 2, 1, new Dilation(0.189f, -0.195f, -0.115f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama4.addChild("p34", ModelPartBuilder.create().uv(14, 32).cuboid(-0.8f, -3.328f, -0.5f, 1, 1, 1, new Dilation(-0.08f, 0.212f, -0.2f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama4.addChild("p35", ModelPartBuilder.create().uv(18, 32).cuboid(-1.332f, -1.764f, -0.5f, 1, 1, 1, new Dilation(-0.175f, 0.245f, -0.175f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama5.addChild("p36", ModelPartBuilder.create().uv(22, 31).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.01f, 0.11f, 0.13f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama5.addChild("p37", ModelPartBuilder.create().uv(58, 19).cuboid(-1f, -1.426f, -0.5f, 2, 2, 1, new Dilation(-0.205f, -0.029f, 0.045f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama5.addChild("p38", ModelPartBuilder.create().uv(22, 33).cuboid(-0.38f, -1.982f, -0.5f, 1, 1, 1, new Dilation(0.07f, 0.18f, -0.09f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama5.addChild("p39", ModelPartBuilder.create().uv(26, 33).cuboid(-0.2f, -2.854f, -0.5f, 1, 1, 1, new Dilation(-0.185f, 0.061f, -0.225f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama6.addChild("p40", ModelPartBuilder.create().uv(28, 31).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.2f, 0.1f, 0.12f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama6.addChild("p41", ModelPartBuilder.create().uv(34, 21).cuboid(-1f, -1.634f, -0.5f, 2, 2, 1, new Dilation(-0.015f, 0.169f, 0.035f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama6.addChild("p42", ModelPartBuilder.create().uv(46, 24).cuboid(-0.62f, -2.938f, -0.5f, 1, 2, 1, new Dilation(0.204f, -0.13f, -0.1f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama6.addChild("p43", ModelPartBuilder.create().uv(30, 33).cuboid(-0.8f, -3.486f, -0.5f, 1, 1, 1, new Dilation(-0.115f, 0.219f, -0.235f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama6.addChild("p44", ModelPartBuilder.create().uv(50, 24).cuboid(-1.332f, -2.343f, -0.5f, 1, 2, 1, new Dilation(-0.16f, -0.195f, -0.16f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama7.addChild("p45", ModelPartBuilder.create().uv(34, 31).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.225f, 0.125f, 0.145f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama7.addChild("p46", ModelPartBuilder.create().uv(40, 21).cuboid(-1f, -1.634f, -0.5f, 2, 2, 1, new Dilation(-0.04f, 0.144f, 0.01f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama7.addChild("p47", ModelPartBuilder.create().uv(54, 24).cuboid(-0.38f, -2.938f, -0.5f, 1, 2, 1, new Dilation(0.229f, -0.105f, -0.075f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama7.addChild("p48", ModelPartBuilder.create().uv(34, 33).cuboid(-0.2f, -3.486f, -0.5f, 1, 1, 1, new Dilation(-0.09f, 0.244f, -0.21f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama7.addChild("p49", ModelPartBuilder.create().uv(0, 25).cuboid(0.332f, -2.343f, -0.5f, 1, 2, 1, new Dilation(-0.185f, -0.22f, -0.185f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama8.addChild("p50", ModelPartBuilder.create().uv(40, 31).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0f, 0.1f, 0.12f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama8.addChild("p51", ModelPartBuilder.create().uv(46, 21).cuboid(-1f, -1.426f, -0.5f, 2, 2, 1, new Dilation(-0.215f, -0.039f, 0.035f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama8.addChild("p52", ModelPartBuilder.create().uv(38, 33).cuboid(-0.62f, -1.982f, -0.5f, 1, 1, 1, new Dilation(0.06f, 0.17f, -0.1f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama8.addChild("p53", ModelPartBuilder.create().uv(42, 33).cuboid(-0.8f, -2.854f, -0.5f, 1, 1, 1, new Dilation(-0.195f, 0.051f, -0.235f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama9.addChild("p54", ModelPartBuilder.create().uv(46, 31).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.24f, 0.14f, 0.16f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama9.addChild("p55", ModelPartBuilder.create().uv(52, 21).cuboid(-1f, -1.582f, -0.5f, 2, 2, 1, new Dilation(-0.025f, 0.107f, 0.025f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama9.addChild("p56", ModelPartBuilder.create().uv(4, 25).cuboid(-0.38f, -2.824f, -0.5f, 1, 2, 1, new Dilation(0.194f, -0.19f, -0.11f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama9.addChild("p57", ModelPartBuilder.create().uv(46, 33).cuboid(-0.2f, -3.328f, -0.5f, 1, 1, 1, new Dilation(-0.075f, 0.217f, -0.195f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama9.addChild("p58", ModelPartBuilder.create().uv(50, 33).cuboid(0.332f, -1.764f, -0.5f, 1, 1, 1, new Dilation(-0.17f, 0.25f, -0.17f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama10.addChild("p59", ModelPartBuilder.create().uv(52, 31).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.215f, 0.115f, 0.135f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama10.addChild("p60", ModelPartBuilder.create().uv(54, 12).cuboid(-1f, -2.29f, -0.5f, 2, 3, 1, new Dilation(-0.05f, -0.21f, 0f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama10.addChild("p61", ModelPartBuilder.create().uv(8, 25).cuboid(-0.62f, -3.28f, -0.5f, 1, 2, 1, new Dilation(0.219f, 0.035f, -0.085f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama10.addChild("p62", ModelPartBuilder.create().uv(12, 25).cuboid(-0.8f, -4.46f, -0.5f, 1, 2, 1, new Dilation(-0.1f, -0.14f, -0.22f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama10.addChild("p63", ModelPartBuilder.create().uv(16, 25).cuboid(-1.332f, -2.58f, -0.5f, 1, 2, 1, new Dilation(-0.195f, -0.095f, -0.195f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama11.addChild("p64", ModelPartBuilder.create().uv(58, 31).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.04f, 0.14f, 0.16f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama11.addChild("p65", ModelPartBuilder.create().uv(0, 22).cuboid(-1f, -1.374f, -0.5f, 2, 2, 1, new Dilation(-0.225f, -0.101f, 0.025f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama11.addChild("p66", ModelPartBuilder.create().uv(54, 33).cuboid(-0.38f, -1.868f, -0.5f, 1, 1, 1, new Dilation(0.05f, 0.11f, -0.11f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama11.addChild("p67", ModelPartBuilder.create().uv(58, 33).cuboid(-0.2f, -2.696f, -0.5f, 1, 1, 1, new Dilation(-0.155f, 0.049f, -0.195f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama12.addChild("p68", ModelPartBuilder.create().uv(0, 32).cuboid(-1f, -0.9f, -0.5f, 2, 1, 1, new Dilation(0.23f, 0.13f, 0.15f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama12.addChild("p69", ModelPartBuilder.create().uv(6, 22).cuboid(-1f, -1.686f, -0.5f, 2, 2, 1, new Dilation(-0.035f, 0.201f, 0.015f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama12.addChild("p70", ModelPartBuilder.create().uv(20, 25).cuboid(-0.62f, -3.052f, -0.5f, 1, 2, 1, new Dilation(0.184f, -0.1f, -0.12f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama12.addChild("p71", ModelPartBuilder.create().uv(24, 25).cuboid(-0.8f, -4.144f, -0.5f, 1, 2, 1, new Dilation(-0.085f, -0.209f, -0.205f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		chama12.addChild("p72", ModelPartBuilder.create().uv(28, 25).cuboid(-1.332f, -2.422f, -0.5f, 1, 2, 1, new Dilation(-0.18f, -0.17f, -0.18f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p73", ModelPartBuilder.create().uv(54, 0).cuboid(-1.5f, -9.3f, -5.65f, 3, 3, 1, new Dilation(-0.095f, -0.195f, -0.145f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p74", ModelPartBuilder.create().uv(12, 22).cuboid(-1f, -8.8f, -6.05f, 2, 2, 1, new Dilation(-0.06f, -0.16f, -0.16f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p75", ModelPartBuilder.create().uv(0, 34).cuboid(-3.3f, -8.25f, -5.5f, 1, 1, 1, new Dilation(-0.075f, -0.075f, -0.275f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p76", ModelPartBuilder.create().uv(4, 34).cuboid(-3.3f, -8.25f, 4.5f, 1, 1, 1, new Dilation(-0.09f, -0.09f, -0.29f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p77", ModelPartBuilder.create().uv(8, 34).cuboid(2.3f, -8.25f, -5.5f, 1, 1, 1, new Dilation(-0.055f, -0.055f, -0.255f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p78", ModelPartBuilder.create().uv(12, 34).cuboid(2.3f, -8.25f, 4.5f, 1, 1, 1, new Dilation(-0.07f, -0.07f, -0.27f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p79", ModelPartBuilder.create().uv(16, 34).cuboid(4.5f, -8.25f, -0.5f, 1, 1, 1, new Dilation(-0.285f, -0.085f, -0.085f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p80", ModelPartBuilder.create().uv(20, 35).cuboid(-5.5f, -8.25f, -0.5f, 1, 1, 1, new Dilation(-0.3f, -0.1f, -0.1f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** elmo_das_mares */
	static TexturedModelData elmoDasMares() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("casca", ModelPartBuilder.create().uv(0, 16).cuboid(-4.5f, -8.5f, -4.5f, 9, 9, 9), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("crista", ModelPartBuilder.create().uv(36, 16).cuboid(-0.5f, -12f, -3.5f, 1, 4, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("sobrancelha", ModelPartBuilder.create().uv(0, 34).cuboid(-4.5f, -6.3f, -5.7f, 9, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aleta_e", ModelPartBuilder.create().uv(20, 34).cuboid(-1f, -3f, 0f, 1, 3, 4), ModelTransform.of(-4.6f, -4.5f, -1f, 0f, 0.35f, -0.35f));
		c.addChild("aleta_d", ModelPartBuilder.create().uv(30, 34).cuboid(0f, -3f, 0f, 1, 3, 4), ModelTransform.of(4.6f, -4.5f, -1f, 0f, -0.35f, 0.35f));
		c.addChild("perola", ModelPartBuilder.create().uv(40, 34).cuboid(-1f, -9.2f, -5.8f, 2, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** capuz_dos_ventos */
	static TexturedModelData capuzDosVentos() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("casca", ModelPartBuilder.create().uv(0, 16).cuboid(-4.5f, -8.5f, -4.5f, 9, 9, 9), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aba", ModelPartBuilder.create().uv(36, 16).cuboid(-4.5f, -9.3f, -5.7f, 9, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("cauda", ModelPartBuilder.create().uv(0, 34).cuboid(-2f, -1f, 0f, 4, 4, 2), ModelTransform.of(0f, -5f, 4.3f, 0.5f, 0f, 0f));
		c.addChild("asa_e", ModelPartBuilder.create().uv(12, 34).cuboid(-1f, -5f, 0f, 1, 5, 6), ModelTransform.of(-4.6f, -5.5f, -0.5f, 0.2f, -0.35f, -0.3f));
		c.addChild("asa_d", ModelPartBuilder.create().uv(26, 34).cuboid(0f, -5f, 0f, 1, 5, 6), ModelTransform.of(4.6f, -5.5f, -0.5f, 0.2f, 0.35f, 0.3f));
		c.addChild("broche", ModelPartBuilder.create().uv(40, 34).cuboid(-1f, -0.5f, -5.6f, 2, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** elmo_de_pedra */
	static TexturedModelData elmoDePedra() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("casca", ModelPartBuilder.create().uv(0, 16).cuboid(-4.5f, -8.5f, -4.5f, 9, 9, 9), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("musgo", ModelPartBuilder.create().uv(0, 34).cuboid(-4.5f, -9.4f, -4.5f, 9, 1, 9), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("sobrancelha", ModelPartBuilder.create().uv(36, 34).cuboid(-5f, -6.6f, -6.0f, 10, 2, 2), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("chifre_e", ModelPartBuilder.create().uv(0, 44).cuboid(-1f, -3f, -1f, 2, 3, 2), ModelTransform.of(-4.8f, -6.5f, 0f, 0f, 0f, -0.55f));
		c.addChild("chifre_d", ModelPartBuilder.create().uv(8, 44).cuboid(-1f, -3f, -1f, 2, 3, 2), ModelTransform.of(4.8f, -6.5f, 0f, 0f, 0f, 0.55f));
		c.addChild("cristal", ModelPartBuilder.create().uv(16, 44).cuboid(-1f, -3f, -1f, 2, 3, 2), ModelTransform.of(0f, -9.2f, 0f, 0f, 0.78f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** coroa_da_tempestade */
	static TexturedModelData coroaDaTempestade() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().addChild("head", ModelPartBuilder.create(), ModelTransform.NONE);
		ModelPartData raio0 = c.addChild("raio0", ModelPartBuilder.create(), ModelTransform.of(0f, -8.6f, -4.5f, 0.1f, 0f, 0f));
		ModelPartData raio1 = c.addChild("raio1", ModelPartBuilder.create(), ModelTransform.of(3f, -8.6f, -4.4f, 0.1f, 0f, 0f));
		ModelPartData raio2 = c.addChild("raio2", ModelPartBuilder.create(), ModelTransform.of(4.5f, -8.6f, -1.2f, 0.1f, -1.571f, 0f));
		ModelPartData raio3 = c.addChild("raio3", ModelPartBuilder.create(), ModelTransform.of(4.5f, -8.6f, 2.2f, 0.1f, -1.571f, 0f));
		ModelPartData raio4 = c.addChild("raio4", ModelPartBuilder.create(), ModelTransform.of(2.4f, -8.6f, 4.5f, 0.1f, 3.142f, 0f));
		ModelPartData raio5 = c.addChild("raio5", ModelPartBuilder.create(), ModelTransform.of(-2.4f, -8.6f, 4.5f, 0.1f, 3.142f, 0f));
		ModelPartData raio6 = c.addChild("raio6", ModelPartBuilder.create(), ModelTransform.of(-4.5f, -8.6f, 2.2f, 0.1f, 1.571f, 0f));
		ModelPartData raio7 = c.addChild("raio7", ModelPartBuilder.create(), ModelTransform.of(-4.5f, -8.6f, -1.2f, 0.1f, 1.571f, 0f));
		ModelPartData raio8 = c.addChild("raio8", ModelPartBuilder.create(), ModelTransform.of(-3f, -8.6f, -4.4f, 0.1f, 0f, 0f));
		c.addChild("p0", ModelPartBuilder.create().uv(16, 22).cuboid(-5f, -8.75f, -4.975f, 10, 2, 1, new Dilation(-0.05f, -0.05f, -0.025f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p1", ModelPartBuilder.create().uv(38, 22).cuboid(-5f, -8.75f, 3.975f, 10, 2, 1, new Dilation(-0.015f, -0.015f, 0.01f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p2", ModelPartBuilder.create().uv(0, 0).cuboid(3.975f, -8.75f, -4f, 1, 2, 8, new Dilation(-0.005f, -0.03f, 0.02f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p3", ModelPartBuilder.create().uv(18, 0).cuboid(-4.975f, -8.75f, -4f, 1, 2, 8, new Dilation(-0.02f, -0.045f, 0.005f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p4", ModelPartBuilder.create().uv(14, 25).cuboid(-5f, -9.2f, -4.98f, 10, 1, 1, new Dilation(0.17f, -0.16f, 0.19f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p5", ModelPartBuilder.create().uv(36, 25).cuboid(-5f, -9.2f, 3.98f, 10, 1, 1, new Dilation(0.155f, -0.175f, 0.175f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p6", ModelPartBuilder.create().uv(36, 0).cuboid(3.98f, -9.2f, -4f, 1, 1, 8, new Dilation(0.16f, -0.19f, -0.16f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p7", ModelPartBuilder.create().uv(36, 9).cuboid(-4.98f, -9.2f, -4f, 1, 1, 8, new Dilation(0.195f, -0.155f, -0.125f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p8", ModelPartBuilder.create().uv(0, 27).cuboid(-5f, -7.325f, -5.03f, 10, 1, 1, new Dilation(0.16f, -0.195f, 0.13f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p9", ModelPartBuilder.create().uv(22, 27).cuboid(-5f, -7.325f, 4.03f, 10, 1, 1, new Dilation(0.145f, -0.21f, 0.115f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p10", ModelPartBuilder.create().uv(0, 10).cuboid(4.03f, -7.325f, -4f, 1, 1, 8, new Dilation(0.1f, -0.225f, -0.07f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p11", ModelPartBuilder.create().uv(18, 10).cuboid(-5.03f, -7.325f, -4f, 1, 1, 8, new Dilation(0.135f, -0.19f, -0.035f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio0.addChild("p12", ModelPartBuilder.create().uv(58, 25).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.08f, 0.095f, 0.14f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio0.addChild("p13", ModelPartBuilder.create().uv(54, 0).cuboid(-0.5f, -3.625f, -0.5f, 1, 4, 1, new Dilation(0.068f, 0.13f, -0.135f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0.32f));
		raio0.addChild("p14", ModelPartBuilder.create().uv(44, 27).cuboid(-1.5f, -4.062f, -0.5f, 3, 1, 1, new Dilation(0.115f, 0.103f, -0.08f)), ModelTransform.of(0.525f, 0f, 0f, 0f, 0f, 0.12f));
		raio0.addChild("p15", ModelPartBuilder.create().uv(58, 0).cuboid(-0.5f, -3.725f, -0.5f, 1, 4, 1, new Dilation(-0.003f, 0.05f, -0.155f)), ModelTransform.of(-0.225f, -3.525f, 0f, 0f, 0f, 0.32f));
		raio0.addChild("p16", ModelPartBuilder.create().uv(60, 21).cuboid(-0.5f, -1.675f, -0.5f, 1, 2, 1, new Dilation(-0.22f, -0.015f, -0.25f)), ModelTransform.of(0.93f, -6.975f, 0f, 0f, 0f, 0.32f));
		raio1.addChild("p17", ModelPartBuilder.create().uv(52, 27).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.055f, 0.12f, 0.165f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio1.addChild("p18", ModelPartBuilder.create().uv(54, 9).cuboid(-0.5f, -2.438f, -0.5f, 1, 3, 1, new Dilation(-0.114f, -0.033f, -0.11f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0.32f));
		raio1.addChild("p19", ModelPartBuilder.create().uv(58, 27).cuboid(-1f, -2.756f, -0.5f, 2, 1, 1, new Dilation(0.012f, -0.129f, -0.105f)), ModelTransform.of(0.332f, 0f, 0f, 0f, 0f, 0.12f));
		raio1.addChild("p20", ModelPartBuilder.create().uv(58, 9).cuboid(-0.5f, -2.593f, -0.5f, 1, 3, 1, new Dilation(-0.201f, -0.218f, -0.18f)), ModelTransform.of(-0.142f, -2.232f, 0f, 0f, 0f, 0.32f));
		raio1.addChild("p21", ModelPartBuilder.create().uv(60, 29).cuboid(-0.5f, -0.927f, -0.5f, 1, 1, 1, new Dilation(-0.294f, 0.152f, -0.225f)), ModelTransform.of(0.589f, -4.418f, 0f, 0f, 0f, 0.32f));
		raio2.addChild("p22", ModelPartBuilder.create().uv(0, 29).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.08f, 0.095f, 0.14f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio2.addChild("p23", ModelPartBuilder.create().uv(54, 13).cuboid(-0.5f, -2.562f, -0.5f, 1, 3, 1, new Dilation(-0.101f, 0.068f, -0.135f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0.32f));
		raio2.addChild("p24", ModelPartBuilder.create().uv(6, 29).cuboid(-1f, -2.994f, -0.5f, 2, 1, 1, new Dilation(0.143f, -0.066f, -0.08f)), ModelTransform.of(0.367f, 0f, 0f, 0f, 0f, 0.12f));
		raio2.addChild("p25", ModelPartBuilder.create().uv(58, 13).cuboid(-0.5f, -2.707f, -0.5f, 1, 3, 1, new Dilation(-0.144f, -0.057f, -0.155f)), ModelTransform.of(-0.158f, -2.468f, 0f, 0f, 0f, 0.32f));
		raio2.addChild("p26", ModelPartBuilder.create().uv(24, 31).cuboid(-0.5f, -0.973f, -0.5f, 1, 1, 1, new Dilation(-0.301f, 0.193f, -0.25f)), ModelTransform.of(0.651f, -4.883f, 0f, 0f, 0f, 0.32f));
		raio3.addChild("p27", ModelPartBuilder.create().uv(12, 29).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.055f, 0.12f, 0.165f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio3.addChild("p28", ModelPartBuilder.create().uv(54, 17).cuboid(-0.5f, -2.312f, -0.5f, 1, 3, 1, new Dilation(-0.151f, -0.158f, -0.11f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0.32f));
		raio3.addChild("p29", ModelPartBuilder.create().uv(18, 29).cuboid(-1f, -2.519f, -0.5f, 2, 1, 1, new Dilation(-0.093f, -0.166f, -0.105f)), ModelTransform.of(0.297f, 0f, 0f, 0f, 0f, 0.12f));
		raio3.addChild("p30", ModelPartBuilder.create().uv(6, 23).cuboid(-0.5f, -1.978f, -0.5f, 1, 2, 1, new Dilation(-0.232f, 0.147f, -0.18f)), ModelTransform.of(-0.128f, -1.998f, 0f, 0f, 0f, 0.32f));
		raio3.addChild("p31", ModelPartBuilder.create().uv(28, 31).cuboid(-0.5f, -0.883f, -0.5f, 1, 1, 1, new Dilation(-0.312f, 0.087f, -0.225f)), ModelTransform.of(0.527f, -3.953f, 0f, 0f, 0f, 0.32f));
		raio4.addChild("p32", ModelPartBuilder.create().uv(24, 29).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.08f, 0.095f, 0.14f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio4.addChild("p33", ModelPartBuilder.create().uv(58, 17).cuboid(-0.5f, -2.438f, -0.5f, 1, 3, 1, new Dilation(-0.139f, -0.058f, -0.135f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0.32f));
		raio4.addChild("p34", ModelPartBuilder.create().uv(30, 29).cuboid(-1f, -2.756f, -0.5f, 2, 1, 1, new Dilation(0.037f, -0.104f, -0.08f)), ModelTransform.of(0.332f, 0f, 0f, 0f, 0f, 0.12f));
		raio4.addChild("p35", ModelPartBuilder.create().uv(36, 18).cuboid(-0.5f, -2.593f, -0.5f, 1, 3, 1, new Dilation(-0.176f, -0.193f, -0.155f)), ModelTransform.of(-0.142f, -2.232f, 0f, 0f, 0f, 0.32f));
		raio4.addChild("p36", ModelPartBuilder.create().uv(32, 31).cuboid(-0.5f, -0.927f, -0.5f, 1, 1, 1, new Dilation(-0.319f, 0.127f, -0.25f)), ModelTransform.of(0.589f, -4.418f, 0f, 0f, 0f, 0.32f));
		raio5.addChild("p37", ModelPartBuilder.create().uv(36, 29).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.055f, 0.12f, 0.165f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio5.addChild("p38", ModelPartBuilder.create().uv(40, 18).cuboid(-0.5f, -2.438f, -0.5f, 1, 3, 1, new Dilation(-0.114f, -0.033f, -0.11f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, -0.32f));
		raio5.addChild("p39", ModelPartBuilder.create().uv(42, 29).cuboid(-1f, -2.756f, -0.5f, 2, 1, 1, new Dilation(0.012f, -0.129f, -0.105f)), ModelTransform.of(-0.332f, 0f, 0f, 0f, 0f, -0.12f));
		raio5.addChild("p40", ModelPartBuilder.create().uv(44, 18).cuboid(-0.5f, -2.593f, -0.5f, 1, 3, 1, new Dilation(-0.201f, -0.218f, -0.18f)), ModelTransform.of(0.142f, -2.232f, 0f, 0f, 0f, -0.32f));
		raio5.addChild("p41", ModelPartBuilder.create().uv(36, 31).cuboid(-0.5f, -0.927f, -0.5f, 1, 1, 1, new Dilation(-0.294f, 0.152f, -0.225f)), ModelTransform.of(-0.589f, -4.418f, 0f, 0f, 0f, -0.32f));
		raio6.addChild("p42", ModelPartBuilder.create().uv(48, 29).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.08f, 0.095f, 0.14f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio6.addChild("p43", ModelPartBuilder.create().uv(48, 18).cuboid(-0.5f, -2.312f, -0.5f, 1, 3, 1, new Dilation(-0.176f, -0.182f, -0.135f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, -0.32f));
		raio6.addChild("p44", ModelPartBuilder.create().uv(54, 29).cuboid(-1f, -2.519f, -0.5f, 2, 1, 1, new Dilation(-0.068f, -0.141f, -0.08f)), ModelTransform.of(-0.297f, 0f, 0f, 0f, 0f, -0.12f));
		raio6.addChild("p45", ModelPartBuilder.create().uv(10, 23).cuboid(-0.5f, -1.978f, -0.5f, 1, 2, 1, new Dilation(-0.207f, 0.172f, -0.155f)), ModelTransform.of(0.128f, -1.998f, 0f, 0f, 0f, -0.32f));
		raio6.addChild("p46", ModelPartBuilder.create().uv(40, 31).cuboid(-0.5f, -0.883f, -0.5f, 1, 1, 1, new Dilation(-0.337f, 0.062f, -0.25f)), ModelTransform.of(-0.527f, -3.953f, 0f, 0f, 0f, -0.32f));
		raio7.addChild("p47", ModelPartBuilder.create().uv(0, 31).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.055f, 0.12f, 0.165f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio7.addChild("p48", ModelPartBuilder.create().uv(0, 19).cuboid(-0.5f, -2.562f, -0.5f, 1, 3, 1, new Dilation(-0.076f, 0.092f, -0.11f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, -0.32f));
		raio7.addChild("p49", ModelPartBuilder.create().uv(6, 31).cuboid(-1f, -2.994f, -0.5f, 2, 1, 1, new Dilation(0.118f, -0.091f, -0.105f)), ModelTransform.of(-0.367f, 0f, 0f, 0f, 0f, -0.12f));
		raio7.addChild("p50", ModelPartBuilder.create().uv(4, 19).cuboid(-0.5f, -2.707f, -0.5f, 1, 3, 1, new Dilation(-0.169f, -0.082f, -0.18f)), ModelTransform.of(0.158f, -2.468f, 0f, 0f, 0f, -0.32f));
		raio7.addChild("p51", ModelPartBuilder.create().uv(44, 31).cuboid(-0.5f, -0.973f, -0.5f, 1, 1, 1, new Dilation(-0.276f, 0.218f, -0.225f)), ModelTransform.of(-0.651f, -4.883f, 0f, 0f, 0f, -0.32f));
		raio8.addChild("p52", ModelPartBuilder.create().uv(12, 31).cuboid(-1f, -0.875f, -0.5f, 2, 1, 1, new Dilation(-0.08f, 0.095f, 0.14f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		raio8.addChild("p53", ModelPartBuilder.create().uv(8, 19).cuboid(-0.5f, -2.438f, -0.5f, 1, 3, 1, new Dilation(-0.139f, -0.058f, -0.135f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, -0.32f));
		raio8.addChild("p54", ModelPartBuilder.create().uv(18, 31).cuboid(-1f, -2.756f, -0.5f, 2, 1, 1, new Dilation(0.037f, -0.104f, -0.08f)), ModelTransform.of(-0.332f, 0f, 0f, 0f, 0f, -0.12f));
		raio8.addChild("p55", ModelPartBuilder.create().uv(12, 19).cuboid(-0.5f, -2.593f, -0.5f, 1, 3, 1, new Dilation(-0.176f, -0.193f, -0.155f)), ModelTransform.of(0.142f, -2.232f, 0f, 0f, 0f, -0.32f));
		raio8.addChild("p56", ModelPartBuilder.create().uv(48, 31).cuboid(-0.5f, -0.927f, -0.5f, 1, 1, 1, new Dilation(-0.319f, 0.127f, -0.25f)), ModelTransform.of(-0.589f, -4.418f, 0f, 0f, 0f, -0.32f));
		c.addChild("p57", ModelPartBuilder.create().uv(54, 5).cuboid(-1.5f, -9.3f, -5.65f, 3, 3, 1, new Dilation(-0.055f, -0.155f, -0.105f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p58", ModelPartBuilder.create().uv(0, 23).cuboid(-1f, -8.8f, -6.05f, 2, 2, 1, new Dilation(-0.07f, -0.17f, -0.17f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p59", ModelPartBuilder.create().uv(52, 31).cuboid(-3.7f, -8.25f, -5.5f, 1, 1, 1, new Dilation(-0.085f, -0.135f, -0.285f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p60", ModelPartBuilder.create().uv(56, 31).cuboid(2.7f, -8.25f, -5.5f, 1, 1, 1, new Dilation(-0.1f, -0.15f, -0.3f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p61", ModelPartBuilder.create().uv(60, 31).cuboid(4.5f, -8.25f, 0f, 1, 1, 1, new Dilation(-0.265f, -0.115f, -0.065f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("p62", ModelPartBuilder.create().uv(0, 33).cuboid(-5.5f, -8.25f, 0f, 1, 1, 1, new Dilation(-0.28f, -0.13f, -0.08f)), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** tiara_de_gelo */
	static TexturedModelData tiaraDeGelo() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("banda_f", ModelPartBuilder.create().uv(0, 16).cuboid(-4.4f, -7.6f, -4.6f, 8, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("banda_t", ModelPartBuilder.create().uv(18, 16).cuboid(-4.4f, -7.6f, 3.6f, 8, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("banda_e", ModelPartBuilder.create().uv(36, 16).cuboid(-4.6f, -7.6f, -3.4f, 1, 1, 6), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("banda_d", ModelPartBuilder.create().uv(50, 16).cuboid(3.6f, -7.6f, -3.4f, 1, 1, 6), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("caco_c", ModelPartBuilder.create().uv(0, 23).cuboid(-0.5f, -5f, -0.5f, 1, 5, 1), ModelTransform.of(0.0f, -7.4f, -4.512f, 0f, 0f, 0f));
		c.addChild("caco_e1", ModelPartBuilder.create().uv(4, 23).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(-1.88f, -7.4f, -4.512f, 0f, 0f, -0.3f));
		c.addChild("caco_d1", ModelPartBuilder.create().uv(8, 23).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(1.88f, -7.4f, -4.512f, 0f, 0f, 0.3f));
		c.addChild("caco_e2", ModelPartBuilder.create().uv(12, 23).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(-3.572f, -7.4f, -4.324f, 0f, 0f, -0.5f));
		c.addChild("caco_d2", ModelPartBuilder.create().uv(16, 23).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(3.572f, -7.4f, -4.324f, 0f, 0f, 0.5f));
		c.addChild("caco_le", ModelPartBuilder.create().uv(20, 23).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(-4.512f, -7.4f, 0.0f, 0f, 0f, -0.4f));
		c.addChild("caco_ld", ModelPartBuilder.create().uv(24, 23).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(4.512f, -7.4f, 0.0f, 0f, 0f, 0.4f));
		c.addChild("gema", ModelPartBuilder.create().uv(28, 23).cuboid(-0.5f, -8.6f, -5.2f, 1, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** coroa_de_folhas */
	static TexturedModelData coroaDeFolhas() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("anel_f", ModelPartBuilder.create().uv(0, 16).cuboid(-4.8f, -8.8f, -5.0f, 9, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("anel_t", ModelPartBuilder.create().uv(20, 16).cuboid(-4.8f, -8.8f, 4.0f, 9, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("anel_e", ModelPartBuilder.create().uv(40, 16).cuboid(-5.0f, -8.8f, -3.8f, 1, 2, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("anel_d", ModelPartBuilder.create().uv(0, 25).cuboid(4.0f, -8.8f, -3.8f, 1, 2, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("tufo0", ModelPartBuilder.create().uv(16, 25).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(-4.4f, -9.2f, -4.4f, 0f, 0.0f, 0f));
		c.addChild("tufo1", ModelPartBuilder.create().uv(24, 25).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(4.4f, -9.2f, -4.4f, 0f, 0.6f, 0f));
		c.addChild("tufo2", ModelPartBuilder.create().uv(32, 25).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(-4.4f, -9.2f, 4.4f, 0f, 1.2f, 0f));
		c.addChild("tufo3", ModelPartBuilder.create().uv(40, 25).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(4.4f, -9.2f, 4.4f, 0f, 1.8f, 0f));
		c.addChild("tufo4", ModelPartBuilder.create().uv(48, 25).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(0f, -9.2f, -5.0f, 0f, 2.4f, 0f));
		c.addChild("tufo5", ModelPartBuilder.create().uv(56, 25).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(0f, -9.2f, 5.0f, 0f, 3.0f, 0f));
		c.addChild("tufo6", ModelPartBuilder.create().uv(0, 34).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(-5.0f, -9.2f, 0f, 0f, 3.6f, 0f));
		c.addChild("tufo7", ModelPartBuilder.create().uv(8, 34).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(5.0f, -9.2f, 0f, 0f, 4.2f, 0f));
		c.addChild("flor0", ModelPartBuilder.create().uv(16, 34).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(-2.4f, -9.3f, -5.4f, 0f, 0f, 0f));
		c.addChild("flor1", ModelPartBuilder.create().uv(20, 34).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(2.4f, -9.3f, -5.4f, 0f, 0f, 0f));
		c.addChild("flor2", ModelPartBuilder.create().uv(24, 34).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(-5.4f, -9.3f, 1f, 0f, 0f, 0f));
		c.addChild("flor3", ModelPartBuilder.create().uv(28, 34).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(5.4f, -9.3f, -1f, 0f, 0f, 0f));
		c.addChild("flor4", ModelPartBuilder.create().uv(32, 34).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(0f, -9.3f, -5.9f, 0f, 0f, 0f));
		c.addChild("flor5", ModelPartBuilder.create().uv(36, 34).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(-3.5f, -9.3f, 5.3f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** aureola */
	static TexturedModelData aureola() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("halo_f", ModelPartBuilder.create().uv(0, 16).cuboid(-4f, -0.5f, -5f, 8, 1, 1), ModelTransform.of(0f, -12f, 0f, -0.22f, 0f, 0f));
		c.addChild("halo_t", ModelPartBuilder.create().uv(18, 16).cuboid(-4f, -0.5f, 4f, 8, 1, 1), ModelTransform.of(0f, -12f, 0f, -0.22f, 0f, 0f));
		c.addChild("halo_e", ModelPartBuilder.create().uv(36, 16).cuboid(-5f, -0.5f, -4f, 1, 1, 8), ModelTransform.of(0f, -12f, 0f, -0.22f, 0f, 0f));
		c.addChild("halo_d", ModelPartBuilder.create().uv(0, 25).cuboid(4f, -0.5f, -4f, 1, 1, 8), ModelTransform.of(0f, -12f, 0f, -0.22f, 0f, 0f));
		c.addChild("diadema_f", ModelPartBuilder.create().uv(18, 25).cuboid(-4.4f, -7.6f, -4.6f, 8, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("diadema_t", ModelPartBuilder.create().uv(36, 25).cuboid(-4.4f, -7.6f, 3.6f, 8, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("diadema_e", ModelPartBuilder.create().uv(0, 34).cuboid(-4.6f, -7.6f, -3.4f, 1, 1, 6), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("diadema_d", ModelPartBuilder.create().uv(14, 34).cuboid(3.6f, -7.6f, -3.4f, 1, 1, 6), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("gema", ModelPartBuilder.create().uv(28, 34).cuboid(-0.5f, -7.8f, -5.0f, 1, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** capuz_do_vazio */
	static TexturedModelData capuzDoVazio() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("casca", ModelPartBuilder.create().uv(0, 16).cuboid(-4.5f, -8.5f, -4.5f, 9, 9, 9), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aba", ModelPartBuilder.create().uv(36, 16).cuboid(-4.5f, -9.5f, -6.3f, 9, 2, 2), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("topo", ModelPartBuilder.create().uv(0, 34).cuboid(-3f, -3f, -3f, 6, 3, 6), ModelTransform.of(0f, -8.3f, 0.6f, -0.25f, 0f, 0f));
		c.addChild("lado_e", ModelPartBuilder.create().uv(24, 34).cuboid(-5.6f, -7f, -4f, 1, 8, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("lado_d", ModelPartBuilder.create().uv(40, 34).cuboid(4.6f, -7f, -4f, 1, 8, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("perola", ModelPartBuilder.create().uv(56, 34).cuboid(-1f, -9.7f, -6.9f, 2, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}
}
