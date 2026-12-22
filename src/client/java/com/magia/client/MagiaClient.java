package com.magia.client;

import com.magia.entity.ModEntities;
import com.magia.tela.ModTelas;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

/**
 * Parte do mod que só roda no cliente (gráficos, som, tela).
 */
public class MagiaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Roupas de mago: o pano (camada 0) toma a cor do elemento; os bordados (camada 1) ficam dourados
		net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(
				(stack, camada) -> camada == 0
						? 0xFF000000 | net.minecraft.component.type.DyedColorComponent.getColor(stack, 0xFFFFFF)
						: -1,
				com.magia.item.ModItems.TUNICA_DE_MAGO, com.magia.item.ModItems.CALCA_DE_MAGO, com.magia.item.ModItems.BOTAS_DE_MAGO);
		// Túnica de Mago com saia, mangas largas e capuz
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new TunicaRenderer(), com.magia.item.ModItems.TUNICA_DE_MAGO);
		// Elmo do Necromante com pontas em 3D
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new ElmoRenderer(), com.magia.item.ModItems.ELMO_DO_NECROMANTE);
		// Desenha a bola de fogo como um item voando
		EntityRendererRegistry.register(ModEntities.BOLA_DE_FOGO, FlyingItemEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.PROJETIL_MAGICO, FlyingItemEntityRenderer::new);
		// A nuvem é só partículas, não tem modelo
		EntityRendererRegistry.register(ModEntities.NUVEM_DO_DRAGAO, EmptyEntityRenderer::new);
		// Invocações são só partículas
		EntityRendererRegistry.register(ModEntities.INVOCACAO, EmptyEntityRenderer::new);

		HandledScreens.register(ModTelas.BANCADA, BancadaScreen::new);
		HandledScreens.register(ModTelas.ALTAR, AltarScreen::new);
		HandledScreens.register(ModTelas.MESA_DE_RUNAS, MesaDeRunasScreen::new);
		CoresDosItens.registrar();
		ManaCliente.registrar();
		ManaHud.registrar();
		TeclaDeFeitico.registrar();
		GrimorioNaCintura.registrar();
	}
}
