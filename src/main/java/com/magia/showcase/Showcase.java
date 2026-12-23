package com.magia.showcase;

import com.magia.Elemento;
import com.magia.acessorio.VesteDeMagoItem;
import com.magia.altar.ReceitasDoAltar;
import com.magia.bloco.BancadaBlock;
import com.magia.bloco.ModBlocks;
import com.magia.entity.ModEntities;
import com.magia.essencia.Essencias;
import com.magia.item.BastaoItem;
import com.magia.item.EssenciaItem;
import com.magia.item.ModItems;
import com.magia.item.VarinhaItem;
import com.magia.mana.CristalDeManaBlockEntity;
import com.magia.servo.Encanto;
import com.magia.servo.Material;
import com.magia.servo.MesaDeCosturaBlock;
import com.magia.servo.ServoCosturadoEntity;
import com.magia.varinha.Gema;
import com.magia.varinha.Madeira;
import com.magia.varinha.VarinhaData;
import com.magia.vassoura.SuporteBlock;
import com.magia.vassoura.SuporteBlockEntity;
import com.magia.vassoura.VassouraItem;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.ChestType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.EulerAngle;
import net.minecraft.world.gen.chunk.FlatChunkGenerator;

import java.util.ArrayList;
import java.util.List;

/**
 * O pátio de demonstração: baús, suportes e mesas com tudo do mod, e um campo para testar os feitiços.
 * Comando: /magia showcase (só em mundos planos, porque apaga o que estiver no lugar). Rodar de novo reabastece tudo.
 */
public final class Showcase {
	private static final int X = 17, Z0 = -7, Z1 = 58, ALTO = 24;
	private static final Gema[] GEMAS = {Gema.ESMERALDA, Gema.CORACAO_DO_MAR, Gema.AMETISTA, Gema.LAPIS, Gema.DIAMANTE,
			Gema.QUARTZO, Gema.ESMERALDA, Gema.ESTRELA_DO_NETHER, Gema.ECO, Gema.ECO};

	private final ServerWorld w;
	private final BlockPos o;

	private Showcase(ServerWorld w, BlockPos o) {
		this.w = w;
		this.o = o;
	}

