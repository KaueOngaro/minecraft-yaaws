package com.magia.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;

/** Modelos do Tupilak, um por material, com volumes extras (gerado por script). */
public final class ModelosDoTupilak {
	private ModelosDoTupilak() {}

	public static TexturedModelData carne() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData raiz = dados.getRoot();
		raiz.getChild("head").addChild("testa", ModelPartBuilder.create().uv(0, 32).cuboid(-4, -5.5f, -4.6f, 8, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("orelha", ModelPartBuilder.create().uv(18, 32).cuboid(4, -5, -1, 1, 2, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("queixo", ModelPartBuilder.create().uv(24, 32).cuboid(-3, -1.2f, -4.5f, 6, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("corcunda", ModelPartBuilder.create().uv(38, 32).cuboid(-3, 0.5f, 2, 6, 4, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("barriga", ModelPartBuilder.create().uv(0, 38).cuboid(-2.5f, 6.5f, -2.8f, 5, 3, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("antebraco", ModelPartBuilder.create().uv(12, 38).cuboid(-3, 5, -2, 4, 4, 4, new Dilation(0.45f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("antebraco", ModelPartBuilder.create().uv(12, 38).mirrored().cuboid(-1, 5, -2, 4, 4, 4, new Dilation(0.45f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_leg").addChild("joelho", ModelPartBuilder.create().uv(28, 38).cuboid(-1.5f, 5, -2.6f, 3, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_leg").addChild("joelho", ModelPartBuilder.create().uv(28, 38).mirrored().cuboid(-1.5f, 5, -2.6f, 3, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		return TexturedModelData.of(dados, 64, 64);
	}

	public static TexturedModelData osso() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData raiz = dados.getRoot();
		raiz.getChild("head").addChild("mandibula", ModelPartBuilder.create().uv(0, 32).cuboid(-3, -1.5f, -4.5f, 6, 2, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("sobrancelha", ModelPartBuilder.create().uv(16, 32).cuboid(-4, -5.2f, -4.5f, 8, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("costela1", ModelPartBuilder.create().uv(34, 32).cuboid(-4.5f, 1.5f, -2.6f, 9, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("costela2", ModelPartBuilder.create().uv(0, 36).cuboid(-4.5f, 3.5f, -2.6f, 9, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("costela3", ModelPartBuilder.create().uv(20, 36).cuboid(-4.5f, 5.5f, -2.6f, 9, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("espinha", ModelPartBuilder.create().uv(40, 36).cuboid(-0.5f, 0, 2, 1, 12, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("bacia", ModelPartBuilder.create().uv(0, 49).cuboid(-4.5f, 9.5f, -2.5f, 9, 2, 5), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("ombro", ModelPartBuilder.create().uv(28, 49).cuboid(-3.5f, -2.5f, -2.5f, 5, 2, 5), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("ombro", ModelPartBuilder.create().uv(28, 49).mirrored().cuboid(-1.5f, -2.5f, -2.5f, 5, 2, 5), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("cotovelo", ModelPartBuilder.create().uv(48, 49).cuboid(-3, 4.5f, -2, 4, 1, 4, new Dilation(0.4f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("cotovelo", ModelPartBuilder.create().uv(48, 49).mirrored().cuboid(-1, 4.5f, -2, 4, 1, 4, new Dilation(0.4f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_leg").addChild("joelho", ModelPartBuilder.create().uv(0, 56).cuboid(-2, 5, -2, 4, 1, 4, new Dilation(0.4f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_leg").addChild("joelho", ModelPartBuilder.create().uv(0, 56).mirrored().cuboid(-2, 5, -2, 4, 1, 4, new Dilation(0.4f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		return TexturedModelData.of(dados, 64, 64);
	}

	public static TexturedModelData aranha() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData raiz = dados.getRoot();
		raiz.getChild("head").addChild("olho1", ModelPartBuilder.create().uv(0, 32).cuboid(-3, -5, -4.6f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("olho2", ModelPartBuilder.create().uv(4, 32).cuboid(2, -5, -4.6f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("olho3", ModelPartBuilder.create().uv(8, 32).cuboid(-1.5f, -6.2f, -4.6f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("olho4", ModelPartBuilder.create().uv(12, 32).cuboid(0.5f, -6.2f, -4.6f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("presa1", ModelPartBuilder.create().uv(16, 32).cuboid(-2.5f, -1.2f, -4.8f, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("presa2", ModelPartBuilder.create().uv(20, 32).cuboid(1.5f, -1.2f, -4.8f, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("abdomen", ModelPartBuilder.create().uv(24, 32).cuboid(-3.5f, 1, 2, 7, 8, 4), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("pelo1", ModelPartBuilder.create().uv(46, 32).cuboid(-4, 1, -1, 1, 1, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("pelo1", ModelPartBuilder.create().uv(46, 32).mirrored().cuboid(3, 1, -1, 1, 1, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("pelo2", ModelPartBuilder.create().uv(52, 32).cuboid(-4, 4, -1, 1, 1, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("pelo2", ModelPartBuilder.create().uv(52, 32).mirrored().cuboid(3, 4, -1, 1, 1, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("pelo3", ModelPartBuilder.create().uv(58, 32).cuboid(-4, 7, -1, 1, 1, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("pelo3", ModelPartBuilder.create().uv(58, 32).mirrored().cuboid(3, 7, -1, 1, 1, 2), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_leg").addChild("esporao1", ModelPartBuilder.create().uv(0, 44).cuboid(-3, 3, -0.5f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_leg").addChild("esporao1", ModelPartBuilder.create().uv(0, 44).mirrored().cuboid(2, 3, -0.5f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_leg").addChild("esporao2", ModelPartBuilder.create().uv(4, 44).cuboid(-3, 7, -0.5f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_leg").addChild("esporao2", ModelPartBuilder.create().uv(4, 44).mirrored().cuboid(2, 7, -0.5f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		return TexturedModelData.of(dados, 64, 64);
	}

	public static TexturedModelData polvora() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData raiz = dados.getRoot();
		raiz.getChild("head").addChild("bulbo", ModelPartBuilder.create().uv(0, 32).cuboid(-3, -9.5f, -3, 6, 2, 6), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("pavio", ModelPartBuilder.create().uv(24, 32).cuboid(-0.5f, -11.5f, -0.5f, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("cinto", ModelPartBuilder.create().uv(28, 32).cuboid(-4, 8, -2, 8, 1, 4, new Dilation(0.35f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("saco1", ModelPartBuilder.create().uv(52, 32).cuboid(-3.8f, 6.5f, -3, 2, 3, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("saco2", ModelPartBuilder.create().uv(58, 32).cuboid(-1, 6.5f, -3, 2, 3, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("saco3", ModelPartBuilder.create().uv(0, 40).cuboid(1.8f, 6.5f, -3, 2, 3, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("atadura", ModelPartBuilder.create().uv(6, 40).cuboid(-3, 6, -2, 4, 2, 4, new Dilation(0.35f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("atadura", ModelPartBuilder.create().uv(6, 40).mirrored().cuboid(-1, 6, -2, 4, 2, 4, new Dilation(0.35f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_leg").addChild("atadura", ModelPartBuilder.create().uv(22, 40).cuboid(-2, 3, -2, 4, 2, 4, new Dilation(0.35f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_leg").addChild("atadura", ModelPartBuilder.create().uv(22, 40).mirrored().cuboid(-2, 3, -2, 4, 2, 4, new Dilation(0.35f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		return TexturedModelData.of(dados, 64, 64);
	}

	public static TexturedModelData ferro() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData raiz = dados.getRoot();
		raiz.getChild("head").addChild("crista", ModelPartBuilder.create().uv(0, 32).cuboid(-1, -9.5f, -4, 2, 2, 8), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("viseira", ModelPartBuilder.create().uv(20, 32).cuboid(-4, -5, -4.6f, 8, 2, 1, new Dilation(0.15f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("peitoral", ModelPartBuilder.create().uv(38, 32).cuboid(-4, 0.5f, -2.9f, 8, 7, 1, new Dilation(0.25f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("costas", ModelPartBuilder.create().uv(0, 42).cuboid(-4, 0.5f, 2.1f, 8, 7, 1, new Dilation(0.1f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("ombreira", ModelPartBuilder.create().uv(18, 42).cuboid(-3.5f, -2.8f, -2.5f, 5, 3, 5, new Dilation(0.3f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("ombreira", ModelPartBuilder.create().uv(18, 42).mirrored().cuboid(-1.5f, -2.8f, -2.5f, 5, 3, 5, new Dilation(0.3f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_leg").addChild("joelheira", ModelPartBuilder.create().uv(38, 42).cuboid(-2, 4.5f, -2.9f, 4, 3, 1, new Dilation(0.1f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_leg").addChild("joelheira", ModelPartBuilder.create().uv(38, 42).mirrored().cuboid(-2, 4.5f, -2.9f, 4, 3, 1, new Dilation(0.1f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		return TexturedModelData.of(dados, 64, 64);
	}

	public static TexturedModelData blaze() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData raiz = dados.getRoot();
		raiz.getChild("head").addChild("chama1", ModelPartBuilder.create().uv(0, 32).cuboid(-3.5f, -10, -0.5f, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("chama2", ModelPartBuilder.create().uv(4, 32).cuboid(2.5f, -10, -0.5f, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("chama3", ModelPartBuilder.create().uv(8, 32).cuboid(-0.5f, -10.8f, -3, 1, 3, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("chama4", ModelPartBuilder.create().uv(12, 32).cuboid(-0.5f, -10, 2, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("vara1", ModelPartBuilder.create().uv(16, 32).cuboid(-0.5f, -5, -0.5f, 1, 10, 1), ModelTransform.of(-2.5f, 5, 3, 0.35f, 0, 0.35f));
		raiz.getChild("body").addChild("vara2", ModelPartBuilder.create().uv(20, 32).cuboid(-0.5f, -5, -0.5f, 1, 10, 1), ModelTransform.of(2.5f, 5, 3, 0.35f, 0, -0.35f));
		raiz.getChild("right_arm").addChild("vara_braco", ModelPartBuilder.create().uv(24, 32).cuboid(-3.6f, 2, -0.5f, 1, 6, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("vara_braco", ModelPartBuilder.create().uv(24, 32).mirrored().cuboid(2.6f, 2, -0.5f, 1, 6, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_leg").addChild("brasas", ModelPartBuilder.create().uv(28, 32).cuboid(-2, 9, -2, 4, 1, 4, new Dilation(0.3f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_leg").addChild("brasas", ModelPartBuilder.create().uv(28, 32).mirrored().cuboid(-2, 9, -2, 4, 1, 4, new Dilation(0.3f)), ModelTransform.of(0, 0, 0, 0, 0, 0));
		return TexturedModelData.of(dados, 64, 64);
	}

	public static TexturedModelData ender() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData raiz = dados.getRoot();
		raiz.getChild("head").addChild("cristal1", ModelPartBuilder.create().uv(0, 32).cuboid(-0.5f, -10, -0.5f, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("cristal2", ModelPartBuilder.create().uv(4, 32).cuboid(-3, -9.5f, 1, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("head").addChild("queixo", ModelPartBuilder.create().uv(8, 32).cuboid(-3, -0.5f, -3.5f, 6, 1, 6), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("body").addChild("cristal_ombro", ModelPartBuilder.create().uv(32, 32).cuboid(-0.5f, -2, -0.5f, 1, 3, 1), ModelTransform.of(3, 0.5f, 0, 0, 0, 0.4f));
		raiz.getChild("body").addChild("cristal_costas", ModelPartBuilder.create().uv(36, 32).cuboid(-1, 2, 2, 2, 3, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("mao", ModelPartBuilder.create().uv(42, 32).cuboid(-2.5f, 10, -1.5f, 3, 4, 3), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("mao", ModelPartBuilder.create().uv(42, 32).mirrored().cuboid(-0.5f, 10, -1.5f, 3, 4, 3), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("garra1", ModelPartBuilder.create().uv(54, 32).cuboid(-2.5f, 14, -1.5f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("garra1", ModelPartBuilder.create().uv(54, 32).mirrored().cuboid(1.5f, 14, -1.5f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_arm").addChild("garra2", ModelPartBuilder.create().uv(58, 32).cuboid(-0.5f, 14, 0.5f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_arm").addChild("garra2", ModelPartBuilder.create().uv(58, 32).mirrored().cuboid(-0.5f, 14, 0.5f, 1, 1, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("right_leg").addChild("cristal_perna", ModelPartBuilder.create().uv(0, 39).cuboid(-3, 3, -0.5f, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		raiz.getChild("left_leg").addChild("cristal_perna", ModelPartBuilder.create().uv(0, 39).mirrored().cuboid(2, 3, -0.5f, 1, 2, 1), ModelTransform.of(0, 0, 0, 0, 0, 0));
		return TexturedModelData.of(dados, 64, 64);
	}

}
