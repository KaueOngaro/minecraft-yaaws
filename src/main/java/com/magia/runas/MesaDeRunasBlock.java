package com.magia.runas;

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
 * A Mesa de Runas: onde o mago grava modificadores em feitiços que já estão no grimório.
 */
public class MesaDeRunasBlock extends Block {
	private static final Text TITULO = Text.translatable("block.magia.mesa_de_runas");

	private static final VoxelShape FORMATO = VoxelShapes.union(
			Block.createCuboidShape(1, 0, 1, 15, 2, 15),     // base
			Block.createCuboidShape(4, 2, 4, 12, 10, 12),    // coluna
			Block.createCuboidShape(0, 10, 0, 16, 13, 16));  // tampo

	public MesaDeRunasBlock(Settings settings) {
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
						new MesaDeRunasScreenHandler(syncId, inventario, ScreenHandlerContext.create(world, pos)),
				TITULO);
	}

	/** O círculo de runas do tampo solta faíscas roxas. */
	@Override
	public void randomDisplayTick(BlockState estado, World world, BlockPos pos, Random random) {
		if (random.nextInt(2) == 0) {
			double a = random.nextDouble() * Math.PI * 2;
			world.addParticle(ParticleTypes.PORTAL,
					pos.getX() + 0.5 + Math.cos(a) * 0.34, pos.getY() + 0.85, pos.getZ() + 0.5 + Math.sin(a) * 0.34, 0, 0.15, 0);
		}
		if (random.nextInt(5) == 0) {
			world.addParticle(ParticleTypes.ENCHANT,
					pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5, (random.nextDouble() - 0.5) * 0.4, -0.5, (random.nextDouble() - 0.5) * 0.4);
		}
	}
}