	public static void registrar() {
		var soPlano = new SimpleCommandExceptionType(Text.translatable("comando.magia.showcase.so_plano"));
		CommandRegistrationCallback.EVENT.register((dispatcher, registros, ambiente) -> dispatcher.register(
				CommandManager.literal("magia").requires(f -> f.hasPermissionLevel(2))
						.then(CommandManager.literal("showcase").executes(ctx -> {
							ServerWorld mundo = ctx.getSource().getWorld();
							if (!(mundo.getChunkManager().getChunkGenerator() instanceof FlatChunkGenerator)) throw soPlano.create();
							// sempre no mesmo lugar: o ponto de nascimento, em cima da grama
							BlockPos p = mundo.getSpawnPos();
							construir(mundo, new BlockPos(p.getX(), mundo.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, p.getX() + 200, p.getZ() + 200), p.getZ()));
							if (ctx.getSource().getEntity() instanceof net.minecraft.server.network.ServerPlayerEntity j) {
								chegar(j, new BlockPos(p.getX(), mundo.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, p.getX() + 200, p.getZ() + 200), p.getZ()));
							}
							ctx.getSource().sendFeedback(() -> Text.translatable("comando.magia.showcase.pronto"), true);
							return 1;
						}))));
	}

	/** Coloca o jogador na entrada, olhando para o pátio. */
	public static void chegar(net.minecraft.server.network.ServerPlayerEntity j, BlockPos o) {
		j.stopRiding();
		j.teleport(j.getServerWorld(), o.getX() + 0.5, o.getY(), o.getZ() - 4.5, 0, 5);
	}

	public static void construir(ServerWorld w, BlockPos o) {
		new Showcase(w, o).tudo();
	}

	private void tudo() {
		for (Entity e : w.getOtherEntities(null, new Box(o.getX() - X - 1, o.getY() - 1, o.getZ() + Z0 - 1, o.getX() + X + 2, o.getY() + ALTO + 4, o.getZ() + Z1 + 2),
				e -> !(e instanceof PlayerEntity))) e.discard();
		chao();
		esquerda();
		direita();
		roupas();
		tupilaks();
		vassouras();
		campo();
	}

	private void chao() {
		BlockState ar = Blocks.AIR.getDefaultState();
		for (int x = -X; x <= X; x++) {
			for (int z = Z0; z <= Z1; z++) {
				for (int y = ALTO + 2; y >= 0; y--) {   // esvazia os baús antes, para não espalhar itens
					BlockPos p = em(x, y, z);
					if (w.isAir(p)) continue;
					if (w.getBlockEntity(p) != null) w.removeBlockEntity(p);
					w.setBlockState(p, ar, 2 | 16);
				}
				boolean borda = Math.abs(x) == X || z == Z0 || z == Z1, caminho = Math.abs(x) <= 1 && z < 32;
				BlockState b = z >= 32 && !borda ? Blocks.GRASS_BLOCK.getDefaultState()
						: borda ? Blocks.POLISHED_DEEPSLATE.getDefaultState()
						: caminho ? Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState()
						: (x + z) % 5 == 0 ? Blocks.CRACKED_DEEPSLATE_TILES.getDefaultState() : Blocks.DEEPSLATE_TILES.getDefaultState();
				w.setBlockState(em(x, -1, z), b, 2);
			}
		}
		// paredes dos dois lados, com colunas e lanternas
		for (int s = -1; s <= 1; s += 2) {
			for (int z = -1; z <= 29; z++) {
				boolean coluna = (z + 1) % 6 == 0;
				for (int y = 0; y < (coluna ? 4 : 3); y++) bloco(s * 15, y, z, (coluna ? Blocks.DARK_OAK_LOG : y == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DARK_OAK_PLANKS).getDefaultState());
				if (coluna) bloco(s * 15, 4, z, Blocks.LANTERN.getDefaultState());
			}
		}
	}

	/** Parede da esquerda de quem entra (leste): os itens prontos. */
	private void esquerda() {
		List<ItemStack> varinhas = new ArrayList<>(), misturas = new ArrayList<>(), bastoes = new ArrayList<>(), essencias = new ArrayList<>(), cabecas = new ArrayList<>(), vestes = new ArrayList<>();
		for (Madeira m : Madeira.values()) {
			varinhas.add(varinha(m, m, Gema.DIAMANTE));
			bastoes.add(BastaoItem.criar(m, 16));
		}
		for (Gema g : Gema.values()) {
			varinhas.add(varinha(Madeira.CARVALHO, Madeira.CARVALHO, g));
			bastoes.add(new ItemStack(g.item, Math.min(16, g.item.getMaxCount())));
		}
		misturas.add(varinha(Madeira.ACACIA, Madeira.BAMBU, Gema.DIAMANTE));
		misturas.add(varinha(Madeira.CARVALHO_ESCURO, Madeira.DISTORCIDA, Gema.ECO));
		misturas.add(varinha(Madeira.CEREJEIRA, Madeira.MANGUE, Gema.AMETISTA));
		misturas.add(varinha(Madeira.ABETO, Madeira.ABETO, Gema.ESTRELA_DO_NETHER));
		misturas.add(varinha(Madeira.CARMESIM, Madeira.ACACIA, Gema.ESTRELA_DO_NETHER));
		for (Essencias.Essencia e : Essencias.todas()) essencias.add(EssenciaItem.criar(e, 4));
		ModItems.CABECAS.values().forEach(i -> cabecas.add(new ItemStack(i)));
		for (Item v : new Item[]{ModItems.TUNICA_DE_MAGO, ModItems.CALCA_DE_MAGO, ModItems.BOTAS_DE_MAGO}) {
			for (Elemento e : Elemento.MATRIZ) vestes.add(VesteDeMagoItem.criar(v, e));
		}
		List<ItemStack> livros = new ArrayList<>(List.of(new ItemStack(ModItems.GRIMORIO_DO_MESTRE), new ItemStack(ModItems.GRIMORIO), new ItemStack(ModItems.CETRO_DOS_MORTOS)));
		livros.addAll(misturas);
		bau(14, 1, Direction.WEST, "grimorios", livros);
		bau(14, 5, Direction.WEST, "varinhas", varinhas);
		bau(14, 9, Direction.WEST, "bastoes", bastoes);
		bau(14, 13, Direction.WEST, "essencias", essencias.subList(0, Math.min(54, essencias.size())));
		if (essencias.size() > 54) bau(14, 17, Direction.WEST, "essencias2", essencias.subList(54, Math.min(108, essencias.size())));
		bau(14, 21, Direction.WEST, "cabecas", cabecas);
		bau(14, 25, Direction.WEST, "vestes", vestes);
	}

	/** Parede da direita (oeste): cada mesa com o baú dos materiais dela ao lado. */
	private void direita() {
		List<ItemStack> l = new ArrayList<>();
		for (Item i : new Item[]{Items.OAK_LOG, Items.BIRCH_LOG, Items.SPRUCE_LOG, Items.JUNGLE_LOG, Items.ACACIA_LOG, Items.DARK_OAK_LOG, Items.MANGROVE_LOG,
				Items.CHERRY_LOG, Items.BAMBOO_BLOCK, Items.CRIMSON_STEM, Items.WARPED_STEM}) l.add(new ItemStack(i, 32));
		for (Gema g : Gema.values()) l.add(new ItemStack(g.item, Math.min(16, g.item.getMaxCount())));
		bloco(-13, 0, 0, ModBlocks.BANCADA.getDefaultState().with(BancadaBlock.DIRECAO, Direction.EAST));
		bau(-14, 2, Direction.EAST, "bancada", l);

		l = new ArrayList<>(List.of(new ItemStack(ModItems.GRIMORIO), new ItemStack(ReceitasDoAltar.TINTA, 64), new ItemStack(ReceitasDoAltar.TINTA, 64)));
		for (var i : ReceitasDoAltar.ELEMENTOS.values()) encher(l, i.item(), 64);
		for (var i : ReceitasDoAltar.MANIFESTACOES.values()) encher(l, i.item(), 64);
		bloco(-13, 0, 5, ModBlocks.ALTAR.getDefaultState());
		bau(-14, 7, Direction.EAST, "altar", l);

		l = new ArrayList<>(List.of(new ItemStack(ModItems.GRIMORIO_DO_MESTRE), new ItemStack(ReceitasDoAltar.TINTA, 64)));
		for (var i : ReceitasDoAltar.MODIFICADORES.values()) encher(l, i.item(), 64);
		bloco(-13, 0, 10, ModBlocks.MESA_DE_RUNAS.getDefaultState());
		bau(-14, 12, Direction.EAST, "runas", l);

		l = new ArrayList<>(List.of(new ItemStack(Items.ROTTEN_FLESH, 64), new ItemStack(Items.BONE, 64), new ItemStack(Items.STRING, 64)));
		for (Material m : Material.values()) encher(l, m.item, 32);
		for (Encanto e : Encanto.values()) l.add(new ItemStack(e.item, 8));
		for (Item i : new Item[]{ModItems.CETRO_DOS_MORTOS, ModItems.CHAPEU_DO_NECROMANTE, ModItems.GRIMORIO_DO_MESTRE, Items.DIAMOND_PICKAXE, Items.DIAMOND_HOE, Items.DIAMOND_SWORD,
				Items.CHEST, Items.SHEARS, Items.LEAD, Items.WHEAT_SEEDS}) l.add(new ItemStack(i));
		l.add(varinha(Madeira.CARVALHO_ESCURO, Madeira.CARVALHO_ESCURO, Gema.ECO));
		BlockState mesa = ModBlocks.MESA_DE_COSTURA.getDefaultState().with(MesaDeCosturaBlock.FACING, Direction.WEST);
		w.setBlockState(em(-13, 0, 15), mesa.with(MesaDeCosturaBlock.PARTE, BedPart.FOOT), 2);
		w.setBlockState(em(-14, 0, 15), mesa.with(MesaDeCosturaBlock.PARTE, BedPart.HEAD), 2);
		bau(-14, 17, Direction.EAST, "costura", l);

		l = new ArrayList<>(List.of(new ItemStack(ModItems.VASSOURA), new ItemStack(ModBlocks.SUPORTE_DE_VASSOURA, 4), new ItemStack(Items.PHANTOM_MEMBRANE, 16), new ItemStack(Items.DIAMOND, 16),
				new ItemStack(Items.NETHER_STAR, 4), new ItemStack(Items.DARK_OAK_LOG, 16), new ItemStack(Items.STICK, 32), new ItemStack(Items.AMETHYST_BLOCK, 8), new ItemStack(ModBlocks.PEDRA_DE_MANA, 64)));
		bloco(-13, 0, 20, Blocks.CRAFTING_TABLE.getDefaultState());
		bau(-14, 22, Direction.EAST, "vassoura", l);

		l = new ArrayList<>();
		for (int i = 0; i < 4; i++) l.add(new ItemStack(ModBlocks.PEDRA_DE_MANA, 64));
		l.add(new ItemStack(ModBlocks.CRISTAL_DE_MANA, 8));
		for (var b : new net.minecraft.block.Block[]{ModBlocks.BANCADA, ModBlocks.ALTAR, ModBlocks.MESA_DE_RUNAS, ModBlocks.MESA_DE_COSTURA, ModBlocks.SUPORTE_DE_VASSOURA}) l.add(new ItemStack(b, 4));
		bau(-14, 26, Direction.EAST, "torre", l);
	}

	/** Dez manequins vestidos, um por elemento (clique com a mão vazia para pegar a peça). */
	private void roupas() {
		for (int i = 0; i < 10; i++) {
			int lado = i % 2 == 0 ? 1 : -1, x = lado * 5, z = 3 + i / 2 * 4;
			Elemento e = Elemento.MATRIZ[i];
			bloco(x, 0, z, Blocks.POLISHED_DEEPSLATE_SLAB.getDefaultState());
			ArmorStandEntity s = new ArmorStandEntity(w, o.getX() + x + 0.5, o.getY() + 0.5, o.getZ() + z + 0.5);
			s.setYaw(lado * 90);
			s.setShowArms(true);
			s.setHideBasePlate(true);
			s.setRightArmRotation(new EulerAngle(-35, 0, 8));
			s.setLeftArmRotation(new EulerAngle(-5, 0, -8));
			s.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.CABECAS.get(e)));
			s.equipStack(EquipmentSlot.CHEST, VesteDeMagoItem.criar(ModItems.TUNICA_DE_MAGO, e));
			s.equipStack(EquipmentSlot.LEGS, VesteDeMagoItem.criar(ModItems.CALCA_DE_MAGO, e));
			s.equipStack(EquipmentSlot.FEET, VesteDeMagoItem.criar(ModItems.BOTAS_DE_MAGO, e));
			for (Madeira m : Madeira.values()) {
				if (m.afinidade == e) {
					s.equipStack(EquipmentSlot.MAINHAND, varinha(m, m, GEMAS[i]));
					break;
				}
			}
			s.setCustomName(e.nome());
			s.setCustomNameVisible(true);
			w.spawnEntity(s);
		}
	}

	/** Uma estátua viva de cada material, no fim do corredor. */
	private void tupilaks() {
		Material[] m = Material.values();
		for (int i = 0; i < m.length; i++) {
			int x = (i - 3) * 3 + (i < 3 ? -1 : i > 3 ? 1 : 0), z = i == 3 ? 28 : 26;
			bloco(x, 0, z, Blocks.POLISHED_BLACKSTONE_SLAB.getDefaultState());
			ServoCosturadoEntity t = ModEntities.SERVO_COSTURADO.create(w);
			if (t == null) continue;
			t.montar(m[i], m[i], m[i], m[i]);
			NbtCompound nbt = t.writeNbt(new NbtCompound());
			nbt.putBoolean("Dormente", false);
			t.readNbt(nbt);
			t.refreshPositionAndAngles(o.getX() + x + 0.5, o.getY() + 0.5, o.getZ() + z + 0.5, 180, 0);
			t.setBodyYaw(180);
			t.setHeadYaw(180);
			t.setAiDisabled(true);
			t.setInvulnerable(true);
			t.setSilent(true);
			t.setCustomName(m[i].nome());
			t.setCustomNameVisible(true);
			w.spawnEntity(t);
		}
	}

	/** Na entrada: uma vassoura cheia e uma pela metade, recarregando. */
	private void vassouras() {
		for (int s = -1; s <= 1; s += 2) {
			bloco(s * 5, 0, -2, ModBlocks.SUPORTE_DE_VASSOURA.getDefaultState().with(SuporteBlock.FACING, Direction.NORTH));
			ItemStack v = new ItemStack(ModItems.VASSOURA);
			VassouraItem.carga(v, s > 0 ? VassouraItem.CARGA_MAXIMA : VassouraItem.CARGA_MAXIMA / 2);
			if (w.getBlockEntity(em(s * 5, 0, -2)) instanceof SuporteBlockEntity b) b.vassoura(v);
		}
	}

	/** O campo de testes: alvos, água, gelo, coisas que queimam e duas torres. */
	private void campo() {
		for (int i = -2; i <= 2; i++) {
			HuskEntity h = EntityType.HUSK.create(w);
			if (h == null) continue;
			h.refreshPositionAndAngles(o.getX() + i * 3 + 0.5, o.getY(), o.getZ() + 46.5 + Math.abs(i), 180, 0);
			h.setBodyYaw(180);
			h.setHeadYaw(180);
			h.setAiDisabled(true);
			h.setSilent(true);
			h.setPersistent();
			h.setCustomName(Text.translatable("showcase.magia.alvo"));
			h.setCustomNameVisible(true);
			var vida = h.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
			if (vida != null) vida.setBaseValue(1000);
			h.setHealth(1000);
			w.spawnEntity(h);
		}
		// água para congelar
		for (int x = 10; x <= 14; x++) for (int z = 36; z <= 41; z++) w.setBlockState(em(x, -1, z), Blocks.WATER.getDefaultState(), 2);
		// gelo e neve para derreter
		for (int x = 10; x <= 14; x++) {
			for (int z = 45; z <= 47; z++) bloco(x, 0, z, (x < 12 ? Blocks.SNOW_BLOCK : x == 12 ? Blocks.ICE : x == 13 ? Blocks.PACKED_ICE : Blocks.BLUE_ICE).getDefaultState());
		}
		// madeira e folhas para queimar, fogueiras e velas para acender
		for (int y = 0; y < 3; y++) bloco(-12, y, 38, Blocks.OAK_LOG.getDefaultState());
		for (int x = -13; x <= -11; x++) for (int z = 37; z <= 39; z++) {
			if (x != -12 || z != 38) bloco(x, 2, z, Blocks.OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true));
			bloco(x, 3, z, Blocks.OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true));
		}
		bloco(-12, 0, 43, Blocks.CAMPFIRE.getDefaultState().with(CampfireBlock.LIT, false));
		bloco(-10, 0, 43, Blocks.CAMPFIRE.getDefaultState());
		for (int i = 0; i < 3; i++) bloco(-14 + i * 2, 0, 46, Blocks.PURPLE_CANDLE.getDefaultState());
		// torres: uma alta, sem afinidade escolhida, e uma baixa de fogo
		torre(13, 54, 20, null);
		torre(-13, 54, 10, Elemento.FOGO);
		// ovos para chamar mobs de verdade
		List<ItemStack> ovos = new ArrayList<>();
		for (Item i : new Item[]{Items.ZOMBIE_SPAWN_EGG, Items.SKELETON_SPAWN_EGG, Items.SPIDER_SPAWN_EGG, Items.CREEPER_SPAWN_EGG, Items.HUSK_SPAWN_EGG, Items.PILLAGER_SPAWN_EGG,
				Items.IRON_GOLEM_SPAWN_EGG, Items.COW_SPAWN_EGG, Items.PIG_SPAWN_EGG}) ovos.add(new ItemStack(i, 16));
		ovos.add(new ItemStack(ModItems.GRIMORIO_DO_MESTRE));
		ovos.add(varinha(Madeira.CARVALHO, Madeira.CARVALHO, Gema.ESTRELA_DO_NETHER));
		for (int x = 5; x <= 8; x++) for (int y = 0; y < 3; y++) bloco(x, y, 33, (y == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DARK_OAK_PLANKS).getDefaultState());
		bauEm(em(6, 0, 34), Direction.SOUTH, "campo", ovos);
	}

	private void torre(int x, int z, int altura, Elemento e) {
		for (int y = 0; y < altura; y++) bloco(x, y, z, ModBlocks.PEDRA_DE_MANA.getDefaultState());
		bloco(x, altura, z, ModBlocks.CRISTAL_DE_MANA.getDefaultState());
		if (e != null && w.getBlockEntity(em(x, altura, z)) instanceof CristalDeManaBlockEntity c) c.afinidade(e);
	}

	// ---------- ajudantes ----------

	private BlockPos em(int x, int y, int z) {
		return o.add(x, y, z);
	}

	private void bloco(int x, int y, int z, BlockState b) {
		w.setBlockState(em(x, y, z), b, 3);
	}

	private static ItemStack varinha(Madeira cabo, Madeira ponta, Gema g) {
		return VarinhaItem.criar(new VarinhaData(cabo, ponta, g));
	}

	private static void encher(List<ItemStack> l, Item i, int n) {
		l.add(new ItemStack(i, Math.min(n, i.getMaxCount())));
	}

	private void bau(int x, int z, Direction frente, String nome, List<ItemStack> itens) {
		bauEm(em(x, 0, z), frente, nome, itens);
	}

	/** Baú duplo virado para "frente", com uma placa na parede logo acima. */
	private void bauEm(BlockPos a, Direction frente, String nome, List<ItemStack> itens) {
		BlockPos b = a.offset(frente.getAxis() == Direction.Axis.X ? Direction.SOUTH : Direction.EAST);
		boolean esq = a.offset(frente.rotateYClockwise()).equals(b);   // o lado LEFT se liga à direita de quem é o baú
		BlockState bau = Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, frente);
		w.setBlockState(a, bau.with(ChestBlock.CHEST_TYPE, esq ? ChestType.LEFT : ChestType.RIGHT), 2);
		w.setBlockState(b, bau.with(ChestBlock.CHEST_TYPE, esq ? ChestType.RIGHT : ChestType.LEFT), 2);
		// a metade RIGHT é a de cima na tela
		BlockPos cima = esq ? b : a, baixo = esq ? a : b;
		for (int i = 0; i < Math.min(54, itens.size()); i++) {
			if (w.getBlockEntity(i < 27 ? cima : baixo) instanceof ChestBlockEntity c) c.setStack(i % 27, itens.get(i));
		}
		for (BlockPos p : new BlockPos[]{a, b}) {
			w.setBlockState(p.up(), Blocks.DARK_OAK_WALL_SIGN.getDefaultState().with(WallSignBlock.FACING, frente), 2);
			if (w.getBlockEntity(p.up()) instanceof SignBlockEntity s) {
				boolean primeira = p.equals(cima);
				SignText t = new SignText().withColor(DyeColor.YELLOW).withGlowing(true)
						.withMessage(1, Text.translatable("showcase.magia." + nome + (primeira ? ".1" : ".2")).formatted(Formatting.BOLD));
				s.setText(t, true);
				s.setWaxed(true);
			}
		}
	}
}
