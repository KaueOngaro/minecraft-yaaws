package com.magia.mana;

import com.magia.Elemento;
import com.magia.Magia;
import com.magia.bloco.ModBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;

import java.util.Optional;

/**
 * A torre de mago: um pilar de Pedras de Mana com um Cristal de Mana no topo.
 * O jogador se liga a UM cristal, e quanto mais alto o pilar, maior a mana máxima dele, em qualquer lugar.
 */
@SuppressWarnings("UnstableApiUsage")
public final class Torre {
	/** A cada quantos blocos a torre dá mais mana (e também a altura mínima dela). */
	public static final int BLOCOS_POR_NIVEL = 5;
	public static final float MANA_POR_NIVEL = 10f;
	/** Acima disso não conta mais: 75 blocos = +150 de mana (200 no total). */
	public static final int ALTURA_MAXIMA = 75;
	/** Perto da torre a mana volta 50% mais rápido. */
	private static final double DISTANCIA_REGENERACAO = 32;
	public static final float BONUS_REGENERACAO = 0.5f;
	/** Afinidade escolhida no cristal: +1 ponto (10% mais força) e 10% menos mana nos feitiços do elemento. */
	public static final int PONTOS_DE_AFINIDADE = 1;
	public static final float DESCONTO_DE_AFINIDADE = 0.1f;

	/** Onde está o cristal, e a altura e a afinidade da torre na última vez que foi vista (vale mesmo com a área descarregada). */
	public record Vinculo(GlobalPos cristal, int altura, Optional<Elemento> afinidade) {
		static final Codec<Vinculo> CODEC = RecordCodecBuilder.create(i -> i.group(
				GlobalPos.CODEC.fieldOf("cristal").forGetter(Vinculo::cristal),
				Codec.INT.fieldOf("altura").forGetter(Vinculo::altura),
				Elemento.CODEC.optionalFieldOf("afinidade").forGetter(Vinculo::afinidade)).apply(i, Vinculo::new));
	}

	public static final AttachmentType<Vinculo> VINCULO = AttachmentRegistry.<Vinculo>builder()
			.persistent(Vinculo.CODEC)
			.copyOnDeath()
			.buildAndRegister(Magia.id("torre"));

	private Torre() {
	}

	/** Quantas Pedras de Mana estão empilhadas, sem falhas, logo abaixo do cristal. */
	public static int medir(World mundo, BlockPos cristal) {
		int n = 0;
		BlockPos.Mutable p = cristal.mutableCopy();
		while (n < ALTURA_MAXIMA && mundo.getBlockState(p.move(0, -1, 0)).isOf(ModBlocks.PEDRA_DE_MANA)) n++;
		return n;
	}

	public static float mana(int altura) {
		return altura / BLOCOS_POR_NIVEL * MANA_POR_NIVEL;
	}

	/** Mana máxima extra que a torre dá a este jogador. */
	public static float bonus(PlayerEntity jogador) {
		Vinculo v = jogador.getAttached(VINCULO);
		return v == null ? 0f : mana(v.altura());
	}

	/** A torre ligada ao jogador tem afinidade com este elemento? */
	public static boolean afim(PlayerEntity jogador, Elemento e) {
		Vinculo v = jogador.getAttached(VINCULO);
		return v != null && v.altura() >= BLOCOS_POR_NIVEL && v.afinidade().orElse(null) == e;
	}

	private static Optional<Elemento> afinidadeDe(World mundo, BlockPos cristal) {
		return mundo.getBlockEntity(cristal) instanceof CristalDeManaBlockEntity c ? Optional.ofNullable(c.afinidade()) : Optional.empty();
	}

	public static boolean perto(PlayerEntity jogador) {
		Vinculo v = jogador.getAttached(VINCULO);
		if (v == null || v.altura() < BLOCOS_POR_NIVEL || v.cristal().dimension() != jogador.getWorld().getRegistryKey()) return false;
		double dx = v.cristal().pos().getX() + 0.5 - jogador.getX(), dz = v.cristal().pos().getZ() + 0.5 - jogador.getZ();
		return dx * dx + dz * dz <= DISTANCIA_REGENERACAO * DISTANCIA_REGENERACAO;   // só na horizontal: vale do pé ao topo
	}

