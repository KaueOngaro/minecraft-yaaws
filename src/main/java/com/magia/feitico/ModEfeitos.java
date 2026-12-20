package com.magia.feitico;

import com.magia.Magia;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

/**
 * Efeitos de status do mod (as Marcas).
 */
public class ModEfeitos {
	/** Fogo × Marca: queima por dentro, 1 de dano por segundo (mais por nível). Água não apaga. */
	public static final RegistryEntry<StatusEffect> BRASA = Registry.registerReference(Registries.STATUS_EFFECT,
			Magia.id("brasa"), new Brasa());

	/** Necromancia × Marca: o alvo recebe 50% a mais de dano. */
	public static final RegistryEntry<StatusEffect> MALDICAO = Registry.registerReference(Registries.STATUS_EFFECT,
			Magia.id("maldicao"), new Simples(StatusEffectCategory.HARMFUL, 0x5A2A6A));

	private static final ThreadLocal<Boolean> REPETINDO = ThreadLocal.withInitial(() -> false);

	public static void registrar() {
		// Maldição: troca o dano recebido por 1,5× o valor
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((alvo, fonte, quantia) -> {
			if (REPETINDO.get() || !alvo.hasStatusEffect(MALDICAO)) return true;
			REPETINDO.set(true);
			try {
				alvo.damage(fonte, quantia * 1.5f);
			} finally {
				REPETINDO.set(false);
			}
			return false;
		});
	}

	private static class Simples extends StatusEffect {
		Simples(StatusEffectCategory categoria, int cor) {
			super(categoria, cor);
		}
	}

	private static class Brasa extends StatusEffect {
		Brasa() {
			super(StatusEffectCategory.HARMFUL, 0xE0501A, ParticleTypes.FLAME);
		}

		@Override
		public boolean canApplyUpdateEffect(int duracao, int nivel) {
			return duracao % 20 == 0;
		}

		@Override
		public boolean applyUpdateEffect(LivingEntity alvo, int nivel) {
			alvo.damage(alvo.getDamageSources().magic(), 1f + nivel);
			return true;
		}
	}
}
