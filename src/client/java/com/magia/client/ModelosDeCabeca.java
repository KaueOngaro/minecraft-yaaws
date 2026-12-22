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
		ModelPartData c = dados.getRoot().getChild("head");
		c.addChild("aro_f", ModelPartBuilder.create().uv(0, 16).cuboid(-4.7f, -8.9f, -4.9f, 9, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_t", ModelPartBuilder.create().uv(20, 16).cuboid(-4.7f, -8.9f, 3.9f, 9, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_e", ModelPartBuilder.create().uv(40, 16).cuboid(-4.9f, -8.9f, -3.7f, 1, 2, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_d", ModelPartBuilder.create().uv(0, 25).cuboid(3.9f, -8.9f, -3.7f, 1, 2, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("chama0a", ModelPartBuilder.create().uv(16, 25).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(-2.8f, -9.3f, -4.9f, 0.22f, 0f, -0.176f));
		c.addChild("chama0b", ModelPartBuilder.create().uv(22, 25).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-2.8f, -9.3f, -4.9f, 0.22f, 0f, -0.176f));
		c.addChild("chama1a", ModelPartBuilder.create().uv(26, 25).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(2.8f, -9.3f, -4.9f, 0.22f, 0f, 0.176f));
		c.addChild("chama1b", ModelPartBuilder.create().uv(32, 25).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(2.8f, -9.3f, -4.9f, 0.22f, 0f, 0.176f));
		c.addChild("chama2a", ModelPartBuilder.create().uv(36, 25).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(-4.9f, -9.3f, -2.3f, 0.22f, 0f, -0.176f));
		c.addChild("chama2b", ModelPartBuilder.create().uv(42, 25).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-4.9f, -9.3f, -2.3f, 0.22f, 0f, -0.176f));
		c.addChild("chama3a", ModelPartBuilder.create().uv(46, 25).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(4.9f, -9.3f, -2.3f, 0.22f, 0f, 0.176f));
		c.addChild("chama3b", ModelPartBuilder.create().uv(52, 25).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(4.9f, -9.3f, -2.3f, 0.22f, 0f, 0.176f));
		c.addChild("chama4a", ModelPartBuilder.create().uv(56, 25).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(-4.9f, -9.3f, 2.3f, -0.22f, 0f, -0.176f));
		c.addChild("chama4b", ModelPartBuilder.create().uv(0, 34).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-4.9f, -9.3f, 2.3f, -0.22f, 0f, -0.176f));
		c.addChild("chama5a", ModelPartBuilder.create().uv(4, 34).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(4.9f, -9.3f, 2.3f, -0.22f, 0f, 0.176f));
		c.addChild("chama5b", ModelPartBuilder.create().uv(10, 34).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(4.9f, -9.3f, 2.3f, -0.22f, 0f, 0.176f));
		c.addChild("chama6a", ModelPartBuilder.create().uv(14, 34).cuboid(-1f, -2f, -0.5f, 2, 2, 1), ModelTransform.of(0f, -9.3f, 4.9f, -0.22f, 0f, 0f));
		c.addChild("chama6b", ModelPartBuilder.create().uv(20, 34).cuboid(-0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(0f, -9.3f, 4.9f, -0.22f, 0f, 0f));
		c.addChild("chama_mestraa", ModelPartBuilder.create().uv(24, 34).cuboid(-1f, -3f, -0.5f, 2, 3, 1), ModelTransform.of(0f, -9.3f, -4.9f, 0.1f, 0f, 0f));
		c.addChild("chama_mestrab", ModelPartBuilder.create().uv(30, 34).cuboid(-0.5f, -6f, -0.5f, 1, 3, 1), ModelTransform.of(0f, -9.3f, -4.9f, 0.1f, 0f, 0f));
		c.addChild("rubi", ModelPartBuilder.create().uv(34, 34).cuboid(-1f, -8.6f, -5.6f, 2, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("brasa_e", ModelPartBuilder.create().uv(40, 34).cuboid(-0.5f, -8.4f, -0.5f, 1, 1, 1), ModelTransform.of(-5.0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("brasa_d", ModelPartBuilder.create().uv(44, 34).cuboid(-0.5f, -8.4f, -0.5f, 1, 1, 1), ModelTransform.of(5.0f, 0f, 0f, 0f, 0f, 0f));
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
		c.addChild("aro_f", ModelPartBuilder.create().uv(0, 16).cuboid(-4.7f, -8.9f, -4.9f, 9, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_t", ModelPartBuilder.create().uv(20, 16).cuboid(-4.7f, -8.9f, 3.9f, 9, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_e", ModelPartBuilder.create().uv(40, 16).cuboid(-4.9f, -8.9f, -3.7f, 1, 2, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("aro_d", ModelPartBuilder.create().uv(0, 25).cuboid(3.9f, -8.9f, -3.7f, 1, 2, 7), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		c.addChild("raio0a", ModelPartBuilder.create().uv(16, 25).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(-2.8f, -8.7f, -4.9f, 0f, 0f, 0f));
		c.addChild("raio0b", ModelPartBuilder.create().uv(20, 25).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-2.8f, -8.7f, -4.9f, 0f, 0f, 0f));
		c.addChild("raio1a", ModelPartBuilder.create().uv(24, 25).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(2.8f, -8.7f, -4.9f, 0f, 0f, 0f));
		c.addChild("raio1b", ModelPartBuilder.create().uv(28, 25).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(2.8f, -8.7f, -4.9f, 0f, 0f, 0f));
		c.addChild("raio2a", ModelPartBuilder.create().uv(32, 25).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(-4.9f, -8.7f, 0f, 0f, 0f, 0f));
		c.addChild("raio2b", ModelPartBuilder.create().uv(36, 25).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-4.9f, -8.7f, 0f, 0f, 0f, 0f));
		c.addChild("raio3a", ModelPartBuilder.create().uv(40, 25).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(4.9f, -8.7f, 0f, 0f, 0f, 0f));
		c.addChild("raio3b", ModelPartBuilder.create().uv(44, 25).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(4.9f, -8.7f, 0f, 0f, 0f, 0f));
		c.addChild("raio4a", ModelPartBuilder.create().uv(48, 25).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(-2.8f, -8.7f, 4.9f, 0f, 0f, 0f));
		c.addChild("raio4b", ModelPartBuilder.create().uv(52, 25).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(-2.8f, -8.7f, 4.9f, 0f, 0f, 0f));
		c.addChild("raio5a", ModelPartBuilder.create().uv(56, 25).cuboid(-0.5f, -2f, -0.5f, 1, 2, 1), ModelTransform.of(2.8f, -8.7f, 4.9f, 0f, 0f, 0f));
		c.addChild("raio5b", ModelPartBuilder.create().uv(60, 25).cuboid(0.5f, -4f, -0.5f, 1, 2, 1), ModelTransform.of(2.8f, -8.7f, 4.9f, 0f, 0f, 0f));
		c.addChild("raio_ma", ModelPartBuilder.create().uv(0, 34).cuboid(-0.5f, -3f, -0.5f, 1, 3, 1), ModelTransform.of(0f, -8.7f, -4.9f, 0f, 0f, 0f));
		c.addChild("raio_mb", ModelPartBuilder.create().uv(4, 34).cuboid(0.5f, -5f, -0.5f, 1, 2, 1), ModelTransform.of(0f, -8.7f, -4.9f, 0f, 0f, 0f));
		c.addChild("raio_mc", ModelPartBuilder.create().uv(8, 34).cuboid(-0.5f, -7f, -0.5f, 1, 2, 1), ModelTransform.of(0f, -8.7f, -4.9f, 0f, 0f, 0f));
		c.addChild("safira", ModelPartBuilder.create().uv(12, 34).cuboid(-1f, -8.6f, -5.6f, 2, 2, 1), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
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
