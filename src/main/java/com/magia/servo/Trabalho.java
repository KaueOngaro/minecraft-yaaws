package com.magia.servo;

import com.magia.servo.ServoCosturadoEntity.Ordem;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * O trabalho do Tupilak, conforme a ferramenta na mão:
 * picareta + ordem de túnel = cava um túnel 2x2 em linha reta até a picareta quebrar;
 * enxada + posto = colhe o que está maduro e replanta em volta do posto (raio 6).
 * O que ele pega vai para o baú nas costas (ou cai no chão).
 */
class Trabalho {
	private static final int RAIO_FAZENDA = 6;
	/** Comprimento do túnel (2x2, ou seja 512 blocos quebrados). Depois ele volta para onde começou. */
	public static final int COMPRIMENTO_TUNEL = 128;
	private static final Item[] SEMENTES = {Items.WHEAT_SEEDS, Items.CARROT, Items.POTATO, Items.BEETROOT_SEEDS};

	private final ServoCosturadoEntity t;
	BlockPos posto;
	// túnel
	private BlockPos frente;
	private Direction direcao = Direction.NORTH;
	private BlockPos quebrandoEm, inicio;
	private int cavado;
	private int progresso, travado;
	// fazenda
	private BlockPos alvoFazenda;

	Trabalho(ServoCosturadoEntity t) {
		this.t = t;
	}

	boolean ocupado() {
		return frente != null || alvoFazenda != null;
	}

	void comecarTunel(BlockPos parede, Direction dir, BlockPos de) {
		frente = parede;
		direcao = dir;
		inicio = de;
		cavado = 0;
		travado = 0;
	}

	void parar() {
		if (quebrandoEm != null && t.getWorld() != null) t.getWorld().setBlockBreakingInfo(t.getId(), quebrandoEm, -1);
		quebrandoEm = null;
		progresso = 0;
		frente = null;
		alvoFazenda = null;
	}

	void tick(ServerWorld mundo) {
		ItemStack mao = t.getMainHandStack();
		switch (t.ordem()) {
			case TUNEL -> {
				if (!mao.isIn(ItemTags.PICKAXES) || frente == null) {
					terminar(mundo, "mensagem.magia.tupilak.sem_picareta");
					return;
				}
				tunel(mundo, mao);
			}
			case POSTO -> {
				if (mao.isIn(ItemTags.HOES) && posto != null) fazenda(mundo, mao);
				else if (posto != null && t.getNavigation().isIdle() && t.squaredDistanceTo(Vec3d.ofBottomCenter(posto)) > 4) {
					t.getNavigation().startMovingTo(posto.getX() + 0.5, posto.getY(), posto.getZ() + 0.5, 1.0);
				}
			}
			default -> {
			}
		}
	}

	/** Para o túnel, fica onde está e avisa o dono. */
	private void terminar(ServerWorld mundo, String chave) {
		parar();
		BlockPos aqui = t.getBlockPos();
		t.irPara(aqui);
		if (t.getOwner() instanceof PlayerEntity dono) dono.sendMessage(Text.translatable(chave).formatted(Formatting.DARK_PURPLE), true);
	}

	// ---------- Túnel 2x2 ----------

