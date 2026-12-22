package com.magia.mana;

import com.magia.Elemento;
import com.magia.bloco.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Guarda a afinidade escolhida no cristal e, só na tela, a altura da torre (para o tamanho do feixe). */
public class CristalDeManaBlockEntity extends BlockEntity {
	/** Altura medida pela tela; -1 = ainda não mediu. */
	public int altura = -1;
	private Elemento afinidade = null;

	public CristalDeManaBlockEntity(BlockPos pos, BlockState estado) {
		super(ModBlocks.CRISTAL_DE_MANA_ENTIDADE, pos, estado);
	}

	public static void tickDaTela(World mundo, BlockPos pos, BlockState estado, CristalDeManaBlockEntity c) {
		if (c.altura < 0 || mundo.getTime() % 20 == 0) c.altura = Torre.medir(mundo, pos);
	}

	public static void tickDoServidor(World mundo, BlockPos pos, BlockState estado, CristalDeManaBlockEntity c) {
		if (mundo.getTime() % 20 == 0) c.avisarPedra();
	}

	/** Passa a afinidade para a pedra logo abaixo; dali ela desce sozinha pela torre. */
	private void avisarPedra() {
		BlockState baixo = world.getBlockState(pos.down());
		if (baixo.isOf(ModBlocks.PEDRA_DE_MANA) && baixo.get(PedraDeManaBlock.ENERGIA) != Energia.de(afinidade)) {
			world.scheduleBlockTick(pos.down(), ModBlocks.PEDRA_DE_MANA, 1);
		}
	}

	/** O elemento escolhido, ou null se nenhum. */
	public Elemento afinidade() {
		return afinidade;
	}

	public void afinidade(Elemento e) {
		afinidade = e;
		markDirty();
		if (world == null) return;
		world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
		if (!world.isClient()) avisarPedra();
	}

	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registros) {
		super.writeNbt(nbt, registros);
		nbt.putString("Afinidade", afinidade == null ? "" : afinidade.id);
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registros) {
		super.readNbt(nbt, registros);
		String id = nbt.getString("Afinidade");
		afinidade = null;
		for (Elemento e : Elemento.MATRIZ) if (e.id.equals(id)) afinidade = e;
	}

	@Override
	public Packet<ClientPlayPacketListener> toUpdatePacket() {
		return BlockEntityUpdateS2CPacket.create(this);
	}

	@Override
	public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registros) {
		return createNbt(registros);
	}
}
