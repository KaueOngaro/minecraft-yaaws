package com.magia.feitico;

import com.magia.item.GrimorioItem;
import com.magia.item.ModComponents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Lado do servidor dos feitiços: escolher o feitiço ativo do grimório.
 */
public class Feiticos {
	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(RaioPayload.ID, RaioPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SelecionarFeiticoPayload.ID, SelecionarFeiticoPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SelecionarFeiticoPayload.ID, (mensagem, contexto) -> selecionar(contexto.player(), mensagem.indice()));
		PayloadTypeRegistry.playC2S().register(DispensarServosPayload.ID, DispensarServosPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(DispensarServosPayload.ID, (mensagem, contexto) -> Servos.dispensar(contexto.player()));
		PayloadTypeRegistry.playC2S().register(AlternarModificadorPayload.ID, AlternarModificadorPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(AlternarModificadorPayload.ID,
				(mensagem, contexto) -> alternar(contexto.player(), mensagem.indice(), mensagem.modificador()));
	}

	/** Liga/desliga um modificador já escrito no feitiço "indice" do grimório que o jogador está usando. */
	private static void alternar(ServerPlayerEntity jogador, int indice, Modificador modificador) {
		ItemStack grimorio = GrimorioItem.encontrar(jogador);
		if (grimorio.isEmpty()) return;
		GrimorioData dados = GrimorioItem.dados(grimorio);
		if (indice < 0 || indice >= dados.feiticos().size()) return;
		Feitico f = dados.feiticos().get(indice);
		if (!f.tem(modificador)) return;
		List<Feitico> lista = new ArrayList<>(dados.feiticos());
		lista.set(indice, f.alternar(modificador));
		grimorio.set(ModComponents.GRIMORIO, new GrimorioData(lista, dados.selecionado()));
	}

	private static void selecionar(ServerPlayerEntity jogador, int indice) {
		ItemStack grimorio = GrimorioItem.encontrar(jogador);
		if (grimorio.isEmpty()) {
			jogador.sendMessage(Text.translatable("mensagem.magia.sem_grimorio").formatted(Formatting.GRAY), true);
			return;
		}
		GrimorioData dados = GrimorioItem.dados(grimorio);
		if (dados.feiticos().isEmpty()) {
			jogador.sendMessage(Text.translatable("mensagem.magia.grimorio_vazio").formatted(Formatting.GRAY), true);
			return;
		}
		if (indice < 0 || indice >= dados.feiticos().size()) return;
		GrimorioData novo = dados.selecionar(indice);
		grimorio.set(ModComponents.GRIMORIO, novo);
		novo.atual().ifPresent(f ->
				jogador.sendMessage(Text.translatable("mensagem.magia.feitico_ativo", f.nome()), true));
		jogador.playSoundToPlayer(SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.8f, 1.2f);
	}
}
