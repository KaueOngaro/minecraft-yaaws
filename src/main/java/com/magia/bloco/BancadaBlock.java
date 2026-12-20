package com.magia.bloco;

import com.magia.tela.BancadaScreenHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * A Bancada do Artífice: clica com o botão direito e abre a tela de varinhas.
 * Igual à mesa de trabalho, ela não guarda itens: o que sobrar volta para o jogador ao fechar.
 * Ela fica virada para o jogador que a colocou, e a vela solta uma chaminha.
 */
public class BancadaBlock extends Block {
	public static final DirectionProperty DIRECAO = Properties.HORIZONTAL_FACING;
	private static final Text TITULO = Text.translatable("block.magia.bancada_do_artifice");

	/** Formato para clicar/colidir: mesa (tampo + pés) e os objetos em cima. */
	private static final VoxelShape FORMATO = VoxelShapes.union(
			Block.createCuboidShape(0, 11, 0, 16, 13, 16),    // tampo
			Block.createCuboidShape(1, 0, 1, 15, 11, 15),     // pés e saia
			Block.createCuboidShape(2, 13, 2, 15, 16, 15));   // objetos em cima

	public BancadaBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(DIRECAO, Direction.NORTH));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(DIRECAO);
	}

	@Override
	public BlockState getPlacementState(ItemPlacementContext contexto) {
		// A frente (com o livro e a gaveta) fica virada para quem colocou
		return getDefaultState().with(DIRECAO, contexto.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	protected BlockState rotate(BlockState estado, BlockRotation rotacao) {
		return estado.with(DIRECAO, rotacao.rotate(estado.get(DIRECAO)));
	}

	@Override
	protected BlockState mirror(BlockState estado, BlockMirror espelho) {
		return estado.rotate(espelho.getRotation(estado.get(DIRECAO)));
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
						new BancadaScreenHandler(syncId, inventario, ScreenHandlerContext.create(world, pos)),
				TITULO);
	}

	/** Efeitos visuais: chama na vela e brilhinhos saindo do pote de essência. */
	@Override
	public void randomDisplayTick(BlockState estado, World world, BlockPos pos, Random random) {
		Direction direcao = estado.get(DIRECAO);

		double[] vela = girar(13.75, 12.25, direcao);
		world.addParticle(ParticleTypes.SMALL_FLAME,
				pos.getX() + vela[0], pos.getY() + 17.4 / 16, pos.getZ() + vela[1], 0, 0, 0);

		if (random.nextInt(3) == 0) {
			double[] pote = girar(12.5, 4, direcao);
			world.addParticle(ParticleTypes.WITCH,
					pos.getX() + pote[0], pos.getY() + 18.5 / 16, pos.getZ() + pote[1], 0, 0.02, 0);
		}
		if (random.nextInt(4) == 0) {
			double[] livro = girar(8, 11, direcao);
			world.addParticle(ParticleTypes.ENCHANT,
					pos.getX() + livro[0], pos.getY() + 17.0 / 16, pos.getZ() + livro[1],
					(random.nextDouble() - 0.5) * 0.5, 0.3, (random.nextDouble() - 0.5) * 0.5);
		}
	}

	/** Converte uma posição do modelo (em 16 avos, virado para o norte) para a direção real. */
	private static double[] girar(double x, double z, Direction direcao) {
		double rx, rz;
		switch (direcao) {
			case EAST -> { rx = 16 - z; rz = x; }
			case SOUTH -> { rx = 16 - x; rz = 16 - z; }
			case WEST -> { rx = z; rz = 16 - x; }
			default -> { rx = x; rz = z; }
		}
		return new double[]{rx / 16, rz / 16};
	}
}
