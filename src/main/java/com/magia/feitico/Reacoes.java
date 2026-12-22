package com.magia.feitico;

import com.magia.Elemento;
import net.minecraft.block.AbstractCandleBlock;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.CandleCakeBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.RaycastContext;

/**
 * Como as magias mexem com os blocos em volta de onde batem:
 * - Fogo: incendeia o que queima, acende fogueiras e velas, derrete gelo e neve.
 * - Gelo: congela a superfície da água parada e abafa o fogo.
 * - Água: apaga fogo, fogueiras, velas e quem estiver em chamas.
 */
public final class Reacoes {
	private Reacoes() {
	}

	/** chance = de 0 a 1, quanto do que pode queimar pega fogo de uma vez (só vale para o Fogo). */
	public static void reagir(ServerWorld mundo, Entity conjurador, Elemento e, Vec3d centro, double raio, float chance) {
		if (e != Elemento.FOGO && e != Elemento.GELO && e != Elemento.AGUA) return;
		PlayerEntity jogador = conjurador instanceof PlayerEntity p ? p : null;
		if (jogador != null && !jogador.canModifyBlocks()) return;   // modo aventura

		int mudou = 0;
		int r = (int) Math.ceil(raio);
		BlockPos meio = BlockPos.ofFloored(centro);
		for (BlockPos p : BlockPos.iterate(meio.add(-r, -r, -r), meio.add(r, r, r))) {
			if (p.toCenterPos().squaredDistanceTo(centro) > (raio + 0.5) * (raio + 0.5)) continue;
			if (!mundo.isChunkLoaded(p) || jogador != null && !mundo.canPlayerModifyAt(jogador, p)) continue;
			BlockState estado = mundo.getBlockState(p);
			boolean feito = switch (e) {
				case FOGO -> derreter(mundo, p, estado) || acender(mundo, p, estado)
						|| mundo.getRandom().nextFloat() < chance && incendiar(mundo, p, estado, conjurador);
				case GELO -> congelar(mundo, p, estado) || apagar(mundo, p, estado, jogador);
				default -> apagar(mundo, p, estado, jogador);
			};
			if (feito) mudou++;
		}
		if (e == Elemento.AGUA) {
			for (LivingEntity vivo : mundo.getEntitiesByClass(LivingEntity.class, Box.of(centro, raio * 2, raio * 2, raio * 2), Entity::isOnFire)) {
				vivo.extinguish();
				mudou++;
			}
		}
		if (mudou == 0) return;
		var som = switch (e) {
			case FOGO -> SoundEvents.ITEM_FIRECHARGE_USE;
			case GELO -> SoundEvents.BLOCK_GLASS_PLACE;
			default -> SoundEvents.BLOCK_FIRE_EXTINGUISH;
		};
		mundo.playSound(null, centro.x, centro.y, centro.z, som, SoundCategory.BLOCKS, 0.6f, e == Elemento.GELO ? 1.4f : 1.1f);
	}

	/** O raio de fogo é preciso: só mexe no bloco em que bate (derrete, acende) ou no espaço logo à frente dele (chama). */
	public static void raioDeFogo(ServerWorld mundo, PlayerEntity jogador, Vec3d fim, float chance) {
		if (!jogador.canModifyBlocks()) return;
		Vec3d dentro = jogador.getRotationVec(1f).multiply(0.02);
		BlockPos bloco = BlockPos.ofFloored(fim.add(dentro)), frente = BlockPos.ofFloored(fim.subtract(dentro));
		if (!mundo.canPlayerModifyAt(jogador, bloco) || !mundo.canPlayerModifyAt(jogador, frente)) return;
		BlockState estado = mundo.getBlockState(bloco);
		boolean mudou = derreter(mundo, bloco, estado) || acender(mundo, bloco, estado)
				|| mundo.getRandom().nextFloat() < chance && incendiar(mundo, frente, mundo.getBlockState(frente), jogador);
		if (mudou) mundo.playSound(null, frente, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 0.6f, 1.1f);
	}

	// ---------- Fogo ----------

	/** Gelo comum vira água; os mais duros derretem um estágio por vez (azul → compactado → comum). */
	private static boolean derreter(ServerWorld mundo, BlockPos p, BlockState estado) {
		if (estado.isOf(Blocks.BLUE_ICE)) {
			mundo.setBlockState(p, Blocks.PACKED_ICE.getDefaultState());
		} else if (estado.isOf(Blocks.PACKED_ICE)) {
			mundo.setBlockState(p, Blocks.ICE.getDefaultState());
		} else if (estado.isOf(Blocks.ICE) || estado.isOf(Blocks.FROSTED_ICE)) {
			if (mundo.getDimension().ultrawarm()) mundo.removeBlock(p, false);   // no Nether a água evapora
			else mundo.setBlockState(p, Blocks.WATER.getDefaultState());
		} else if (estado.isOf(Blocks.SNOW) || estado.isOf(Blocks.SNOW_BLOCK) || estado.isOf(Blocks.POWDER_SNOW)) {
			mundo.removeBlock(p, false);
		} else {
			return false;
		}
		vapor(mundo, p);
		return true;
	}

