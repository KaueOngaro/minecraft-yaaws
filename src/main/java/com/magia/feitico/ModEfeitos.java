package com.magia.feitico;

import com.magia.Magia;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;

/**
 * Efeitos de status do mod (Marcas e feitiços Pessoais) e as regras de dano ligadas a eles.
 */
public class ModEfeitos {
	/** Fogo × Marca: queima por dentro, 1 de dano por segundo (mais por nível). Água não apaga. */
	public static final RegistryEntry<StatusEffect> BRASA = registrar("brasa", new Periodico(0xE0501A, 20,
			(alvo, nivel) -> alvo.damage(alvo.getDamageSources().magic(), 1f + nivel)));

	/** Necromancia × Marca: o alvo recebe 50% a mais de dano. */
	public static final RegistryEntry<StatusEffect> MALDICAO = registrar("maldicao",
			new Simples(StatusEffectCategory.HARMFUL, 0x5A2A6A));

	/** Trovão × Marca: quando o efeito acaba, um raio cai no alvo. */
	public static final RegistryEntry<StatusEffect> PARA_RAIOS = registrar("para_raios", new Periodico(0xF0D040, -1,
			(alvo, nivel) -> {
				if (!(alvo.getWorld() instanceof ServerWorld mundo)) return;
				LightningEntity raio = EntityType.LIGHTNING_BOLT.create(mundo);
				if (raio != null) {
					raio.refreshPositionAfterTeleport(alvo.getX(), alvo.getY(), alvo.getZ());
					raio.setCosmetic(true);
					mundo.spawnEntity(raio);
				}
				alvo.damage(alvo.getDamageSources().magic(), 8f + 3f * nivel);
			}));

	/** Natureza × Marca: o alvo solta esporos que envenenam quem está perto dele (menos jogadores). */
	public static final RegistryEntry<StatusEffect> ESPOROS = registrar("esporos", new Periodico(0x6A9A3A, 20,
			(alvo, nivel) -> {
				for (LivingEntity perto : alvo.getWorld().getEntitiesByClass(LivingEntity.class,
						alvo.getBoundingBox().expand(3), e -> e != alvo && !(e instanceof PlayerEntity))) {
					perto.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 0));
				}
				alvo.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 40, 0));
				if (alvo.getWorld() instanceof ServerWorld mundo) {
					mundo.spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, alvo.getX(), alvo.getBodyY(0.5), alvo.getZ(), 12, 1.2, 0.5, 1.2, 0);
				}
			}));

	// ----- Pessoais -----

	/** Fogo × Pessoal: quem te bate pega fogo. */
	public static final RegistryEntry<StatusEffect> MANTO_DE_CHAMAS = registrar("manto_de_chamas",
			new Simples(StatusEffectCategory.BENEFICIAL, 0xFF7A20));

	/** Gelo × Pessoal: quem te bate fica lento. */
	public static final RegistryEntry<StatusEffect> ARMADURA_DE_GELO = registrar("armadura_de_gelo",
			new Simples(StatusEffectCategory.BENEFICIAL, 0x9FE8FF));

	/** Necromancia × Pessoal: seus golpes roubam vida. */
	public static final RegistryEntry<StatusEffect> VAMPIRISMO = registrar("vampirismo",
			new Simples(StatusEffectCategory.BENEFICIAL, 0x8A1A2A));

	/** Terra × Pessoal: você não é empurrado. */
	public static final RegistryEntry<StatusEffect> PELE_DE_PEDRA = registrar("pele_de_pedra",
			new Simples(StatusEffectCategory.BENEFICIAL, 0x8A7A6A)
					.addAttributeModifier(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, Magia.id("pele_de_pedra"),
							1.0, EntityAttributeModifier.Operation.ADD_VALUE));

	/** Marca de quem é servo invocado (esqueletos da Necromancia). */
	public static final String TAG_SERVO = "magia_servo";

	private static final ThreadLocal<Boolean> REPETINDO = ThreadLocal.withInitial(() -> false);

	private static RegistryEntry<StatusEffect> registrar(String nome, StatusEffect efeito) {
		return Registry.registerReference(Registries.STATUS_EFFECT, Magia.id(nome), efeito);
	}

	public static void registrar() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((alvo, fonte, quantia) -> {
			Entity atacante = fonte.getAttacker();

			// Servos não machucam jogadores nem outros servos
			if (atacante != null && atacante.getCommandTags().contains(TAG_SERVO)
					&& (alvo instanceof PlayerEntity || alvo.getCommandTags().contains(TAG_SERVO))) {
				return false;
			}

			// Manto de Chamas / Armadura de Gelo: devolvem o golpe
			if (atacante instanceof LivingEntity agressor && agressor != alvo) {
				if (alvo.hasStatusEffect(MANTO_DE_CHAMAS)) agressor.setOnFireFor(4);
				if (alvo.hasStatusEffect(ARMADURA_DE_GELO)) {
					agressor.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
					agressor.setFrozenTicks(Math.max(agressor.getFrozenTicks(), 100));
				}
			}

			// Maldição: troca o dano recebido por 1,5× o valor
			if (REPETINDO.get() || !alvo.hasStatusEffect(MALDICAO)) return true;
			REPETINDO.set(true);
			try {
				alvo.damage(fonte, quantia * 1.5f);
			} finally {
				REPETINDO.set(false);
			}
			return false;
		});

		// Pacto de Sangue: cura 30% do dano causado
		ServerLivingEntityEvents.AFTER_DAMAGE.register((alvo, fonte, base, causado, bloqueado) -> {
			if (fonte.getAttacker() instanceof LivingEntity agressor && agressor != alvo
					&& agressor.hasStatusEffect(VAMPIRISMO) && causado > 0) {
				agressor.heal(causado * 0.3f);
			}
		});
	}

	private static class Simples extends StatusEffect {
		Simples(StatusEffectCategory categoria, int cor) {
			super(categoria, cor);
		}
	}

	/** Efeito que faz algo a cada "intervalo" ticks (ou, com -1, só quando acaba). */
	private static class Periodico extends StatusEffect {
		interface Acao {
			void aplicar(LivingEntity alvo, int nivel);
		}

		private final int intervalo;
		private final Acao acao;

		Periodico(int cor, int intervalo, Acao acao) {
			super(StatusEffectCategory.HARMFUL, cor);
			this.intervalo = intervalo;
			this.acao = acao;
		}

		@Override
		public boolean canApplyUpdateEffect(int duracao, int nivel) {
			return intervalo < 0 ? duracao == 1 : duracao % intervalo == 0;
		}

		@Override
		public boolean applyUpdateEffect(LivingEntity alvo, int nivel) {
			acao.aplicar(alvo, nivel);
			return true;
		}
	}
}
