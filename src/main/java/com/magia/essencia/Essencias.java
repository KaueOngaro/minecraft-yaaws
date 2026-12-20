package com.magia.essencia;

import com.magia.item.EssenciaItem;
import com.magia.item.VarinhaItem;
import com.magia.varinha.VarinhaData;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * O catálogo de essências: de quais mobs caem, a cor do vidrinho, a raridade e o efeito.
 */
public class Essencias {
	/** Raridade do mob: define a chance de queda, a quantidade e a cor do nome. */
	public enum Raridade {
		COMUM(0.04f, 1, Formatting.WHITE),
		INCOMUM(0.15f, 1, Formatting.YELLOW),
		RARO(1.0f, 1, Formatting.AQUA),
		CHEFE(1.0f, 3, Formatting.LIGHT_PURPLE);

		public final float chance;
		public final int quantidade;
		public final Formatting cor;

		Raridade(float chance, int quantidade, Formatting cor) {
			this.chance = chance;
			this.quantidade = quantidade;
			this.cor = cor;
		}

		public String chave() {
			return "raridade.magia." + name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public record Essencia(EntityType<?> tipo, int cor, Raridade raridade, Efeito efeito) {
		public Identifier id() {
			return Registries.ENTITY_TYPE.getId(tipo);
		}
	}

	private static final Map<EntityType<?>, Essencia> CATALOGO = new LinkedHashMap<>();

	static {
		// Comuns (~4%)
		adicionar(EntityType.ZOMBIE, 0x4E8A3A, Raridade.COMUM, Efeito.FOME);
		adicionar(EntityType.SKELETON, 0xD6D6C8, Raridade.COMUM, Efeito.SERVO);
		adicionar(EntityType.SPIDER, 0xA3201E, Raridade.COMUM, Efeito.MARCAS_LONGAS);
		adicionar(EntityType.CREEPER, 0x48C23A, Raridade.COMUM, Efeito.EXPLOSAO_MAIOR);
		adicionar(EntityType.SLIME, 0x8BE86A, Raridade.COMUM, Efeito.QUICAR);
		adicionar(EntityType.SQUID, 0x34466E, Raridade.COMUM, Efeito.CEGAR);
		adicionar(EntityType.CHICKEN, 0xF4F1E6, Raridade.COMUM, Efeito.PENA);
		adicionar(EntityType.RABBIT, 0xC29A6B, Raridade.COMUM, Efeito.CRITICO);
		// Incomuns (~15%)
		adicionar(EntityType.BLAZE, 0xFFA21A, Raridade.INCOMUM, Efeito.CHAO_EM_CHAMAS);
		adicionar(EntityType.ENDERMAN, 0xB04BE0, Raridade.INCOMUM, Efeito.TELEPORTE);
		adicionar(EntityType.MAGMA_CUBE, 0xE0521A, Raridade.INCOMUM, Efeito.QUICAR_E_CHAMAS);
		adicionar(EntityType.WITCH, 0x7A3A94, Raridade.INCOMUM, Efeito.VENENO);
		adicionar(EntityType.GUARDIAN, 0x5FB8A8, Raridade.INCOMUM, Efeito.RAIO_LONGO);
		adicionar(EntityType.GLOW_SQUID, 0x3FF0D0, Raridade.INCOMUM, Efeito.BRILHO);
		adicionar(EntityType.ARMADILLO, 0xC9867A, Raridade.INCOMUM, Efeito.ESCUDO);
		// Raros (garantido)
		adicionar(EntityType.PHANTOM, 0x6A86D6, Raridade.RARO, Efeito.ATRAVESSAR);
		adicionar(EntityType.GHAST, 0xF7F7F7, Raridade.RARO, Efeito.INVOCACAO_REGENERA);
		adicionar(EntityType.BREEZE, 0xA8D4FF, Raridade.RARO, Efeito.EMPURRAO);
		adicionar(EntityType.SHULKER, 0xA77BB0, Raridade.RARO, Efeito.LEVITAR);
		adicionar(EntityType.EVOKER, 0x9AA6A6, Raridade.RARO, Efeito.INVOCACAO_VEXES);
		adicionar(EntityType.WITHER_SKELETON, 0x3A3A3A, Raridade.RARO, Efeito.WITHER);
		adicionar(EntityType.DROWNED, 0x3FB0A3, Raridade.RARO, Efeito.AGUA_EM_TERRA);
		// Chefes (garantido, 3 de uma vez)
		adicionar(EntityType.ENDER_DRAGON, 0xC34CFF, Raridade.CHEFE, Efeito.NUVEM);
		adicionar(EntityType.WITHER, 0x4A4A5E, Raridade.CHEFE, Efeito.WITHER_FORTE);
		adicionar(EntityType.WARDEN, 0x0F6B7A, Raridade.CHEFE, Efeito.ECO_SONICO);
	}

	private static void adicionar(EntityType<?> tipo, int cor, Raridade raridade, Efeito efeito) {
		CATALOGO.put(tipo, new Essencia(tipo, cor, raridade, efeito));
	}

	public static Collection<Essencia> todas() {
		return Collections.unmodifiableCollection(CATALOGO.values());
	}

	public static Optional<Essencia> de(EntityType<?> tipo) {
		return Optional.ofNullable(CATALOGO.get(tipo));
	}

	public static Optional<Essencia> de(Identifier id) {
		return Registries.ENTITY_TYPE.getOrEmpty(id).flatMap(Essencias::de);
	}

	public static void registrar() {
		// Queda: só quando um jogador mata o mob
		ServerLivingEntityEvents.AFTER_DEATH.register((morto, causa) -> {
			if (!(morto.getWorld() instanceof ServerWorld mundo)) return;
			if (!(causa.getAttacker() instanceof PlayerEntity jogador) || morto instanceof PlayerEntity) return;
			Essencia essencia = CATALOGO.get(morto.getType());
			if (essencia == null) return;

			// Pilhagem aumenta a chance em 50% por nível
			int pilhagem = mundo.getRegistryManager().get(RegistryKeys.ENCHANTMENT)
					.getEntry(Enchantments.LOOTING)
					.map(e -> EnchantmentHelper.getLevel(e, jogador.getMainHandStack()))
					.orElse(0);
			float chance = Math.min(1f, essencia.raridade().chance * (1 + 0.5f * pilhagem));
			if (mundo.getRandom().nextFloat() >= chance) return;

			morto.dropStack(EssenciaItem.criar(essencia, essencia.raridade().quantidade));
			mundo.spawnParticles(ParticleTypes.WITCH, morto.getX(), morto.getBodyY(0.5), morto.getZ(),
					12, 0.3, 0.4, 0.3, 0.05);
		});

		// Galinha: sem dano de queda segurando uma varinha com esse núcleo
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entidade, causa, quantidade) -> {
			if (entidade instanceof PlayerEntity jogador && causa.isIn(DamageTypeTags.IS_FALL)) {
				boolean pena = VarinhaItem.naMao(jogador)
						.flatMap(VarinhaData::essencia)
						.map(e -> e.efeito() == Efeito.PENA)
						.orElse(false);
				return !pena;
			}
			return true;
		});
	}
}
