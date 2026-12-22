package com.magia.mana;

import com.magia.bloco.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.List;

/** O Cristal de Mana: vai no topo da torre, solta um feixe para o céu e se liga ao jogador com o botão direito. */
public class CristalDeManaBlock extends BlockWithEntity {
	public static final MapCodec<CristalDeManaBlock> CODEC = createCodec(CristalDeManaBlock::new);
	private static final VoxelShape FORMATO = VoxelShapes.union(
			Block.createCuboidShape(0, 0, 0, 16, 4, 16),
			Block.createCuboidShape(1, 4, 1, 15, 11, 15));

	public CristalDeManaBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends BlockWithEntity> getCodec() {
		return CODEC;
	}

	@Override
	protected BlockRenderType getRenderType(BlockState estado) {
		return BlockRenderType.MODEL;
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState estado, BlockView mundo, BlockPos pos, ShapeContext contexto) {
		return FORMATO;
	}

	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState estado) {
		return new CristalDeManaBlockEntity(pos, estado);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World mundo, BlockState estado, BlockEntityType<T> tipo) {
		return validateTicker(tipo, ModBlocks.CRISTAL_DE_MANA_ENTIDADE, mundo.isClient() ? CristalDeManaBlockEntity::tickDaTela : CristalDeManaBlockEntity::tickDoServidor);
	}

	@Override
	protected ActionResult onUse(BlockState estado, World world, BlockPos pos, PlayerEntity jogador, BlockHitResult hit) {
		if (world instanceof ServerWorld mundo && jogador instanceof ServerPlayerEntity sj && Torre.ligar(sj, mundo, pos)) {
			// fio de partículas do cristal até o jogador
			double x0 = pos.getX() + 0.5, y0 = pos.getY() + 1.2, z0 = pos.getZ() + 0.5;
			for (int i = 0; i <= 16; i++) {
				double t = i / 16.0;
				mundo.spawnParticles(ParticleTypes.END_ROD, x0 + (jogador.getX() - x0) * t, y0 + (jogador.getBodyY(0.6) - y0) * t,
						z0 + (jogador.getZ() - z0) * t, 1, 0.03, 0.03, 0.03, 0);
			}
			mundo.spawnParticles(ParticleTypes.ENCHANT, jogador.getX(), jogador.getBodyY(0.5), jogador.getZ(), 40, 0.4, 0.6, 0.4, 0.5);
			mundo.playSound(null, pos, SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.BLOCKS, 1f, 1.3f);
		}
		return ActionResult.success(world.isClient());
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		linhas.add(Text.translatable("tooltip.magia.cristal_de_mana").formatted(Formatting.GRAY));
	}
}
