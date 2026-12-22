package com.magia.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/** Formas 3D dos projéteis de cada elemento (textura 32 × 32; a frente é o lado +X). Arquivo gerado por script. */
final class ModelosDeProjetil {
	private ModelosDeProjetil() {
	}

	static ModelPart fogo() {
		ModelData d = new ModelData();
		ModelPartData g;
		g = d.getRoot().addChild("nucleo", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-2f, -1.5f, -1.5f, 4f, 3f, 3f).uv(0, 0).cuboid(-1.5f, -2f, -1.5f, 3f, 4f, 3f).uv(0, 0).cuboid(-1.5f, -1.5f, -2f, 3f, 3f, 4f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		g = d.getRoot().addChild("casca", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 8).cuboid(-3f, -2.25f, -2.25f, 6f, 4.5f, 4.5f).uv(0, 8).cuboid(-2.25f, -3f, -2.25f, 4.5f, 6f, 4.5f).uv(0, 8).cuboid(-2.25f, -2.25f, -3f, 4.5f, 4.5f, 6f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		g = d.getRoot().addChild("chama0", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 20).cuboid(-4.8f, -1.3f, -1.3f, 4.8f, 2.6f, 2.6f).uv(16, 20).cuboid(-8f, -0.65f, -0.65f, 3.6f, 1.3f, 1.3f), ModelTransform.of(-1.8f, 0f, 0f, 0f, 0f, 0f));
		g = d.getRoot().addChild("chama1", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 20).cuboid(-3.24f, -0.9f, -0.9f, 3.24f, 1.8f, 1.8f).uv(16, 20).cuboid(-5.4f, -0.45f, -0.45f, 2.43f, 0.9f, 0.9f), ModelTransform.of(-1.8f, 1.8f, 0.4f, 0.7f, 0f, 0f));
		g = d.getRoot().addChild("chama2", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 20).cuboid(-3.6f, -0.9f, -0.9f, 3.6f, 1.8f, 1.8f).uv(16, 20).cuboid(-6f, -0.45f, -0.45f, 2.7f, 0.9f, 0.9f), ModelTransform.of(-1.8f, -1.6f, 1f, 1.4f, 0f, 0f));
		g = d.getRoot().addChild("chama3", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 20).cuboid(-2.28f, -0.8f, -0.8f, 2.28f, 1.6f, 1.6f).uv(16, 20).cuboid(-3.8f, -0.4f, -0.4f, 1.71f, 0.8f, 0.8f), ModelTransform.of(-1.8f, 0.3f, -1.9f, 2.1f, 0f, 0f));
		g = d.getRoot().addChild("chama4", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 20).cuboid(-1.8f, -0.65f, -0.65f, 1.8f, 1.3f, 1.3f).uv(16, 20).cuboid(-3f, -0.325f, -0.325f, 1.35f, 0.65f, 0.65f), ModelTransform.of(-1.8f, -0.6f, 1.9f, 2.8f, 0f, 0f));
		return TexturedModelData.of(d, 32, 32).createModel();
	}

	static ModelPart agua() {
		ModelData d = new ModelData();
		ModelPartData g;
		g = d.getRoot().addChild("miolo", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -1.5f, -1.5f, 3f, 3f, 3f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		g = d.getRoot().addChild("gota", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 8).cuboid(-2.75f, -2.1f, -2.1f, 5.5f, 4.2f, 4.2f).uv(0, 8).cuboid(-2.1f, -2.75f, -2.1f, 4.2f, 5.5f, 4.2f).uv(0, 8).cuboid(-2.1f, -2.1f, -2.75f, 4.2f, 4.2f, 5.5f).uv(0, 8).cuboid(-4.5f, -1.5f, -1.5f, 3f, 3f, 3f).uv(0, 8).cuboid(-6.1f, -0.9f, -0.9f, 2.2f, 1.8f, 1.8f).uv(0, 8).cuboid(-7.5f, -0.4f, -0.4f, 1.8f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		g = d.getRoot().addChild("pingo", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-9.1f, -0.1f, -0.3f, 1f, 1f, 1f).uv(0, 0).cuboid(-10.35f, -0.65f, -0.55f, 0.7f, 0.7f, 0.7f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(d, 32, 32).createModel();
	}

	static ModelPart ar() {
		ModelData d = new ModelData();
		ModelPartData g;
		g = d.getRoot().addChild("lamina", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5f, -0.25f, -0.98f, 0.5f, 0.5f, 1.96f), ModelTransform.of(-1.793f, 0f, -6.643f, 0f, 1.25f, 0f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 0).cuboid(-1.251f, -0.25f, -0.98f, 1.251f, 0.5f, 1.96f), ModelTransform.of(-0.218f, 0f, -5.89f, 0f, 1f, 0f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 0).cuboid(-2.092f, -0.25f, -0.98f, 2.092f, 0.5f, 1.96f), ModelTransform.of(1.122f, 0f, -4.771f, 0f, 0.75f, 0f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 0).cuboid(-2.701f, -0.25f, -0.98f, 2.701f, 0.5f, 1.96f), ModelTransform.of(2.143f, 0f, -3.356f, 0f, 0.5f, 0f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 0).cuboid(-3.074f, -0.25f, -0.98f, 3.074f, 0.5f, 1.96f), ModelTransform.of(2.782f, 0f, -1.732f, 0f, 0.25f, 0f));
		g.addChild("p5", ModelPartBuilder.create().uv(0, 0).cuboid(-3.2f, -0.25f, -0.98f, 3.2f, 0.5f, 1.96f), ModelTransform.of(3f, 0f, 0f, 0f, -0f, 0f));
		g.addChild("p6", ModelPartBuilder.create().uv(0, 0).cuboid(-3.074f, -0.25f, -0.98f, 3.074f, 0.5f, 1.96f), ModelTransform.of(2.782f, 0f, 1.732f, 0f, -0.25f, 0f));
		g.addChild("p7", ModelPartBuilder.create().uv(0, 0).cuboid(-2.701f, -0.25f, -0.98f, 2.701f, 0.5f, 1.96f), ModelTransform.of(2.143f, 0f, 3.356f, 0f, -0.5f, 0f));
		g.addChild("p8", ModelPartBuilder.create().uv(0, 0).cuboid(-2.092f, -0.25f, -0.98f, 2.092f, 0.5f, 1.96f), ModelTransform.of(1.122f, 0f, 4.771f, 0f, -0.75f, 0f));
		g.addChild("p9", ModelPartBuilder.create().uv(0, 0).cuboid(-1.251f, -0.25f, -0.98f, 1.251f, 0.5f, 1.96f), ModelTransform.of(-0.218f, 0f, 5.89f, 0f, -1f, 0f));
		g.addChild("p10", ModelPartBuilder.create().uv(0, 0).cuboid(-0.5f, -0.25f, -0.98f, 0.5f, 0.5f, 1.96f), ModelTransform.of(-1.793f, 0f, 6.643f, 0f, -1.25f, 0f));
		g = d.getRoot().addChild("fio", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 8).cuboid(-0.5f, -0.4f, -1.001f, 0.5f, 0.8f, 2.002f), ModelTransform.of(-1.745f, 0f, -6.785f, 0f, 1.25f, 0f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 8).cuboid(-0.5f, -0.4f, -1.001f, 0.5f, 0.8f, 2.002f), ModelTransform.of(-0.137f, 0f, -6.017f, 0f, 1f, 0f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 8).cuboid(-0.5f, -0.4f, -1.001f, 0.5f, 0.8f, 2.002f), ModelTransform.of(1.232f, 0f, -4.874f, 0f, 0.75f, 0f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 8).cuboid(-0.591f, -0.4f, -1.001f, 0.591f, 0.8f, 2.002f), ModelTransform.of(2.275f, 0f, -3.428f, 0f, 0.5f, 0f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 8).cuboid(-0.672f, -0.4f, -1.001f, 0.672f, 0.8f, 2.002f), ModelTransform.of(2.928f, 0f, -1.769f, 0f, 0.25f, 0f));
		g.addChild("p5", ModelPartBuilder.create().uv(0, 8).cuboid(-0.7f, -0.4f, -1.001f, 0.7f, 0.8f, 2.002f), ModelTransform.of(3.15f, 0f, 0f, 0f, -0f, 0f));
		g.addChild("p6", ModelPartBuilder.create().uv(0, 8).cuboid(-0.672f, -0.4f, -1.001f, 0.672f, 0.8f, 2.002f), ModelTransform.of(2.928f, 0f, 1.769f, 0f, -0.25f, 0f));
		g.addChild("p7", ModelPartBuilder.create().uv(0, 8).cuboid(-0.591f, -0.4f, -1.001f, 0.591f, 0.8f, 2.002f), ModelTransform.of(2.275f, 0f, 3.428f, 0f, -0.5f, 0f));
		g.addChild("p8", ModelPartBuilder.create().uv(0, 8).cuboid(-0.5f, -0.4f, -1.001f, 0.5f, 0.8f, 2.002f), ModelTransform.of(1.232f, 0f, 4.874f, 0f, -0.75f, 0f));
		g.addChild("p9", ModelPartBuilder.create().uv(0, 8).cuboid(-0.5f, -0.4f, -1.001f, 0.5f, 0.8f, 2.002f), ModelTransform.of(-0.137f, 0f, 6.017f, 0f, -1f, 0f));
		g.addChild("p10", ModelPartBuilder.create().uv(0, 8).cuboid(-0.5f, -0.4f, -1.001f, 0.5f, 0.8f, 2.002f), ModelTransform.of(-1.745f, 0f, 6.785f, 0f, -1.25f, 0f));
		g = d.getRoot().addChild("eco", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(16, 8).cuboid(-0.5f, -0.15f, -0.77f, 0.5f, 0.3f, 1.54f), ModelTransform.of(-4.732f, 0f, -4.456f, 0f, 1.1f, 0f));
		g.addChild("p1", ModelPartBuilder.create().uv(16, 8).cuboid(-0.649f, -0.15f, -0.77f, 0.649f, 0.3f, 1.54f), ModelTransform.of(-3.607f, 0f, -3.673f, 0f, 0.825f, 0f));
		g.addChild("p2", ModelPartBuilder.create().uv(16, 8).cuboid(-1.061f, -0.15f, -0.77f, 1.061f, 0.3f, 1.54f), ModelTransform.of(-2.737f, 0f, -2.613f, 0f, 0.55f, 0f));
		g.addChild("p3", ModelPartBuilder.create().uv(16, 8).cuboid(-1.314f, -0.15f, -0.77f, 1.314f, 0.3f, 1.54f), ModelTransform.of(-2.188f, 0f, -1.358f, 0f, 0.275f, 0f));
		g.addChild("p4", ModelPartBuilder.create().uv(16, 8).cuboid(-1.4f, -0.15f, -0.77f, 1.4f, 0.3f, 1.54f), ModelTransform.of(-2f, 0f, 0f, 0f, -0f, 0f));
		g.addChild("p5", ModelPartBuilder.create().uv(16, 8).cuboid(-1.314f, -0.15f, -0.77f, 1.314f, 0.3f, 1.54f), ModelTransform.of(-2.188f, 0f, 1.358f, 0f, -0.275f, 0f));
		g.addChild("p6", ModelPartBuilder.create().uv(16, 8).cuboid(-1.061f, -0.15f, -0.77f, 1.061f, 0.3f, 1.54f), ModelTransform.of(-2.737f, 0f, 2.613f, 0f, -0.55f, 0f));
		g.addChild("p7", ModelPartBuilder.create().uv(16, 8).cuboid(-0.649f, -0.15f, -0.77f, 0.649f, 0.3f, 1.54f), ModelTransform.of(-3.607f, 0f, 3.673f, 0f, -0.825f, 0f));
		g.addChild("p8", ModelPartBuilder.create().uv(16, 8).cuboid(-0.5f, -0.15f, -0.77f, 0.5f, 0.3f, 1.54f), ModelTransform.of(-4.732f, 0f, 4.456f, 0f, -1.1f, 0f));
		return TexturedModelData.of(d, 32, 32).createModel();
	}

	static ModelPart terra() {
		ModelData d = new ModelData();
		ModelPartData g;
		g = d.getRoot().addChild("pedra", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5f, -2.25f, -2.5f, 5f, 4.5f, 5f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 0).cuboid(-2f, -2.1f, -2f, 4f, 4.2f, 4f), ModelTransform.of(1.4f, 0.9f, -0.8f, 0.3f, 0.5f, 0.4f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 0).cuboid(-1.8f, -1.7f, -2f, 3.6f, 3.4f, 4f), ModelTransform.of(-1.5f, -0.9f, 1f, -0.5f, 0.3f, 0.5f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -1.5f, -1.5f, 3f, 3f, 3f), ModelTransform.of(-0.8f, 1.5f, 1.4f, 0.6f, 0.7f, 0.1f));
		g = d.getRoot().addChild("musgo", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 16).cuboid(-1.7f, -0.4f, -1.6f, 3.4f, 0.8f, 3.2f), ModelTransform.of(-0.4f, 2.4f, -0.6f, 0.1f, 0.3f, 0.05f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 16).cuboid(-1.2f, -0.4f, -1.2f, 2.4f, 0.8f, 2.4f), ModelTransform.of(2.3f, 2.6f, -0.9f, 0.3f, 0.5f, 0.4f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -1.1f, -1.2f, 0.8f, 2.2f, 2.4f), ModelTransform.of(-2.7f, -0.3f, -0.5f, 0f, 0.1f, 0.1f));
		return TexturedModelData.of(d, 32, 32).createModel();
	}

	static ModelPart trovao() {
		ModelData d = new ModelData();
		ModelPartData g;
		g = d.getRoot().addChild("nucleo", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-2.404f, -0.4f, -0.4f, 4.809f, 0.8f, 0.8f), ModelTransform.of(-6.1f, 1.25f, 0f, 0f, 0f, 0.464f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 0).cuboid(-2.177f, -0.4f, -0.4f, 4.355f, 0.8f, 0.8f), ModelTransform.of(-3.6f, 0.4f, 0f, 0f, 0f, -1.249f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 0).cuboid(-2.764f, -0.4f, -0.4f, 5.528f, 0.8f, 0.8f), ModelTransform.of(-1.1f, 0.2f, 0f, 0f, 0f, 0.7f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 0).cuboid(-1.989f, -0.4f, -0.4f, 3.978f, 0.8f, 0.8f), ModelTransform.of(1.4f, 0.2f, 0f, 0f, 0f, -1.212f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 0).cuboid(-2.905f, -0.4f, -0.4f, 5.81f, 0.8f, 0.8f), ModelTransform.of(4.5f, -0.6f, 0f, 0f, 0f, 0.31f));
		g = d.getRoot().addChild("brilho", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 8).cuboid(-2.719f, -0.85f, -0.85f, 5.439f, 1.7f, 1.7f), ModelTransform.of(-6.1f, 1.25f, 0f, 0f, 0f, 0.464f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 8).cuboid(-2.492f, -0.85f, -0.85f, 4.985f, 1.7f, 1.7f), ModelTransform.of(-3.6f, 0.4f, 0f, 0f, 0f, -1.249f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 8).cuboid(-3.079f, -0.85f, -0.85f, 6.158f, 1.7f, 1.7f), ModelTransform.of(-1.1f, 0.2f, 0f, 0f, 0f, 0.7f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 8).cuboid(-2.304f, -0.85f, -0.85f, 4.608f, 1.7f, 1.7f), ModelTransform.of(1.4f, 0.2f, 0f, 0f, 0f, -1.212f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 8).cuboid(-3.22f, -0.85f, -0.85f, 6.44f, 1.7f, 1.7f), ModelTransform.of(4.5f, -0.6f, 0f, 0f, 0f, 0.31f));
		g = d.getRoot().addChild("galho", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-1.341f, -0.3f, -0.3f, 2.683f, 0.6f, 0.6f), ModelTransform.of(-3.8f, -2.2f, 0f, 0f, 0f, -2.356f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 0).cuboid(-0.634f, -0.3f, -0.3f, 1.269f, 0.6f, 0.6f), ModelTransform.of(-4.3f, -3.3f, 0f, 0f, 0f, -0.785f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 0).cuboid(-1.431f, -0.3f, -0.3f, 2.861f, 0.6f, 0.6f), ModelTransform.of(-5f, -4.3f, 0f, 0f, 0f, -2.531f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 0).cuboid(-1.132f, -0.3f, -0.3f, 2.264f, 0.6f, 0.6f), ModelTransform.of(0.2f, 2.5f, 0f, 0f, 0f, 2.279f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 0).cuboid(-0.682f, -0.3f, -0.3f, 1.363f, 0.6f, 0.6f), ModelTransform.of(0f, 3.45f, 0f, 0f, 0f, 0.559f));
		g.addChild("p5", ModelPartBuilder.create().uv(0, 0).cuboid(-1.32f, -0.3f, -0.3f, 2.64f, 0.6f, 0.6f), ModelTransform.of(-0.5f, 4.35f, 0f, 0f, 0f, 2.516f));
		return TexturedModelData.of(d, 32, 32).createModel();
	}

	static ModelPart gelo() {
		ModelData d = new ModelData();
		ModelPartData g;
		g = d.getRoot().addChild("estaca", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -1.3f, -1.3f, 3f, 2.6f, 2.6f), ModelTransform.of(-4.2f, 0f, 0f, 0f, 0f, 0f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -1.3f, -1.3f, 3f, 2.6f, 2.6f), ModelTransform.of(-4.2f, 0f, 0f, 0.785f, 0f, 0f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 0).cuboid(-1.7f, -1.1f, -1.1f, 3.4f, 2.2f, 2.2f), ModelTransform.of(-1.4f, 0f, 0f, 0f, 0f, 0f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 0).cuboid(-1.7f, -1.1f, -1.1f, 3.4f, 2.2f, 2.2f), ModelTransform.of(-1.4f, 0f, 0f, 0.785f, 0f, 0f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 0).cuboid(-1.7f, -0.75f, -0.75f, 3.4f, 1.5f, 1.5f), ModelTransform.of(1.8f, 0f, 0f, 0f, 0f, 0f));
		g.addChild("p5", ModelPartBuilder.create().uv(0, 0).cuboid(-1.7f, -0.75f, -0.75f, 3.4f, 1.5f, 1.5f), ModelTransform.of(1.8f, 0f, 0f, 0.785f, 0f, 0f));
		g.addChild("p6", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -0.4f, -0.4f, 3f, 0.8f, 0.8f), ModelTransform.of(4.6f, 0f, 0f, 0f, 0f, 0f));
		g.addChild("p7", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -0.4f, -0.4f, 3f, 0.8f, 0.8f), ModelTransform.of(4.6f, 0f, 0f, 0.785f, 0f, 0f));
		g = d.getRoot().addChild("lasca", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 12).cuboid(-3.2f, -0.45f, -0.45f, 3.2f, 0.9f, 0.9f), ModelTransform.of(-3.6f, 0.921f, 0.389f, 0f, 0.234f, -0.553f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 12).cuboid(-2.6f, -0.45f, -0.45f, 2.6f, 0.9f, 0.9f), ModelTransform.of(-3f, -0.801f, 0.598f, 0f, 0.359f, 0.481f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 12).cuboid(-3f, -0.45f, -0.45f, 3f, 0.9f, 0.9f), ModelTransform.of(-4f, -0.112f, -0.994f, 0f, -0.596f, 0.067f));
		return TexturedModelData.of(d, 32, 32).createModel();
	}

	static ModelPart luz() {
		ModelData d = new ModelData();
		ModelPartData g;
		g = d.getRoot().addChild("centro", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-1.7f, -1.3f, -1.3f, 3.4f, 2.6f, 2.6f).uv(0, 0).cuboid(-1.3f, -1.7f, -1.3f, 2.6f, 3.4f, 2.6f).uv(0, 0).cuboid(-1.3f, -1.3f, -1.7f, 2.6f, 2.6f, 3.4f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		g = d.getRoot().addChild("pontas", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 8).cuboid(1.2f, -0.8f, -0.8f, 2f, 1.6f, 1.6f).uv(0, 14).cuboid(3f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 8).cuboid(1.2f, -0.8f, -0.8f, 2f, 1.6f, 1.6f).uv(0, 14).cuboid(3f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 3.142f, 0f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 8).cuboid(1.2f, -0.8f, -0.8f, 2f, 1.6f, 1.6f).uv(0, 14).cuboid(3f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 1.571f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 8).cuboid(1.2f, -0.8f, -0.8f, 2f, 1.6f, 1.6f).uv(0, 14).cuboid(3f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, -1.571f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 8).cuboid(1.2f, -0.8f, -0.8f, 2f, 1.6f, 1.6f).uv(0, 14).cuboid(3f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 1.571f, 0f));
		g.addChild("p5", ModelPartBuilder.create().uv(0, 8).cuboid(1.2f, -0.8f, -0.8f, 2f, 1.6f, 1.6f).uv(0, 14).cuboid(3f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, -1.571f, 0f));
		g = d.getRoot().addChild("raios", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 14).cuboid(1.2f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0.785f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 14).cuboid(1.2f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 2.356f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 14).cuboid(1.2f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 3.927f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 14).cuboid(1.2f, -0.4f, -0.4f, 2.4f, 0.8f, 0.8f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 5.498f));
		g = d.getRoot().addChild("halo", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 20).cuboid(-2.3f, -2.3f, -2.3f, 4.6f, 4.6f, 4.6f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		return TexturedModelData.of(d, 32, 32).createModel();
	}

	static ModelPart vazio() {
		ModelData d = new ModelData();
		ModelPartData g;
		g = d.getRoot().addChild("esfera", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 0).cuboid(-3f, -1.7f, -1.7f, 6f, 3.4f, 3.4f).uv(0, 0).cuboid(-1.7f, -3f, -1.7f, 3.4f, 6f, 3.4f).uv(0, 0).cuboid(-1.7f, -1.7f, -3f, 3.4f, 3.4f, 6f).uv(0, 0).cuboid(-2.7f, -2.4f, -2.4f, 5.4f, 4.8f, 4.8f).uv(0, 0).cuboid(-2.4f, -2.7f, -2.4f, 4.8f, 5.4f, 4.8f).uv(0, 0).cuboid(-2.4f, -2.4f, -2.7f, 4.8f, 4.8f, 5.4f), ModelTransform.of(0f, 0f, 0f, 0f, 0f, 0f));
		g = d.getRoot().addChild("anel", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(6f, 0f, 0f, 0f, -0f, 0f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(5.543f, 0f, 2.296f, 0f, -0.393f, 0f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(4.243f, 0f, 4.243f, 0f, -0.785f, 0f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(2.296f, 0f, 5.543f, 0f, -1.178f, 0f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(0f, 0f, 6f, 0f, -1.571f, 0f));
		g.addChild("p5", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(-2.296f, 0f, 5.543f, 0f, -1.963f, 0f));
		g.addChild("p6", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(-4.243f, 0f, 4.243f, 0f, -2.356f, 0f));
		g.addChild("p7", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(-5.543f, 0f, 2.296f, 0f, -2.749f, 0f));
		g.addChild("p8", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(-6f, 0f, 0f, 0f, -3.142f, 0f));
		g.addChild("p9", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(-5.543f, 0f, -2.296f, 0f, -3.534f, 0f));
		g.addChild("p10", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(-4.243f, 0f, -4.243f, 0f, -3.927f, 0f));
		g.addChild("p11", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(-2.296f, 0f, -5.543f, 0f, -4.32f, 0f));
		g.addChild("p12", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(-0f, 0f, -6f, 0f, -4.712f, 0f));
		g.addChild("p13", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(2.296f, 0f, -5.543f, 0f, -5.105f, 0f));
		g.addChild("p14", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(4.243f, 0f, -4.243f, 0f, -5.498f, 0f));
		g.addChild("p15", ModelPartBuilder.create().uv(0, 16).cuboid(-0.4f, -0.25f, -1.296f, 0.8f, 0.5f, 2.592f), ModelTransform.of(5.543f, 0f, -2.296f, 0f, -5.89f, 0f));
		g = d.getRoot().addChild("anel2", ModelPartBuilder.create(), ModelTransform.NONE);
		g.addChild("p0", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(7.4f, 0f, 0f, 0f, -0f, 0f));
		g.addChild("p1", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(6.837f, 0f, 2.832f, 0f, -0.393f, 0f));
		g.addChild("p2", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(5.233f, 0f, 5.233f, 0f, -0.785f, 0f));
		g.addChild("p3", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(2.832f, 0f, 6.837f, 0f, -1.178f, 0f));
		g.addChild("p4", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(0f, 0f, 7.4f, 0f, -1.571f, 0f));
		g.addChild("p5", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(-2.832f, 0f, 6.837f, 0f, -1.963f, 0f));
		g.addChild("p6", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(-5.233f, 0f, 5.233f, 0f, -2.356f, 0f));
		g.addChild("p7", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(-6.837f, 0f, 2.832f, 0f, -2.749f, 0f));
		g.addChild("p8", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(-7.4f, 0f, 0f, 0f, -3.142f, 0f));
		g.addChild("p9", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(-6.837f, 0f, -2.832f, 0f, -3.534f, 0f));
		g.addChild("p10", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(-5.233f, 0f, -5.233f, 0f, -3.927f, 0f));
		g.addChild("p11", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(-2.832f, 0f, -6.837f, 0f, -4.32f, 0f));
		g.addChild("p12", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(-0f, 0f, -7.4f, 0f, -4.712f, 0f));
		g.addChild("p13", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(2.832f, 0f, -6.837f, 0f, -5.105f, 0f));
		g.addChild("p14", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(5.233f, 0f, -5.233f, 0f, -5.498f, 0f));
		g.addChild("p15", ModelPartBuilder.create().uv(0, 16).cuboid(-0.2f, -0.15f, -1.598f, 0.4f, 0.3f, 3.197f), ModelTransform.of(6.837f, 0f, -2.832f, 0f, -5.89f, 0f));
		return TexturedModelData.of(d, 32, 32).createModel();
	}
}
