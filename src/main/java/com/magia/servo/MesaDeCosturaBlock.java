package com.magia.servo;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.state.StateManager;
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
 * A Mesa de Costura: onde as partes de mobs são costuradas num corpo.
 * O corpo fica deitado em cima da mesa até um feitiço de Necromancia dar vida a ele.
 */
public class MesaDeCosturaBlock extends HorizontalFacingBlock {
	public static final com.mojang.serialization.MapCodec<MesaDeCosturaBlock> CODEC = createCodec(MesaDeCosturaBlock::new);
	private static final Text TITULO = Text.translatable("block.magia.mesa_de_costura");

	private static final VoxelShape FORMATO = VoxelShapes.union(
			Block.createCuboidShape(0, 12, 0, 16, 16, 16),   // tampo
			Block.createCuboidShape(1, 0, 1, 4, 12, 4),
			Block.createCuboidShape(12, 0, 1, 15, 12, 4),
			Block.createCuboidShape(1, 0, 12, 4, 12, 15),
			Block.createCuboidShape(12, 0, 12, 15, 12, 15));

	public MesaDeCosturaBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(FACING, net.minecraft.util.math.Direction.NORTH));
	}

	@Override
	protected com.mojang.serialization.MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> construtor) {
		construtor.add(FACING);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext contexto) {
		return getDefaultState().with(FACING, contexto.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState estado, BlockView mundo, BlockPos pos, ShapeContext contexto) {
		return FORMATO;
	}

	@Override
	protected ActionResult onUse(BlockState estado, World world, BlockPos pos, PlayerEntity jogador, BlockHitResult hit) {
		if (!world.isClient()) jogador.openHandledScreen(estado.createScreenHandlerFactory(world, pos));
		return ActionResult.success(world.isClient());
	}

	@Override
	protected NamedScreenHandlerFactory createScreenHandlerFactory(BlockState estado, World world, BlockPos pos) {
		return new SimpleNamedScreenHandlerFactory(
				(syncId, inventario, jogador) -> new MesaDeCosturaScreenHandler(syncId, inventario, ScreenHandlerContext.create(world, pos)),
				TITULO);
	}

	/** Uma faísca de vez em quando, como se a mesa estivesse carregada. */
	@Override
	public void randomDisplayTick(BlockState estado, World world, BlockPos pos, Random random) {
		if (random.nextInt(6) == 0) {
			world.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + random.nextDouble(), pos.getY() + 1.02, pos.getZ() + random.nextDouble(), 0, 0.05, 0);
		}
	}
}
