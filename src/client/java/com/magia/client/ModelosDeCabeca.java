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
 * Arquivo gerado junto com as texturas em textures/entity/c/ (o mapa UV de cada peça casa com elas).
 */
final class ModelosDeCabeca {
	private ModelosDeCabeca() {
	}

	/** capuz_do_cultista */
	static TexturedModelData capuzDoCultista() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("casca", ModelPartBuilder.create().uv(0, 16).cuboid(-4.5f, -8.5f, -4.5f, 9, 9, 9), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aba_topo", ModelPartBuilder.create().uv(36, 16).cuboid(-4.5f, -9.6f, -7.6f, 9, 2, 3), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aba_e", ModelPartBuilder.create().uv(0, 34).cuboid(-5.6f, -8.6f, -7.6f, 2, 9, 3), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aba_d", ModelPartBuilder.create().uv(10, 34).cuboid(3.6f, -8.6f, -7.6f, 2, 9, 3), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("sombra", ModelPartBuilder.create().uv(20, 34).cuboid(-4f, -8.2f, -5.3f, 8, 5, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("sombra_fundo", ModelPartBuilder.create().uv(38, 34).cuboid(-3.5f, -8.6f, -7.0f, 7, 1, 2), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("queixo", ModelPartBuilder.create().uv(0, 46).cuboid(-4.5f, -0.4f, -7.4f, 9, 2, 3), ModelTransform.of(0f, 0f, 0f, 0.25f, 0f, 0f));
		c.addChild("topo", ModelPartBuilder.create().uv(24, 46).cuboid(-3.5f, -3f, -3.5f, 7, 3, 7), ModelTransform.of(0f, -8.3f, 0.6f, -0.28f, 0f, 0f));
		c.addChild("ponta1", ModelPartBuilder.create().uv(0, 56).cuboid(-2f, -3f, -2f, 4, 3, 4), ModelTransform.of(0f, -10.7f, 1.5f, -0.55f, 0f, 0f));
		c.addChild("ponta2", ModelPartBuilder.create().uv(16, 56).cuboid(-1f, -3f, -1f, 2, 3, 2), ModelTransform.of(0f, -12.9f, 3.0f, -0.85f, 0f, 0f));
		c.addChild("bico", ModelPartBuilder.create().uv(24, 56).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(0f, -14.6f, 4.6f, -1.15f, 0f, 0f));
		c.addChild("lado_e", ModelPartBuilder.create().uv(28, 56).cuboid(-5.7f, -7f, -4f, 1, 9, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("lado_d", ModelPartBuilder.create().uv(46, 56).cuboid(4.7f, -7f, -4f, 1, 9, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("nuca", ModelPartBuilder.create().uv(0, 73).cuboid(-4.5f, -2f, 0f, 9, 4, 1), ModelTransform.of(0f, 0f, 4.7f, 0.3f, 0f, 0f));
		c.addChild("gola", ModelPartBuilder.create().uv(20, 73).cuboid(-5.2f, 0.2f, -5.2f, 10, 2, 10), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("broche", ModelPartBuilder.create().uv(60, 73).cuboid(-0.5f, 0.6f, -6.3f, 1, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 128);
	}

	/** coroa_ignea */
	static TexturedModelData coroaIgnea() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("aro_f", ModelPartBuilder.create().uv(0, 16).cuboid(-5.0f, -9.5f, -5.2f, 10, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_t", ModelPartBuilder.create().uv(22, 16).cuboid(-5.0f, -9.5f, 4.2f, 10, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_e", ModelPartBuilder.create().uv(44, 16).cuboid(-5.2f, -9.5f, -4.0f, 1, 2, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_d", ModelPartBuilder.create().uv(0, 26).cuboid(4.2f, -9.5f, -4.0f, 1, 2, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("chama0a", ModelPartBuilder.create().uv(18, 26).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(-3f, -9.3f, -5.2f, 0.22f, 0f, -0.176f));
		c.addChild("chama0b", ModelPartBuilder.create().uv(24, 26).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-3f, -9.3f, -5.2f, 0.22f, 0f, -0.176f));
		c.addChild("chama1a", ModelPartBuilder.create().uv(28, 26).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(3f, -9.3f, -5.2f, 0.22f, 0f, 0.176f));
		c.addChild("chama1b", ModelPartBuilder.create().uv(34, 26).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(3f, -9.3f, -5.2f, 0.22f, 0f, 0.176f));
		c.addChild("chama2a", ModelPartBuilder.create().uv(38, 26).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(-5.2f, -9.3f, -2.5f, 0.22f, 0f, -0.176f));
		c.addChild("chama2b", ModelPartBuilder.create().uv(44, 26).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-5.2f, -9.3f, -2.5f, 0.22f, 0f, -0.176f));
		c.addChild("chama3a", ModelPartBuilder.create().uv(48, 26).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(5.2f, -9.3f, -2.5f, 0.22f, 0f, 0.176f));
		c.addChild("chama3b", ModelPartBuilder.create().uv(54, 26).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(5.2f, -9.3f, -2.5f, 0.22f, 0f, 0.176f));
		c.addChild("chama4a", ModelPartBuilder.create().uv(58, 26).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(-5.2f, -9.3f, 2.5f, -0.22f, 0f, -0.176f));
		c.addChild("chama4b", ModelPartBuilder.create().uv(0, 36).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-5.2f, -9.3f, 2.5f, -0.22f, 0f, -0.176f));
		c.addChild("chama5a", ModelPartBuilder.create().uv(4, 36).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(5.2f, -9.3f, 2.5f, -0.22f, 0f, 0.176f));
		c.addChild("chama5b", ModelPartBuilder.create().uv(10, 36).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(5.2f, -9.3f, 2.5f, -0.22f, 0f, 0.176f));
		c.addChild("chama6a", ModelPartBuilder.create().uv(14, 36).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(0f, -9.3f, 5.2f, -0.22f, 0f, 0f));
		c.addChild("chama6b", ModelPartBuilder.create().uv(20, 36).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(0f, -9.3f, 5.2f, -0.22f, 0f, 0f));
		c.addChild("chama_mestraa", ModelPartBuilder.create().uv(24, 36).cuboid(-1f, -3f, -0.5f, 2, 3, 1), ModelTransform.of(0f, -9.3f, -5.2f, 0.1f, 0f, 0f));
		c.addChild("chama_mestrab", ModelPartBuilder.create().uv(30, 36).cuboid(-0.5f, -6f, -0.5f, 1, 3, 1), ModelTransform.of(0f, -9.3f, -5.2f, 0.1f, 0f, 0f));
		c.addChild("rubi", ModelPartBuilder.create().uv(34, 36).cuboid(-1f, -9.2f, -6.0f, 2, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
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
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("aro_f", ModelPartBuilder.create().uv(0, 16).cuboid(-5.0f, -9.5f, -5.2f, 10, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_t", ModelPartBuilder.create().uv(22, 16).cuboid(-5.0f, -9.5f, 4.2f, 10, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_e", ModelPartBuilder.create().uv(44, 16).cuboid(-5.2f, -9.5f, -4.0f, 1, 2, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_d", ModelPartBuilder.create().uv(0, 26).cuboid(4.2f, -9.5f, -4.0f, 1, 2, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("raio0a", ModelPartBuilder.create().uv(18, 26).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(-3f, -9.3f, -5.2f, 0f, 0f, 0f));
		c.addChild("raio0b", ModelPartBuilder.create().uv(22, 26).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-3f, -9.3f, -5.2f, 0f, 0f, 0f));
		c.addChild("raio1a", ModelPartBuilder.create().uv(26, 26).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(3f, -9.3f, -5.2f, 0f, 0f, 0f));
		c.addChild("raio1b", ModelPartBuilder.create().uv(30, 26).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(3f, -9.3f, -5.2f, 0f, 0f, 0f));
		c.addChild("raio2a", ModelPartBuilder.create().uv(34, 26).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(-5.2f, -9.3f, 0f, 0f, 0f, 0f));
		c.addChild("raio2b", ModelPartBuilder.create().uv(38, 26).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-5.2f, -9.3f, 0f, 0f, 0f, 0f));
		c.addChild("raio3a", ModelPartBuilder.create().uv(42, 26).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(5.2f, -9.3f, 0f, 0f, 0f, 0f));
		c.addChild("raio3b", ModelPartBuilder.create().uv(46, 26).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(5.2f, -9.3f, 0f, 0f, 0f, 0f));
		c.addChild("raio4a", ModelPartBuilder.create().uv(50, 26).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(-3f, -9.3f, 5.2f, 0f, 0f, 0f));
		c.addChild("raio4b", ModelPartBuilder.create().uv(54, 26).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-3f, -9.3f, 5.2f, 0f, 0f, 0f));
		c.addChild("raio5a", ModelPartBuilder.create().uv(58, 26).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(3f, -9.3f, 5.2f, 0f, 0f, 0f));
		c.addChild("raio5b", ModelPartBuilder.create().uv(0, 36).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(3f, -9.3f, 5.2f, 0f, 0f, 0f));
		c.addChild("raio_ma", ModelPartBuilder.create().uv(4, 36).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(0f, -9.3f, -5.2f, 0f, 0f, 0f));
		c.addChild("raio_mb", ModelPartBuilder.create().uv(8, 36).cuboid(0.5f, -5f, -0.5f, 1, 2, 1), ModelTransform.of(0f, -9.3f, -5.2f, 0f, 0f, 0f));
		c.addChild("raio_mc", ModelPartBuilder.create().uv(12, 36).cuboid(-0.5f, -7f, -0.5f, 1, 2, 1), ModelTransform.of(0f, -9.3f, -5.2f, 0f, 0f, 0f));
		c.addChild("safira", ModelPartBuilder.create().uv(16, 36).cuboid(-1f, -9.2f, -6.0f, 2, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** tiara_de_gelo */
	static TexturedModelData tiaraDeGelo() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("banda_f", ModelPartBuilder.create().uv(0, 16).cuboid(-4.5f, -8.2f, -4.7f, 9, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("banda_t", ModelPartBuilder.create().uv(20, 16).cuboid(-4.5f, -8.2f, 3.7f, 9, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("banda_e", ModelPartBuilder.create().uv(40, 16).cuboid(-4.7f, -8.2f, -3.5f, 1, 1, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("banda_d", ModelPartBuilder.create().uv(0, 24).cuboid(3.7f, -8.2f, -3.5f, 1, 1, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("caco_c", ModelPartBuilder.create().uv(16, 24).cuboid(-0.5f, -5f, -0.5f, 1, 5, 1), ModelTransform.of(0f, -8f, -4.8f, 0f, 0f, 0f));
		c.addChild("caco_e1", ModelPartBuilder.create().uv(20, 24).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(-2f, -8f, -4.8f, 0f, 0f, -0.3f));
		c.addChild("caco_d1", ModelPartBuilder.create().uv(24, 24).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(2f, -8f, -4.8f, 0f, 0f, 0.3f));
		c.addChild("caco_e2", ModelPartBuilder.create().uv(28, 24).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(-3.8f, -8f, -4.6f, 0f, 0f, -0.5f));
		c.addChild("caco_d2", ModelPartBuilder.create().uv(32, 24).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(3.8f, -8f, -4.6f, 0f, 0f, 0.5f));
		c.addChild("caco_le", ModelPartBuilder.create().uv(36, 24).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(-4.8f, -8f, 0f, 0f, 0f, -0.4f));
		c.addChild("caco_ld", ModelPartBuilder.create().uv(40, 24).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(4.8f, -8f, 0f, 0f, 0f, 0.4f));
		c.addChild("gema", ModelPartBuilder.create().uv(44, 24).cuboid(-0.5f, -9.2f, -5.5f, 1, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(dados, 64, 64);
	}

	/** coroa_de_folhas */
	static TexturedModelData coroaDeFolhas() {
		ModelData dados = BipedEntityModel.getModelData(Dilation.NONE, 0f);
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("anel_f", ModelPartBuilder.create().uv(0, 16).cuboid(-5.0f, -9.2f, -5.2f, 10, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("anel_t", ModelPartBuilder.create().uv(22, 16).cuboid(-5.0f, -9.2f, 4.2f, 10, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("anel_e", ModelPartBuilder.create().uv(44, 16).cuboid(-5.2f, -9.2f, -4.0f, 1, 2, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("anel_d", ModelPartBuilder.create().uv(0, 26).cuboid(4.2f, -9.2f, -4.0f, 1, 2, 8), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("tufo0", ModelPartBuilder.create().uv(18, 26).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(-4.6f, -9.6f, -4.6f, 0f, 0f, 0f));
		c.addChild("tufo1", ModelPartBuilder.create().uv(26, 26).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(4.6f, -9.6f, -4.6f, 0f, 0f, 0f));
		c.addChild("tufo2", ModelPartBuilder.create().uv(34, 26).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(-4.6f, -9.6f, 4.6f, 0f, 0f, 0f));
		c.addChild("tufo3", ModelPartBuilder.create().uv(42, 26).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(4.6f, -9.6f, 4.6f, 0f, 0f, 0f));
		c.addChild("tufo4", ModelPartBuilder.create().uv(50, 26).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(0f, -9.6f, -5.3f, 0f, 0f, 0f));
		c.addChild("tufo5", ModelPartBuilder.create().uv(0, 36).cuboid(-1f, -1f, -1f, 2, 2, 2), ModelTransform.of(0f, -9.6f, 5.3f, 0f, 0f, 0f));
		c.addChild("flor0", ModelPartBuilder.create().uv(8, 36).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(-2.6f, -9.7f, -5.7f, 0f, 0f, 0f));
		c.addChild("flor1", ModelPartBuilder.create().uv(12, 36).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(2.6f, -9.7f, -5.7f, 0f, 0f, 0f));
		c.addChild("flor2", ModelPartBuilder.create().uv(16, 36).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(-5.7f, -9.7f, 1f, 0f, 0f, 0f));
		c.addChild("flor3", ModelPartBuilder.create().uv(20, 36).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(5.7f, -9.7f, -1f, 0f, 0f, 0f));
		c.addChild("flor4", ModelPartBuilder.create().uv(24, 36).cuboid(-0.5f, -0.5f, -0.5f, 1, 1, 1), ModelTransform.of(0f, -9.7f, -6.2f, 0f, 0f, 0f));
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
		c.addChild("diadema_f", ModelPartBuilder.create().uv(18, 25).cuboid(-4.5f, -8.2f, -4.7f, 9, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("diadema_t", ModelPartBuilder.create().uv(38, 25).cuboid(-4.5f, -8.2f, 3.7f, 9, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("diadema_e", ModelPartBuilder.create().uv(0, 34).cuboid(-4.7f, -8.2f, -3.5f, 1, 1, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("diadema_d", ModelPartBuilder.create().uv(16, 34).cuboid(3.7f, -8.2f, -3.5f, 1, 1, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("gema", ModelPartBuilder.create().uv(32, 34).cuboid(-0.5f, -8.4f, -5.4f, 1, 1, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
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
