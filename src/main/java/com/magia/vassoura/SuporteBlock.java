package com.magia.vassoura;

import com.magia.bloco.ModBlocks;
import com.magia.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.List;

/** O Suporte de Vassoura: a vassoura flutua em cima dele até a carga ficar completa. */
public class SuporteBlock extends BlockWithEntity {
	public static final MapCodec<SuporteBlock> CODEC = createCodec(SuporteBlock::new);
	public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
	private static final VoxelShape BASE = VoxelShapes.union(createCuboidShape(1, 0, 1, 15, 3, 15), createCuboidShape(5, 3, 5, 11, 7, 11));
	private static final VoxelShape NORTE_SUL = VoxelShapes.union(BASE, createCuboidShape(0, 0, 6, 3, 14, 10), createCuboidShape(13, 0, 6, 16, 14, 10));
	private static final VoxelShape LESTE_OESTE = VoxelShapes.union(BASE, createCuboidShape(6, 0, 0, 10, 14, 3), createCuboidShape(6, 0, 13, 10, 14, 16));

	public SuporteBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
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
	protected BlockState rotate(BlockState estado, BlockRotation giro) {
		return estado.with(FACING, giro.rotate(estado.get(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState estado, BlockMirror espelho) {
		return estado.rotate(espelho.getRotation(estado.get(FACING)));
	}

	@Override
	protected BlockRenderType getRenderType(BlockState estado) {
		return BlockRenderType.MODEL;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState estado, BlockView mundo, BlockPos pos, ShapeContext contexto) {
		return estado.get(FACING).getAxis() == Direction.Axis.Z ? NORTE_SUL : LESTE_OESTE;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState estado) {
		return new SuporteBlockEntity(pos, estado);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World mundo, BlockState estado, BlockEntityType<T> tipo) {
		return validateTicker(tipo, ModBlocks.SUPORTE_DE_VASSOURA_ENTIDADE, mundo.isClient() ? SuporteBlockEntity::tickDaTela : SuporteBlockEntity::tickDoServidor);
	}

	@Override
	protected ItemActionResult onUseWithItem(ItemStack stack, BlockState estado, World mundo, BlockPos pos, PlayerEntity jogador, Hand mao, BlockHitResult hit) {
		if (!stack.isOf(ModItems.VASSOURA) || !(mundo.getBlockEntity(pos) instanceof SuporteBlockEntity s) || !s.vassoura().isEmpty()) {
			return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		if (!mundo.isClient()) {
			s.vassoura(stack.split(1));
			mundo.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.BLOCKS, 1f, 1.2f);
		}
		return ItemActionResult.success(mundo.isClient());
	}

	@Override
	protected ActionResult onUse(BlockState estado, World mundo, BlockPos pos, PlayerEntity jogador, BlockHitResult hit) {
		if (!(mundo.getBlockEntity(pos) instanceof SuporteBlockEntity s) || s.vassoura().isEmpty()) return ActionResult.PASS;
		if (!mundo.isClient()) {
			ItemStack v = s.vassoura();
			s.vassoura(ItemStack.EMPTY);
			if (jogador.getMainHandStack().isEmpty()) jogador.setStackInHand(Hand.MAIN_HAND, v);
			else jogador.getInventory().offerOrDrop(v);
			mundo.playSound(null, pos, SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA.value(), SoundCategory.BLOCKS, 0.8f, 1.3f);
		}
		return ActionResult.success(mundo.isClient());
	}

	@Override
	protected void onStateReplaced(BlockState estado, World mundo, BlockPos pos, BlockState novo, boolean movido) {
		if (!estado.isOf(novo.getBlock()) && mundo.getBlockEntity(pos) instanceof SuporteBlockEntity s && !s.vassoura().isEmpty()) {
			ItemScatterer.spawn(mundo, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, s.vassoura());
		}
		super.onStateReplaced(estado, mundo, pos, novo, movido);
	}

	@Override
	protected boolean hasComparatorOutput(BlockState estado) {
		return true;
	}

	/** Sinal para comparador: 0 vazio, 1 a 15 conforme a carga. */
	@Override
	protected int getComparatorOutput(BlockState estado, World mundo, BlockPos pos) {
		return mundo.getBlockEntity(pos) instanceof SuporteBlockEntity s && !s.vassoura().isEmpty()
				? 1 + 14 * VassouraItem.carga(s.vassoura()) / VassouraItem.CARGA_MAXIMA : 0;
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		linhas.add(Text.translatable("tooltip.magia.suporte_de_vassoura").formatted(Formatting.GRAY));
	}
}
