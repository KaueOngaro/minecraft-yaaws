package com.magia.feitico;

import com.magia.Elemento;
import com.magia.entity.ProjetilMagicoEntity;
import com.magia.mana.Mana;
import com.magia.varinha.Atributos;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Os três feitiços básicos que todo grimório já traz (seção Arcano):
 * Light (uma luz fraca onde você mira), Mana Blast (projétil com o dano de uma espada de pedra)
 * e Refreshness (apaga o fogo e tira o veneno, mas gasta toda a mana e deixa tonto).
 */
public final class Basicos {
	/** Dano de uma espada de pedra. */
	public static final float DANO_MANA_BLAST = 5f;
	/** Brilho da luz (0–15): fraca, como uma tocha bem apagada. */
	public static final int BRILHO = 8;
	/** Quanto a luz dura numa varinha comum, em segundos. */
	public static final int DURACAO_LUZ = 60;
	/** Mana mínima para conseguir lançar a Refreshness (que gasta toda a mana). */
	public static final float MANA_MINIMA_REFRESH = 90f;
	/** Se quem acendeu se afastar mais que isso (em blocos), a luz apaga. */
	public static final double DISTANCIA_LUZ = 16;

	private record Luz(RegistryKey<World> mundo, BlockPos pos, long fim, java.util.UUID dono) {
	}

	private static final List<Luz> LUZES = new ArrayList<>();

	private Basicos() {
	}

	public static void registrar() {
		ServerTickEvents.END_WORLD_TICK.register(mundo -> {
			if (mundo.getTime() % 10 != 0 || LUZES.isEmpty()) return;
			LUZES.removeIf(l -> {
				if (l.mundo() != mundo.getRegistryKey()) return false;
				PlayerEntity dono = mundo.getPlayerByUuid(l.dono());
				boolean acabou = mundo.getTime() >= l.fim() || dono == null
						|| dono.squaredDistanceTo(Vec3d.ofCenter(l.pos())) > DISTANCIA_LUZ * DISTANCIA_LUZ;
				if (acabou || !mundo.getBlockState(l.pos()).isOf(Blocks.LIGHT)) {
					if (mundo.getBlockState(l.pos()).isOf(Blocks.LIGHT)) mundo.removeBlock(l.pos(), false);
					return true;
				}
				// um brilho suave para dar para ver onde está
				if (mundo.random.nextInt(3) == 0) {
					mundo.spawnParticles(ParticleTypes.END_ROD, l.pos().getX() + 0.5, l.pos().getY() + 0.5, l.pos().getZ() + 0.5, 1, 0.15, 0.15, 0.15, 0.005);
				}
				return false;
			});
		});
		// Ao fechar o jogo, apaga todas (assim nenhuma luz fica para sempre no mundo)
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(servidor -> {
			for (Luz l : LUZES) {
				ServerWorld mundo = servidor.getWorld(l.mundo());
				if (mundo != null && mundo.getBlockState(l.pos()).isOf(Blocks.LIGHT)) mundo.removeBlock(l.pos(), false);
			}
			LUZES.clear();
		});
	}

	/** Refreshness gasta toda a mana: quanto é isso agora. */
	public static float custoRefresh(PlayerEntity jogador) {
		return Mana.obter(jogador);
	}

	public static void conjurar(ServerWorld mundo, ServerPlayerEntity jogador, Manifestacao m, Atributos a, float velocidade) {
		switch (m) {
			case AREA -> luz(mundo, jogador, a);
			case PROJETIL -> {
				ProjetilMagicoEntity p = new ProjetilMagicoEntity(mundo, jogador, Elemento.ARCANO);
				p.configurar(DANO_MANA_BLAST, 1f, null);
				p.setVelocity(jogador, jogador.getPitch(), jogador.getYaw(), 0f, velocidade, 0f);
				mundo.spawnEntity(p);
				mundo.playSound(null, jogador.getBlockPos(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.PLAYERS, 0.6f, 1.6f);
			}
			case PESSOAL -> refrescar(mundo, jogador);
			default -> {
			}
		}
	}

	private static void luz(ServerWorld mundo, ServerPlayerEntity jogador, Atributos a) {
		Vec3d alvo = jogador.isSneaking() ? jogador.getEyePos() : Conjuracao.pontoMirado(jogador, 20);
		BlockPos pos = BlockPos.ofFloored(alvo);
		if (!mundo.getBlockState(pos).isAir()) pos = BlockPos.ofFloored(alvo.subtract(jogador.getRotationVec(1f).multiply(0.6)));
		if (!mundo.getBlockState(pos).isAir()) pos = pos.up();
		if (!mundo.getBlockState(pos).isAir()) {
			jogador.sendMessage(Text.translatable("mensagem.magia.luz.sem_lugar").formatted(Formatting.GRAY), true);
			return;
		}
		mundo.setBlockState(pos, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, BRILHO));
		long ticks = Math.round(20 * DURACAO_LUZ * Conjuracao.duracao(a));
		LUZES.add(new Luz(mundo.getRegistryKey(), pos.toImmutable(), mundo.getTime() + ticks, jogador.getUuid()));
		mundo.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.2, 0.2, 0.2, 0.03);
		mundo.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.8f, 1.8f);
	}

	private static void refrescar(ServerWorld mundo, ServerPlayerEntity jogador) {
		jogador.extinguish();
		jogador.setFireTicks(0);
		jogador.removeStatusEffect(StatusEffects.POISON);
		// o preço: tonto por um tempo (o efeito de náusea do Minecraft)
		jogador.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0));
		mundo.spawnParticles(ParticleTypes.SPLASH, jogador.getX(), jogador.getY() + 1, jogador.getZ(), 40, 0.4, 0.6, 0.4, 0.1);
		mundo.spawnParticles(ParticleTypes.CLOUD, jogador.getX(), jogador.getY() + 1, jogador.getZ(), 10, 0.4, 0.5, 0.4, 0.02);
		mundo.playSound(null, jogador.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE, SoundCategory.PLAYERS, 0.8f, 1.2f);
	}
}