	private static boolean acender(ServerWorld mundo, BlockPos p, BlockState estado) {
		if (!CampfireBlock.canBeLit(estado) && !CandleBlock.canBeLit(estado) && !CandleCakeBlock.canBeLit(estado)) return false;
		return mundo.setBlockState(p, estado.with(Properties.LIT, true), Block.NOTIFY_ALL_AND_REDRAW);
	}

	/** Põe fogo no ar (ou no mato) encostado em algo que queima. Com doFireTick desligado, não põe. */
	private static boolean incendiar(ServerWorld mundo, BlockPos p, BlockState estado, Entity conjurador) {
		if (!mundo.getGameRules().getBoolean(GameRules.DO_FIRE_TICK)) return false;
		boolean mato = estado.isReplaceable() && estado.isBurnable() && estado.getFluidState().isEmpty();
		if (!estado.isAir() && !mato) return false;
		if (conjurador != null && conjurador.getBoundingBox().expand(0.6).intersects(new Box(p))) return false;   // não em cima de quem conjurou
		if (!mato && !encostaEmAlgoQueQueima(mundo, p)) return false;
		BlockState fogo = AbstractFireBlock.getState(mundo, p);
		if (!fogo.canPlaceAt(mundo, p)) return false;
		return mundo.setBlockState(p, fogo, Block.NOTIFY_ALL_AND_REDRAW);
	}

	private static boolean encostaEmAlgoQueQueima(ServerWorld mundo, BlockPos p) {
		if (mundo.getBlockState(p.down()).isIn(BlockTags.INFINIBURN_OVERWORLD)) return true;   // netherrack e magma
		for (Direction d : Direction.values()) {
			if (mundo.getBlockState(p.offset(d)).isBurnable()) return true;
		}
		return false;
	}

	// ---------- Gelo ----------

	/** Só a camada de cima da água parada, e nunca onde há alguém nadando. */
	private static boolean congelar(ServerWorld mundo, BlockPos p, BlockState estado) {
		if (!estado.isOf(Blocks.WATER) || !estado.getFluidState().isStill()) return false;
		if (!mundo.getBlockState(p.up()).isAir()) return false;
		BlockState gelo = Blocks.ICE.getDefaultState();
		if (!mundo.canPlace(gelo, p, ShapeContext.absent())) return false;
		mundo.setBlockState(p, gelo);
		mundo.spawnParticles(ParticleTypes.SNOWFLAKE, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0.01);
		return true;
	}

	// ---------- Água ----------

	private static boolean apagar(ServerWorld mundo, BlockPos p, BlockState estado, PlayerEntity jogador) {
		if (estado.getBlock() instanceof AbstractFireBlock) {
			mundo.removeBlock(p, false);
		} else if (CampfireBlock.isLitCampfire(estado)) {
			CampfireBlock.extinguish(jogador, mundo, p, estado);
			mundo.setBlockState(p, estado.with(Properties.LIT, false), Block.NOTIFY_ALL_AND_REDRAW);
		} else if (AbstractCandleBlock.isLitCandle(estado)) {
			AbstractCandleBlock.extinguish(jogador, estado, mundo, p);
		} else {
			return false;
		}
		vapor(mundo, p);
		return true;
	}

	private static void vapor(ServerWorld mundo, BlockPos p) {
		mundo.spawnParticles(ParticleTypes.CLOUD, p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5, 3, 0.25, 0.2, 0.25, 0.02);
	}

	// ---------- Projéteis ----------

	/** Onde o projétil bateu na superfície da água neste tick, ou null. Quem já nasceu dentro d'água não conta. */
	public static Vec3d superficieCruzada(Entity projetil, Vec3d antes) {
		BlockPos bloco = BlockPos.ofFloored(antes);
		var liquido = projetil.getWorld().getFluidState(bloco);
		// a água parada não enche o bloco até em cima: quem está nesse vão ainda não entrou nela
		if (liquido.isOf(Fluids.WATER) && antes.y < bloco.getY() + liquido.getHeight(projetil.getWorld(), bloco)) return null;
		var hit = projetil.getWorld().raycast(new RaycastContext(antes, projetil.getPos(),
				RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.SOURCE_ONLY, projetil));
		if (hit.getType() == HitResult.Type.MISS || !projetil.getWorld().getFluidState(hit.getBlockPos()).isOf(Fluids.WATER)) return null;
		return hit.getPos();
	}
}
