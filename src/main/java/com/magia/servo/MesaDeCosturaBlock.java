package com.magia.servo;

import com.magia.bloco.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

/**
 * A Mesa de Costura: uma laje de pedra comprida, como uma cama (2 blocos).
 * FACING aponta do pé para a cabeceira. A cabeceira guarda o inventário e a lógica;
 * o pé tem os três potes (carne podre, ossos e linha).
 */
public class MesaDeCosturaBlock extends HorizontalFacingBlock implements BlockEntityProvider {
	public static final com.mojang.serialization.MapCodec<MesaDeCosturaBlock> CODEC = createCodec(MesaDeCosturaBlock::new);
	public static final EnumProperty<BedPart> PARTE = Properties.BED_PART;
	/** Altura do tampo (o corpo fica deitado aqui). */
	public static final double ALTURA = 10 / 16.0;
	private static final VoxelShape FORMATO = Block.createCuboidShape(0, 0, 0, 16, 10, 16);

	public MesaDeCosturaBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(PARTE, BedPart.FOOT));
	}

	@Override
	protected com.mojang.serialization.MapCodec<? extends HorizontalFacingBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> construtor) {
		construtor.add(FACING, PARTE);
	}

	/** Para onde fica a outra metade. */
	private static Direction paraOutra(BlockState estado) {
		return estado.get(PARTE) == BedPart.FOOT ? estado.get(FACING) : estado.get(FACING).getOpposite();
	}

	public static BlockPos cabeceira(BlockState estado, BlockPos pos) {
		return estado.get(PARTE) == BedPart.HEAD ? pos : pos.offset(estado.get(FACING));
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext contexto) {
		Direction frente = contexto.getHorizontalPlayerFacing();
		BlockPos outra = contexto.getBlockPos().offset(frente);
		World mundo = contexto.getWorld();
		if (!mundo.getBlockState(outra).canReplace(contexto) || !mundo.getWorldBorder().contains(outra)) return null;
		return getDefaultState().with(FACING, frente).with(PARTE, BedPart.FOOT);
	}

	@Override
	public void onPlaced(World mundo, BlockPos pos, BlockState estado, LivingEntity quem, ItemStack stack) {
		super.onPlaced(mundo, pos, estado, quem, stack);
		if (!mundo.isClient()) {
			mundo.setBlockState(pos.offset(estado.get(FACING)), estado.with(PARTE, BedPart.HEAD), Block.NOTIFY_ALL);
		}
	}

	@Override
	protected BlockState getStateForNeighborUpdate(BlockState estado, Direction direcao, BlockState vizinho, WorldAccess mundo,
			BlockPos pos, BlockPos posVizinho) {
		if (direcao == paraOutra(estado)) {
			boolean inteira = vizinho.isOf(this) && vizinho.get(PARTE) != estado.get(PARTE);
			return inteira ? estado : Blocks.AIR.getDefaultState();
		}
		return super.getStateForNeighborUpdate(estado, direcao, vizinho, mundo, pos, posVizinho);
	}

	@Override
	protected void onStateReplaced(BlockState estado, World mundo, BlockPos pos, BlockState novo, boolean movido) {
		if (!estado.isOf(novo.getBlock()) && mundo.getBlockEntity(pos) instanceof MesaDeCosturaBlockEntity mesa) {
			ItemScatterer.spawn(mundo, pos, mesa.inventario);
		}
		super.onStateReplaced(estado, mundo, pos, novo, movido);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState estado, BlockView mundo, BlockPos pos, ShapeContext contexto) {
		return FORMATO;
	}

	@Override
	protected ActionResult onUse(BlockState estado, World mundo, BlockPos pos, PlayerEntity jogador, BlockHitResult hit) {
		if (!mundo.isClient() && mundo.getBlockEntity(cabeceira(estado, pos)) instanceof MesaDeCosturaBlockEntity mesa) {
			jogador.openHandledScreen(mesa);
		}
		return ActionResult.success(mundo.isClient());
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState estado) {
		return estado.get(PARTE) == BedPart.HEAD ? new MesaDeCosturaBlockEntity(pos, estado) : null;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World mundo, BlockState estado, BlockEntityType<T> tipo) {
		if (mundo.isClient() || tipo != ModBlocks.MESA_DE_COSTURA_ENTIDADE) return null;
		return (w, p, s, be) -> ((MesaDeCosturaBlockEntity) be).tick(w, p, s);
	}

	/** Faíscas de vez em quando, como se a mesa estivesse carregada. */
	@Override
	public void randomDisplayTick(BlockState estado, World mundo, BlockPos pos, Random random) {
		if (random.nextInt(8) == 0) {
			mundo.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + random.nextDouble(), pos.getY() + ALTURA + 0.02,
					pos.getZ() + random.nextDouble(), 0, 0.05, 0);
		}
	}
}
