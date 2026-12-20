package com.magia.altar;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * O Altar Arcano: onde o mago escreve feitiços no grimório, pagando com reagentes.
 */
public class AltarBlock extends Block {
	private static final Text TITULO = Text.translatable("block.magia.altar_arcano");

	private static final VoxelShape FORMATO = VoxelShapes.union(
			Block.createCuboidShape(0, 0, 0, 16, 4, 16),     // base
			Block.createCuboidShape(3, 4, 3, 13, 11, 13),    // coluna
			Block.createCuboidShape(0, 11, 0, 16, 14, 16));  // tampo

	/** Posições das 4 velas nos cantos (em 16 avos). */
	private static final double[][] VELAS = {{2, 2}, {14, 2}, {2, 14}, {14, 14}};

	public AltarBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState estado, BlockView mundo, BlockPos pos, ShapeContext contexto) {
		return FORMATO;
	}

	@Override
	protected ActionResult onUse(BlockState estado, World world, BlockPos pos, PlayerEntity jogador, BlockHitResult hit) {
		if (!world.isClient()) {
			jogador.openHandledScreen(estado.createScreenHandlerFactory(world, pos));
		}
		return ActionResult.success(world.isClient());
	}

	@Override
	protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState estado, World world, BlockPos pos) {
		return new SimpleNamedScreenHandlerFactory(
				(syncId, inventario, jogador) ->
						new AltarScreenHandler(syncId, inventario, ScreenHandlerContext.create(world, pos)),
				TITULO);
	}

	/** Velas acesas e runas soltando letrinhas mágicas. */
	@Override
	public void randomDisplayTick(BlockState estado, World world, BlockPos pos, Random random) {
		for (double[] vela : VELAS) {
			if (random.nextInt(3) == 0) {
				world.addParticle(ParticleTypes.SMALL_FLAME,
						pos.getX() + vela[0] / 16, pos.getY() + 17.4 / 16, pos.getZ() + vela[1] / 16, 0, 0, 0);
			}
		}
		if (random.nextInt(2) == 0) {
			world.addParticle(ParticleTypes.ENCHANT,
					pos.getX() + 0.5 + (random.nextDouble() - 0.5), pos.getY() + 1.6, pos.getZ() + 0.5 + (random.nextDouble() - 0.5),
					0, -0.6, 0);
		}
		if (random.nextInt(4) == 0) {
			world.addParticle(ParticleTypes.WITCH,
					pos.getX() + 0.5, pos.getY() + 1.25, pos.getZ() + 0.5, 0, 0.02, 0);
		}
	}
}
