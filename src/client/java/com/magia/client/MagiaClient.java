package com.magia.client;

import com.magia.entity.ModEntities;
import com.magia.tela.ModTelas;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

/**
 * Parte do mod que só roda no cliente (gráficos, som, tela).
 */
public class MagiaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Roupas de mago: cada elemento tem o seu ícone (veja "overrides" nos modelos de item)
		for (net.minecraft.item.Item veste : new net.minecraft.item.Item[]{com.magia.item.ModItems.TUNICA_DE_MAGO, com.magia.item.ModItems.CALCA_DE_MAGO, com.magia.item.ModItems.BOTAS_DE_MAGO}) {
			net.minecraft.client.item.ModelPredicateProviderRegistry.register(veste, com.magia.Magia.id("elemento"),
					(stack, mundo, quem, semente) -> com.magia.acessorio.VesteDeMagoItem.elementoDe(stack).ordinal() / 16f);
		}
		// Túnica de Mago com saia, mangas largas e capuz
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new VesteRenderer(ModelosDeVeste::tunica), com.magia.item.ModItems.TUNICA_DE_MAGO);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new VesteRenderer(ModelosDeVeste::calca), com.magia.item.ModItems.CALCA_DE_MAGO);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new VesteRenderer(ModelosDeVeste::botas), com.magia.item.ModItems.BOTAS_DE_MAGO);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new TraposRenderer(),
				com.magia.item.ModItems.CAPUZ_ESFARRAPADO, com.magia.item.ModItems.TRAPOS_ESFARRAPADOS);
		// Itens de cabeça com modelos 3D próprios
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("chapeu_do_necromante", ModelosDeCabeca::chapeuDoNecromante), com.magia.item.ModItems.CHAPEU_DO_NECROMANTE);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("coroa_ignea", ModelosDeCabeca::coroaIgnea), com.magia.item.ModItems.COROA_IGNEA);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("elmo_das_mares", ModelosDeCabeca::elmoDasMares), com.magia.item.ModItems.ELMO_DAS_MARES);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("capuz_dos_ventos", ModelosDeCabeca::capuzDosVentos), com.magia.item.ModItems.CAPUZ_DOS_VENTOS);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("elmo_de_pedra", ModelosDeCabeca::elmoDePedra), com.magia.item.ModItems.ELMO_DE_PEDRA);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("coroa_da_tempestade", ModelosDeCabeca::coroaDaTempestade), com.magia.item.ModItems.COROA_DA_TEMPESTADE);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("tiara_de_gelo", ModelosDeCabeca::tiaraDeGelo), com.magia.item.ModItems.TIARA_DE_GELO);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("coroa_de_folhas", ModelosDeCabeca::coroaDeFolhas), com.magia.item.ModItems.COROA_DE_FOLHAS);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("aureola", ModelosDeCabeca::aureola), com.magia.item.ModItems.AUREOLA);
		net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer.register(new CabecaRenderer("capuz_do_vazio", ModelosDeCabeca::capuzDoVazio), com.magia.item.ModItems.CAPUZ_DO_VAZIO);
		EntityRendererRegistry.register(ModEntities.BOLA_DE_FOGO, BolaDeFogoRenderer::new);
		EntityRendererRegistry.register(ModEntities.PROJETIL_MAGICO, ProjetilRenderer::new);
		// A nuvem é só partículas, não tem modelo
		EntityRendererRegistry.register(ModEntities.NUVEM_DO_DRAGAO, EmptyEntityRenderer::new);
		// Invocações são só partículas
		EntityRendererRegistry.register(ModEntities.INVOCACAO, EmptyEntityRenderer::new);

		HandledScreens.register(ModTelas.BANCADA, BancadaScreen::new);
		HandledScreens.register(ModTelas.ALTAR, AltarScreen::new);
		HandledScreens.register(ModTelas.MESA_DE_RUNAS, MesaDeRunasScreen::new);
		HandledScreens.register(ModTelas.MESA_DE_COSTURA, MesaDeCosturaScreen::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(ServoCosturadoRenderer.CAMADA, ServoCosturadoRenderer::molde);
		PecasDoTupilak.registrar();
		EntityRendererRegistry.register(ModEntities.SERVO_COSTURADO, ServoCosturadoRenderer::new);
		net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(
				com.magia.bloco.ModBlocks.MESA_DE_COSTURA_ENTIDADE, MesaDeCosturaRenderer::new);
		net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(
				com.magia.bloco.ModBlocks.CRISTAL_DE_MANA_ENTIDADE, CristalDeManaRenderer::new);
		net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(com.magia.bloco.ModBlocks.MESA_DE_COSTURA,
				net.minecraft.client.render.RenderLayer.getCutout());
		VassouraCliente.registrar();
		CoresDosItens.registrar();
		ManaCliente.registrar();
		ManaHud.registrar();
		TorreScreen.registrar();
		RaiosNaTela.registrar();
		PontaDaVarinha.registrar();
		TeclaDeFeitico.registrar();
		GrimorioNaCintura.registrar();
	}
}
