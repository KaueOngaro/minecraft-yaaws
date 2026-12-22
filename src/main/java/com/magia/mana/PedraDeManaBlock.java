package com.magia.mana;

import com.magia.bloco.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import org.joml.Vector3f;

import java.util.List;

/**
 * A Pedra de Mana, o bloco do pilar da torre. A energia dentro dela imita a do bloco de cima
 * (outra pedra ou o cristal), então uma afinidade nova desce pela torre, pedra por pedra.
 */
public class PedraDeManaBlock extends Block {
	public static final EnumProperty<Energia> ENERGIA = EnumProperty.of("afinidade", Energia.class);

	public PedraDeManaBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(ENERGIA, Energia.NENHUMA));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> construtor) {
		construtor.add(ENERGIA);
	}

	private static Energia deCima(WorldView mundo, BlockPos pos) {
		BlockPos cima = pos.up();
		BlockState e = mundo.getBlockState(cima);
		if (e.isOf(ModBlocks.PEDRA_DE_MANA)) return e.get(ENERGIA);
		if (mundo.getBlockEntity(cima) instanceof CristalDeManaBlockEntity c) return Energia.de(c.afinidade());
		return Energia.NENHUMA;
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext ctx) {
		return getDefaultState().with(ENERGIA, deCima(ctx.getWorld(), ctx.getBlockPos()));
	}

	@Override
	protected BlockState getStateForNeighborUpdate(BlockState estado, Direction lado, BlockState vizinho, WorldAccess mundo, BlockPos pos, BlockPos posVizinho) {
		if (lado == Direction.UP && !mundo.isClient() && deCima(mundo, pos) != estado.get(ENERGIA)) mundo.scheduleBlockTick(pos, this, 1);
		return estado;
	}

	@Override
	protected void scheduledTick(BlockState estado, ServerWorld mundo, BlockPos pos, Random random) {
		Energia nova = deCima(mundo, pos);
		if (nova == estado.get(ENERGIA)) return;
		mundo.setBlockState(pos, estado.with(ENERGIA, nova));   // avisa a pedra de baixo, que faz o mesmo no tick seguinte
		mundo.spawnParticles(particula(nova), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.4, 0.4, 0.4, 0.01);
	}

	/** De vez em quando, um pouco da energia escapa pelas frestas. */
	@Override
	public void randomDisplayTick(BlockState estado, World world, BlockPos pos, Random random) {
		if (estado.get(ENERGIA) == Energia.NENHUMA || random.nextInt(6) != 0) return;
		Direction d = Direction.Type.HORIZONTAL.random(random);
		world.addParticle(particula(estado.get(ENERGIA)), pos.getX() + 0.5 + d.getOffsetX() * 0.45, pos.getY() + 0.2 + random.nextDouble() * 0.6,
				pos.getZ() + 0.5 + d.getOffsetZ() * 0.45, d.getOffsetX() * 0.01, 0.01, d.getOffsetZ() * 0.01);
	}

	private static ParticleEffect particula(Energia e) {
		return switch (e) {
			case FOGO -> ParticleTypes.FLAME;
			case AGUA -> ParticleTypes.SPLASH;
			case AR -> ParticleTypes.CLOUD;
			case TERRA -> new DustParticleEffect(new Vector3f(0.95f, 0.62f, 0.2f), 0.8f);
			case TROVAO -> ParticleTypes.ELECTRIC_SPARK;
			case GELO -> ParticleTypes.SNOWFLAKE;
			case NATUREZA -> new DustParticleEffect(new Vector3f(0.4f, 0.75f, 0.25f), 0.8f);
			case LUZ -> ParticleTypes.END_ROD;
			case NECROMANCIA -> ParticleTypes.SOUL_FIRE_FLAME;
			case VAZIO -> ParticleTypes.REVERSE_PORTAL;
			default -> new DustParticleEffect(new Vector3f(0.35f, 0.85f, 1f), 0.8f);
		};
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		linhas.add(Text.translatable("tooltip.magia.pedra_de_mana").formatted(Formatting.GRAY));
	}
}
