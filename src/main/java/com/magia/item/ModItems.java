package com.magia.item;

import com.magia.Magia;
import com.magia.bloco.ModBlocks;
import com.magia.essencia.Essencias;
import com.magia.feitico.GrimorioData;
import com.magia.varinha.Gema;
import com.magia.varinha.Madeira;
import com.magia.varinha.VarinhaData;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.util.Rarity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Optional;

/**
 * Lista de todos os itens do mod.
 */
public class ModItems {
	public static final Item VARINHA = registrar("varinha", new VarinhaItem(new Item.Settings()
			.maxCount(1)
			.component(ModComponents.VARINHA, VarinhaData.PADRAO)));

	public static final Item BASTAO = registrar("bastao", new BastaoItem(new Item.Settings()
			.component(ModComponents.MADEIRA, Madeira.CARVALHO)));

	public static final Item ESSENCIA = registrar("essencia", new EssenciaItem(new Item.Settings()));

	public static final Item GRIMORIO = registrar("grimorio", new GrimorioItem(new Item.Settings()
			.maxCount(1)
			.component(ModComponents.GRIMORIO, GrimorioData.VAZIO)));

	public static final Item VASSOURA = registrar("vassoura", new com.magia.vassoura.VassouraItem(new Item.Settings()
			.maxCount(1).rarity(Rarity.RARE).fireproof().component(ModComponents.CARGA, com.magia.vassoura.VassouraItem.CARGA_MAXIMA)));

	/** Itens de cabeça especializados, um por elemento (o poder de cada um está em PoderesDeCabeca). */
	public static final java.util.Map<com.magia.Elemento, Item> CABECAS = new java.util.EnumMap<>(com.magia.Elemento.class);
	public static final Item CETRO_DOS_MORTOS = registrar("cetro_dos_mortos", new com.magia.servo.CetroItem(new Item.Settings().maxCount(1)));
	public static final Item CHAPEU_DO_NECROMANTE = cabeca("chapeu_do_necromante", com.magia.Elemento.NECROMANCIA);
	public static final Item COROA_IGNEA = cabeca("coroa_ignea", com.magia.Elemento.FOGO);
	public static final Item ELMO_DAS_MARES = cabeca("elmo_das_mares", com.magia.Elemento.AGUA);
	public static final Item CAPUZ_DOS_VENTOS = cabeca("capuz_dos_ventos", com.magia.Elemento.AR);
	public static final Item ELMO_DE_PEDRA = cabeca("elmo_de_pedra", com.magia.Elemento.TERRA);
	public static final Item COROA_DA_TEMPESTADE = cabeca("coroa_da_tempestade", com.magia.Elemento.TROVAO);
	public static final Item TIARA_DE_GELO = cabeca("tiara_de_gelo", com.magia.Elemento.GELO);
	public static final Item COROA_DE_FOLHAS = cabeca("coroa_de_folhas", com.magia.Elemento.NATUREZA);
	public static final Item AUREOLA = cabeca("aureola", com.magia.Elemento.LUZ);
	public static final Item CAPUZ_DO_VAZIO = cabeca("capuz_do_vazio", com.magia.Elemento.VAZIO);

	private static Item cabeca(String nome, com.magia.Elemento e) {
		Item item = registrar(nome, new com.magia.acessorio.ItemDeCabecaItem(e, new Item.Settings().rarity(Rarity.UNCOMMON)));
		CABECAS.put(e, item);
		return item;
	}

	/** Roupas de mago: cada peça reduz a mana dos feitiços do seu elemento. */
	public static final Item TUNICA_DE_MAGO = registrar("tunica_de_mago",
			new com.magia.acessorio.VesteDeMagoItem(net.minecraft.item.ArmorItem.Type.CHESTPLATE, new Item.Settings().maxCount(1)));
	public static final Item CALCA_DE_MAGO = registrar("calca_de_mago",
			new com.magia.acessorio.VesteDeMagoItem(net.minecraft.item.ArmorItem.Type.LEGGINGS, new Item.Settings().maxCount(1)));
	public static final Item BOTAS_DE_MAGO = registrar("botas_de_mago",
			new com.magia.acessorio.VesteDeMagoItem(net.minecraft.item.ArmorItem.Type.BOOTS, new Item.Settings().maxCount(1)));