	private void tunel(ServerWorld mundo, ItemStack picareta) {
		Direction lado = direcao.rotateYClockwise();
		BlockPos[] fatia = {frente, frente.up(), frente.offset(lado), frente.offset(lado).up()};
		BlockPos bloco = null;
		for (BlockPos p : fatia) {
			BlockState s = mundo.getBlockState(p);
			if (!s.isAir() && !s.isReplaceable()) {
				bloco = p;
				break;
			}
			if (!s.getFluidState().isEmpty()) {
				terminar(mundo, "mensagem.magia.tupilak.liquido");
				return;
			}
		}
		if (bloco == null) {   // fatia aberta: avança
			frente = frente.offset(direcao);
			if (++cavado >= COMPRIMENTO_TUNEL) {   // pronto: volta para onde começou
				BlockPos volta = inicio != null ? inicio : t.getBlockPos();
				parar();
				t.irPara(volta);
				if (t.getOwner() instanceof PlayerEntity dono) {
					dono.sendMessage(Text.translatable("mensagem.magia.tupilak.tunel_pronto", COMPRIMENTO_TUNEL).formatted(Formatting.DARK_PURPLE), true);
				}
				return;
			}
			if (!mundo.isChunkLoaded(frente)) terminar(mundo, "mensagem.magia.tupilak.longe");
			return;
		}
		// chega perto: fica na frente da fatia, no meio dos dois blocos de largura
		Vec3d lugar = Vec3d.ofBottomCenter(frente.offset(direcao.getOpposite())).add(lado.getOffsetX() * 0.5, 0, lado.getOffsetZ() * 0.5);
		if (t.squaredDistanceTo(lugar) > 2.2) {
			if (t.getNavigation().isIdle()) t.getNavigation().startMovingTo(lugar.x, lugar.y, lugar.z, 1.0);
			if (++travado > 200) terminar(mundo, "mensagem.magia.tupilak.preso");
			return;
		}
		travado = 0;
		BlockState estado = mundo.getBlockState(bloco);
		float dureza = estado.getHardness(mundo, bloco);
		if (dureza < 0) {
			terminar(mundo, "mensagem.magia.tupilak.duro");
			return;
		}
		if (!bloco.equals(quebrandoEm)) {
			if (quebrandoEm != null) mundo.setBlockBreakingInfo(t.getId(), quebrandoEm, -1);
			quebrandoEm = bloco;
			progresso = 0;
		}
		t.getLookControl().lookAt(Vec3d.ofCenter(bloco));
		float velocidade = Math.max(1f, picareta.getMiningSpeedMultiplier(estado));
		int precisa = Math.max(3, (int) Math.ceil(dureza * (picareta.isSuitableFor(estado) || !estado.isToolRequired() ? 30 : 100) / velocidade));
		progresso++;
		if (progresso % 5 == 0) t.swingHand(Hand.MAIN_HAND);
		mundo.setBlockBreakingInfo(t.getId(), bloco, Math.min(9, progresso * 10 / precisa));
		if (progresso < precisa) return;
		// quebrou
		List<ItemStack> drops = Block.getDroppedStacks(estado, mundo, bloco, mundo.getBlockEntity(bloco), t, picareta);
		mundo.setBlockBreakingInfo(t.getId(), bloco, -1);
		mundo.breakBlock(bloco, false, t);
		for (ItemStack d : drops) t.guardar(d);
		quebrandoEm = null;
		progresso = 0;
		picareta.damage(1, t, EquipmentSlot.MAINHAND);
		if (t.getMainHandStack().isEmpty()) terminar(mundo, "mensagem.magia.tupilak.quebrou");
	}

	// ---------- Fazenda ----------

