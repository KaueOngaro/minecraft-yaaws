package com.magia.vassoura;

import com.magia.bloco.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Guarda a vassoura e devolve a carga dela aos poucos (vazia até cheia em 3 minutos). */
public class SuporteBlockEntity extends BlockEntity {
	/** A cada segundo volta 1/180 da carga. */
	private static final int POR_SEGUNDO = (VassouraItem.CARGA_MAXIMA + 179) / 180;

	private ItemStack vassoura = ItemStack.EMPTY;

	/** Animação na tela: 1 = flutuando no alto, 0 = pousada nos ganchos. */
	public float altura, alturaAntes, giro, giroAntes;

	public SuporteBlockEntity(BlockPos pos, BlockState estado) {
		super(ModBlocks.SUPORTE_DE_VASSOURA_ENTIDADE, pos, estado);
	}

	public ItemStack vassoura() {
		return vassoura;
	}

	public void vassoura(ItemStack stack) {
		vassoura = stack;
		avisar();
	}

	public boolean carregando() {
		return !vassoura.isEmpty() && VassouraItem.carga(vassoura) < VassouraItem.CARGA_MAXIMA;
	}

	public static void tickDoServidor(World mundo, BlockPos pos, BlockState estado, SuporteBlockEntity s) {
		if (mundo.getTime() % 20 != 0 || !s.carregando()) return;
		VassouraItem.carga(s.vassoura, VassouraItem.carga(s.vassoura) + POR_SEGUNDO);
		if (!s.carregando()) mundo.playSound(null, pos, SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.BLOCKS, 0.7f, 1.8f);
		s.avisar();
	}

	public static void tickDaTela(World mundo, BlockPos pos, BlockState estado, SuporteBlockEntity s) {
		s.alturaAntes = s.altura;
		s.giroAntes = s.giro;
		if (s.vassoura.isEmpty()) {
			s.altura = s.alturaAntes = s.giro = s.giroAntes = 0;
		} else if (s.carregando()) {
			s.altura += (1 - s.altura) * 0.06f;
			s.giro += 1.6f * s.altura;
		} else {   // cheia: endireita e pousa nos ganchos
			float falta = MathHelper.wrapDegrees(-s.giro);
			s.giro += falta * 0.12f;
			if (Math.abs(falta) < 12) s.altura -= s.altura * 0.08f;
		}
	}

	private void avisar() {
		markDirty();
		if (world == null || world.isClient()) return;
		world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
		world.updateComparators(pos, getCachedState().getBlock());
	}

	@Override
	protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registros) {
		super.writeNbt(nbt, registros);
		if (!vassoura.isEmpty()) nbt.put("Vassoura", vassoura.encode(registros));
	}

	@Override
	protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registros) {
		super.readNbt(nbt, registros);
		vassoura = ItemStack.fromNbtOrEmpty(registros, nbt.getCompound("Vassoura"));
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
