package com.magia.feitico;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.AffineTransformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Visual do feitiço Raízes: raízes de mangue saem do chão, crescem e se enrolam nas pernas
 * de cada mob preso, e somem quando o efeito acaba. São "block displays" do próprio Minecraft.
 */
public final class Raizes {
	private static final String ETIQUETA = "magia_raiz";
	private static final int PEDACOS = 5;

	private record Raiz(ServerWorld mundo, UUID id, long fim, AffineTransformation cheia, boolean[] cresceu) {
	}

	private static final List<Raiz> RAIZES = new ArrayList<>();

	private Raizes() {
	}

	public static void registrar() {
		ServerTickEvents.END_WORLD_TICK.register(mundo -> {
			if (!RAIZES.isEmpty()) {
				RAIZES.removeIf(r -> {
					if (r.mundo() != mundo) return false;
					Entity e = mundo.getEntity(r.id());
					if (!(e instanceof DisplayEntity d)) return true;
					if (!r.cresceu()[0]) {   // no tick seguinte: cresce do chão até o tamanho cheio
						d.setStartInterpolation(0);
						d.setInterpolationDuration(8);
						d.setTransformation(r.cheia());
						r.cresceu()[0] = true;
					}
					if (mundo.getTime() >= r.fim()) {
						mundo.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.getDefaultState()),
								d.getX(), d.getY() + 0.4, d.getZ(), 6, 0.1, 0.3, 0.1, 0.05);
						d.discard();
						return true;
					}
					return false;
				});
			}
			// Faxina: raízes que sobraram de um jogo fechado de repente
			if (mundo.getTime() % 200 == 0) {
				Set<UUID> vivas = new HashSet<>();
				for (Raiz r : RAIZES) vivas.add(r.id());
				for (Entity e : mundo.iterateEntities()) {
					if (e instanceof DisplayEntity && e.getCommandTags().contains(ETIQUETA) && !vivas.contains(e.getUuid())) e.discard();
				}
			}
		});
		ServerLifecycleEvents.SERVER_STOPPING.register(servidor -> {
			for (Raiz r : RAIZES) {
				Entity e = r.mundo().getEntity(r.id());
				if (e != null) e.discard();
			}
			RAIZES.clear();
		});
	}

	/** Raízes em volta das pernas do alvo, durando "ticks". */
	public static void prender(ServerWorld mundo, LivingEntity alvo, int ticks) {
		double raio = alvo.getWidth() / 2 + 0.15;
		float altura = Math.min(1.4f, alvo.getHeight() * 0.55f);
		for (int i = 0; i < PEDACOS; i++) {
			double a = i * Math.PI * 2 / PEDACOS + mundo.random.nextDouble() * 0.4;
			double x = alvo.getX() + Math.cos(a) * raio, z = alvo.getZ() + Math.sin(a) * raio;
			float grossura = 0.22f + mundo.random.nextFloat() * 0.12f;
			float alto = altura * (0.7f + mundo.random.nextFloat() * 0.5f);
			// inclina a ponta para dentro (abraçando o alvo) e dá um giro qualquer
			Quaternionf inclinar = new Quaternionf().rotateAxis((float) Math.toRadians(-28 - mundo.random.nextInt(14)),
					(float) Math.sin(a), 0, (float) -Math.cos(a));
			Quaternionf girar = new Quaternionf().rotateY(mundo.random.nextFloat() * 6.28f);
			spawnar(mundo, x, alvo.getY() - 0.15, z, Blocks.MANGROVE_ROOTS.getDefaultState(), grossura, alto, inclinar, girar, ticks);
		}
		// uma raiz mais fina por cima, cruzando
		Quaternionf deitada = new Quaternionf().rotateAxis((float) Math.toRadians(70), 1, 0, 0);
		spawnar(mundo, alvo.getX(), alvo.getY() + altura * 0.4, alvo.getZ() - raio, Blocks.MANGROVE_ROOTS.getDefaultState(),
				0.16f, (float) raio * 2.2f, deitada, new Quaternionf(), ticks);
		mundo.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.getDefaultState()),
				alvo.getX(), alvo.getY() + 0.1, alvo.getZ(), 20, raio, 0.05, raio, 0.1);
	}

	private static void spawnar(ServerWorld mundo, double x, double y, double z, BlockState bloco, float grossura, float alto,
			Quaternionf inclinar, Quaternionf girar, int ticks) {
		DisplayEntity.BlockDisplayEntity d = EntityType.BLOCK_DISPLAY.create(mundo);
		if (d == null) return;
		d.setBlockState(bloco);
		d.refreshPositionAndAngles(x, y, z, 0, 0);
		d.addCommandTag(ETIQUETA);
		Vector3f escalaCheia = new Vector3f(grossura, alto, grossura);
		d.setTransformation(transformacao(inclinar, girar, new Vector3f(grossura, 0.01f, grossura)));
		mundo.spawnEntity(d);
		RAIZES.add(new Raiz(mundo, d.getUuid(), mundo.getTime() + ticks, transformacao(inclinar, girar, escalaCheia), new boolean[]{false}));
	}

	/** Gira e escala o bloco em volta do meio da base (assim ele "brota" do chão no lugar certo). */
	private static AffineTransformation transformacao(Quaternionf inclinar, Quaternionf girar, Vector3f escala) {
		Vector3f base = new Vector3f(0.5f, 0, 0.5f);
		girar.transform(base);
		base.mul(escala);
		inclinar.transform(base);
		return new AffineTransformation(base.negate(), new Quaternionf(inclinar), escala, new Quaternionf(girar));
	}
}