	private void fazenda(ServerWorld mundo, ItemStack enxada) {
		if (alvoFazenda == null) {
			if (mundo.getTime() % 20 != 0) return;
			alvoFazenda = procurar(mundo);
			if (alvoFazenda == null) {
				if (t.getNavigation().isIdle() && t.squaredDistanceTo(Vec3d.ofBottomCenter(posto)) > 4) {
					t.getNavigation().startMovingTo(posto.getX() + 0.5, posto.getY(), posto.getZ() + 0.5, 1.0);
				}
				return;
			}
		}
		Vec3d centro = Vec3d.ofBottomCenter(alvoFazenda);
		if (t.squaredDistanceTo(centro) > 4) {
			if (t.getNavigation().isIdle()) t.getNavigation().startMovingTo(centro.x, centro.y, centro.z, 1.0);
			if (++travado > 160) {
				alvoFazenda = null;
				travado = 0;
			}
			return;
		}
		travado = 0;
		t.getLookControl().lookAt(centro);
		BlockPos p = alvoFazenda;
		alvoFazenda = null;
		BlockState s = mundo.getBlockState(p);
		if (s.getBlock() instanceof CropBlock planta && planta.isMature(s)) {
			// colhe e replanta com uma das sementes que caíram
			List<ItemStack> drops = Block.getDroppedStacks(s, mundo, p, null, t, enxada);
			mundo.breakBlock(p, false, t);
			Item semente = s.getBlock().asItem();
			boolean replantou = false;
			for (ItemStack d : drops) {
				if (!replantou && d.isOf(semente)) {
					d.decrement(1);
					replantou = true;
				}
				if (!d.isEmpty()) t.guardar(d);
			}
			if (!replantou) replantou = tirarDaMochila(semente);
			if (replantou) mundo.setBlockState(p, planta.getDefaultState());
			t.swingHand(Hand.MAIN_HAND);
			enxada.damage(1, t, EquipmentSlot.MAINHAND);
		} else if (s.isAir() && mundo.getBlockState(p.down()).isOf(Blocks.FARMLAND)) {
			// terra arada vazia: planta uma semente do baú
			for (Item semente : SEMENTES) {
				Block planta = ((BlockItem) semente).getBlock();
				if (planta.getDefaultState().canPlaceAt(mundo, p) && tirarDaMochila(semente)) {
					mundo.setBlockState(p, planta.getDefaultState());
					mundo.playSound(null, p, net.minecraft.sound.SoundEvents.ITEM_CROP_PLANT, net.minecraft.sound.SoundCategory.BLOCKS, 1f, 1f);
					t.swingHand(Hand.MAIN_HAND);
					break;
				}
			}
		}
	}

	private BlockPos procurar(ServerWorld mundo) {
		boolean temSemente = false;
		for (Item s : SEMENTES) if (t.mochila.containsAny(st -> st.isOf(s))) temSemente = true;
		BlockPos melhor = null;
		double menor = Double.MAX_VALUE;
		for (BlockPos p : BlockPos.iterate(posto.add(-RAIO_FAZENDA, -2, -RAIO_FAZENDA), posto.add(RAIO_FAZENDA, 2, RAIO_FAZENDA))) {
			BlockState s = mundo.getBlockState(p);
			boolean madura = s.getBlock() instanceof CropBlock c && c.isMature(s);
			boolean vazia = temSemente && s.isAir() && mundo.getBlockState(p.down()).isOf(Blocks.FARMLAND);
			if (!madura && !vazia) continue;
			double d = t.squaredDistanceTo(Vec3d.ofCenter(p));
			if (d < menor) {
				menor = d;
				melhor = p.toImmutable();
			}
		}
		return melhor;
	}

	private boolean tirarDaMochila(Item item) {
		for (int i = 0; i < t.mochila.size(); i++) {
			ItemStack s = t.mochila.getStack(i);
			if (s.isOf(item)) {
				s.decrement(1);
				t.mochila.markDirty();
				return true;
			}
		}
		return false;
	}

	// ---------- Salvar ----------

	void salvar(NbtCompound nbt) {
		if (posto != null) nbt.putLong("Posto", posto.asLong());
		if (frente != null) nbt.putLong("Tunel", frente.asLong());
		nbt.putInt("Direcao", direcao.getHorizontal());
		if (inicio != null) nbt.putLong("Inicio", inicio.asLong());
		nbt.putInt("Cavado", cavado);
	}

	void carregar(NbtCompound nbt) {
		posto = nbt.contains("Posto") ? BlockPos.fromLong(nbt.getLong("Posto")) : null;
		frente = nbt.contains("Tunel") ? BlockPos.fromLong(nbt.getLong("Tunel")) : null;
		direcao = Direction.fromHorizontal(nbt.getInt("Direcao"));
		inicio = nbt.contains("Inicio") ? BlockPos.fromLong(nbt.getLong("Inicio")) : null;
		cavado = nbt.getInt("Cavado");
	}
}
