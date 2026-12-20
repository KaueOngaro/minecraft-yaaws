package com.magia.varinha;

import com.magia.Elemento;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

import java.util.function.BiConsumer;

/**
 * Os tipos de madeira das varinhas.
 * Cada um tem uma cor, uma afinidade com um elemento e um bônus.
 * O bônus recebe um "fator": 1,0 no cabo, 0,5 na ponta (1,25 no cabo de uma varinha pura).
 */
public enum Madeira implements StringIdentifiable {
	CARVALHO("carvalho", 0xA2824E, Elemento.TERRA, ItemTags.OAK_LOGS,
			(a, f) -> { a.dano += 0.05f * f; a.custo -= 0.05f * f; a.recarga -= 0.05f * f; }),
	BETULA("betula", 0xD7C185, Elemento.AR, ItemTags.BIRCH_LOGS,
			(a, f) -> a.recarga -= 0.20f * f),
	ABETO("abeto", 0x6B4F2F, Elemento.GELO, ItemTags.SPRUCE_LOGS,
			(a, f) -> a.manaMaxima += 20f * f),
	SELVA("selva", 0xA0734D, Elemento.NATUREZA, ItemTags.JUNGLE_LOGS,
			(a, f) -> a.velocidade += 0.30f * f),
	ACACIA("acacia", 0xBA6337, Elemento.FOGO, ItemTags.ACACIA_LOGS,
			(a, f) -> a.dano += 0.20f * f),
	CARVALHO_ESCURO("carvalho_escuro", 0x4A3218, Elemento.NECROMANCIA, ItemTags.DARK_OAK_LOGS,
			(a, f) -> { a.dano += 0.35f * f; a.custo += 0.20f * f; }),
	MANGUE("mangue", 0x773634, Elemento.AGUA, ItemTags.MANGROVE_LOGS,
			(a, f) -> a.regeneracaoAgua += 0.60f * f),
	CEREJEIRA("cerejeira", 0xE6B3AD, Elemento.LUZ, ItemTags.CHERRY_LOGS,
			(a, f) -> a.regeneracao += 0.30f * f),
	BAMBU("bambu", 0xD1BC59, Elemento.TROVAO, ItemTags.BAMBOO_BLOCKS,
			(a, f) -> a.custo -= 0.20f * f),
	CARMESIM("carmesim", 0x7E3A56, Elemento.FOGO, ItemTags.CRIMSON_STEMS,
			(a, f) -> a.duracao += 0.50f * f),
	DISTORCIDA("distorcida", 0x2B7A72, Elemento.VAZIO, ItemTags.WARPED_STEMS,
			(a, f) -> a.chanceGratis += 0.15f * f);

	public static final Codec<Madeira> CODEC = StringIdentifiable.createCodec(Madeira::values);
	public static final PacketCodec<ByteBuf, Madeira> PACKET_CODEC =
			PacketCodecs.VAR_INT.xmap(i -> values()[i], Madeira::ordinal);

	public final String id;
	public final int cor;
	public final Elemento afinidade;
	public final TagKey<Item> troncos;
	public final BiConsumer<Atributos, Float> bonus;

	Madeira(String id, int cor, Elemento afinidade, TagKey<Item> troncos, BiConsumer<Atributos, Float> bonus) {
		this.id = id;
		this.cor = cor;
		this.afinidade = afinidade;
		this.troncos = troncos;
		this.bonus = bonus;
	}

	public MutableText nome() {
		return Text.translatable("madeira.magia." + id);
	}

	/** Descobre de qual madeira é um tronco (ou null se não for tronco). */
	public static Madeira doTronco(ItemStack stack) {
		for (Madeira madeira : values()) {
			if (stack.isIn(madeira.troncos)) {
				return madeira;
			}
		}
		return null;
	}

	@Override
	public String asString() {
		return id;
	}
}