	/** Botão direito no cristal: liga o jogador à torre e abre a tela da afinidade. */
	public static boolean ligar(ServerPlayerEntity jogador, ServerWorld mundo, BlockPos cristal) {
		int altura = medir(mundo, cristal);
		if (altura < BLOCOS_POR_NIVEL) {
			jogador.sendMessage(Text.translatable("mensagem.magia.torre.baixa", BLOCOS_POR_NIVEL, altura).formatted(Formatting.RED), true);
			mundo.playSound(null, cristal, SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.BLOCKS, 0.7f, 1.4f);
			return false;
		}
		jogador.setAttached(VINCULO, new Vinculo(GlobalPos.create(mundo.getRegistryKey(), cristal.toImmutable()), altura, afinidadeDe(mundo, cristal)));
		jogador.sendMessage(Text.translatable("mensagem.magia.torre.ligada", altura, (int) mana(altura)).formatted(Formatting.AQUA), true);
		Mana.sincronizar(jogador);
		ServerPlayNetworking.send(jogador, new TorrePayloads.Abrir(cristal, altura, afinidadeDe(mundo, cristal).map(Elemento::ordinal).orElse(-1)));
		return true;
	}

	/** O jogador escolheu uma afinidade na tela. */
	private static void escolher(ServerPlayerEntity jogador, BlockPos cristal, int indice) {
		Vinculo v = jogador.getAttached(VINCULO);
		if (v == null || indice < -1 || indice >= Elemento.MATRIZ.length) return;
		ServerWorld mundo = jogador.getServerWorld();
		// só no cristal em que está ligado, e de perto
		if (!v.cristal().equals(GlobalPos.create(mundo.getRegistryKey(), cristal)) || !jogador.canInteractWithBlockAt(cristal, 4)) return;
		if (!(mundo.getBlockEntity(cristal) instanceof CristalDeManaBlockEntity c)) return;
		c.afinidade(indice < 0 ? null : Elemento.MATRIZ[indice]);
		conferir(jogador, false);
		mundo.spawnParticles(ParticleTypes.ENCHANT, cristal.getX() + 0.5, cristal.getY() + 1.2, cristal.getZ() + 0.5, 40, 0.3, 0.4, 0.3, 0.8);
		mundo.playSound(null, cristal, SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.BLOCKS, 0.8f, 1.6f);
	}

	/** Mede a torre de novo. Só olha áreas carregadas, a não ser que "carregar" seja verdadeiro. */
	private static void conferir(ServerPlayerEntity jogador, boolean carregar) {
		Vinculo v = jogador.getAttached(VINCULO);
		if (v == null) return;
		ServerWorld mundo = jogador.getServer().getWorld(v.cristal().dimension());
		BlockPos pos = v.cristal().pos();
		if (mundo != null) {
			int cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
			if (carregar) mundo.getChunk(cx, cz);
			else if (!mundo.isChunkLoaded(cx, cz)) return;
		}
		if (mundo == null || !mundo.getBlockState(pos).isOf(ModBlocks.CRISTAL_DE_MANA)) {
			jogador.removeAttached(VINCULO);
			jogador.sendMessage(Text.translatable("mensagem.magia.torre.perdida").formatted(Formatting.RED), true);
			jogador.playSoundToPlayer(SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 1f, 0.8f);
			return;
		}
		int altura = medir(mundo, pos);
		Vinculo novo = new Vinculo(v.cristal(), altura, afinidadeDe(mundo, pos));
		if (novo.equals(v)) return;
		jogador.setAttached(VINCULO, novo);
		if (mana(altura) != mana(v.altura())) {
			jogador.sendMessage(Text.translatable("mensagem.magia.torre.mudou", altura, (int) mana(altura))
					.formatted(altura > v.altura() ? Formatting.AQUA : Formatting.RED), true);
		}
	}

	public static void registrar() {
		PayloadTypeRegistry.playS2C().register(TorrePayloads.Abrir.ID, TorrePayloads.Abrir.CODEC);
		PayloadTypeRegistry.playC2S().register(TorrePayloads.Escolher.ID, TorrePayloads.Escolher.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TorrePayloads.Escolher.ID,
				(mensagem, contexto) -> escolher(contexto.player(), mensagem.cristal(), mensagem.afinidade()));
		ServerTickEvents.END_SERVER_TICK.register(servidor -> {
			if (servidor.getTicks() % 20 != 0) return;
			for (ServerPlayerEntity jogador : servidor.getPlayerManager().getPlayerList()) conferir(jogador, false);
		});
		// Ao entrar: a torre pode ter mudado enquanto o jogador estava fora
		ServerPlayConnectionEvents.JOIN.register((rede, envio, servidor) -> conferir(rede.getPlayer(), true));
	}
}