	/** Trapos que os esqueletos servos usam (não têm receita; o capuz também os protege do sol). */
	public static final Item CAPUZ_ESFARRAPADO = registrar("capuz_esfarrapado", new net.minecraft.item.ArmorItem(
			com.magia.acessorio.ItemDeCabecaItem.MATERIAL, net.minecraft.item.ArmorItem.Type.HELMET, new Item.Settings().maxCount(1)));
	public static final Item TRAPOS_ESFARRAPADOS = registrar("trapos_esfarrapados", new net.minecraft.item.ArmorItem(
			com.magia.acessorio.ItemDeCabecaItem.MATERIAL, net.minecraft.item.ArmorItem.Type.CHESTPLATE, new Item.Settings().maxCount(1)));

	/** Item de debug: todos os feitiços. Sem receita, só pelo criativo. */
	public static final Item GRIMORIO_DO_MESTRE = registrar("grimorio_do_mestre", new GrimorioDoMestreItem(new Item.Settings()
			.maxCount(1)
			.rarity(Rarity.EPIC)
			.component(ModComponents.GRIMORIO, GrimorioData.VAZIO)));

	/** A aba do mod no modo criativo. */
	public static final ItemGroup ABA = Registry.register(Registries.ITEM_GROUP, Magia.id("magia"),
			FabricItemGroup.builder()
					.icon(() -> new ItemStack(VARINHA))
					.displayName(Text.translatable("itemGroup.magia"))
					.entries((contexto, itens) -> {
						itens.add(ModBlocks.BANCADA);
						itens.add(ModBlocks.ALTAR);
						itens.add(ModBlocks.MESA_DE_RUNAS);
						itens.add(ModBlocks.MESA_DE_COSTURA);
						itens.add(ModBlocks.PEDRA_DE_MANA);
						itens.add(ModBlocks.CRISTAL_DE_MANA);
						itens.add(ModBlocks.SUPORTE_DE_VASSOURA);
						itens.add(VASSOURA);
						itens.add(CETRO_DOS_MORTOS);
						itens.add(GRIMORIO);
						itens.add(GRIMORIO_DO_MESTRE);
						CABECAS.values().forEach(itens::add);
						for (Item veste : new Item[]{TUNICA_DE_MAGO, CALCA_DE_MAGO, BOTAS_DE_MAGO}) {
							for (com.magia.Elemento e : com.magia.Elemento.MATRIZ) {
								itens.add(com.magia.acessorio.VesteDeMagoItem.criar(veste, e));
							}
						}
						// Bastões de todas as madeiras
						for (Madeira madeira : Madeira.values()) {
							itens.add(BastaoItem.criar(madeira, 1));
						}
						// Varinhas puras de cada madeira, com Pederneira
						for (Madeira madeira : Madeira.values()) {
							itens.add(VarinhaItem.criar(new VarinhaData(madeira, madeira, Gema.PEDERNEIRA)));
						}
						// Carvalho com cada gema (a progressão)
						for (Gema gema : Gema.values()) {
							if (gema != Gema.PEDERNEIRA) {
								itens.add(VarinhaItem.criar(new VarinhaData(Madeira.CARVALHO, Madeira.CARVALHO, gema)));
							}
						}
						// Essências de todos os mobs
						for (Essencias.Essencia essencia : Essencias.todas()) {
							itens.add(EssenciaItem.criar(essencia, 1));
						}
						// Alguns exemplos de varinhas híbridas
						itens.add(VarinhaItem.criar(new VarinhaData(Madeira.ACACIA, Madeira.BAMBU, Gema.DIAMANTE)));
						itens.add(VarinhaItem.criar(new VarinhaData(Madeira.CARVALHO_ESCURO, Madeira.DISTORCIDA, Gema.ECO)));
						itens.add(VarinhaItem.criar(new VarinhaData(Madeira.CEREJEIRA, Madeira.MANGUE, Gema.AMETISTA)));
						// Exemplo com núcleo: bombas que quicam
						itens.add(VarinhaItem.criar(new VarinhaData(Madeira.ACACIA, Madeira.ACACIA, Gema.ESMERALDA,
								Optional.of(Identifier.ofVanilla("slime")))));
					})
					.build());

	private static Item registrar(String nome, Item item) {
		return Registry.register(Registries.ITEM, Magia.id(nome), item);
	}

	public static void registrar() {
		// Só carregar esta classe já registra os itens e a aba acima
	}
}
