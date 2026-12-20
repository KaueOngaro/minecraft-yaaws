package com.magia.varinha;

import com.magia.Elemento;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

import java.util.function.Consumer;

/**
 * As gemas que vão na ponta da varinha. Definem o poder (progressão).
 */
public enum Gema implements StringIdentifiable {
	PEDERNEIRA("pederneira", Items.FLINT, 0x6A6A6A, 1.0f, a -> {}),
	QUARTZO("quartzo", Items.QUARTZ, 0xEDE6DE, 1.2f, a -> {}),
	AMETISTA("ametista", Items.AMETHYST_SHARD, 0xA66BDB, 1.4f, a -> a.regeneracao += 0.20f),
	LAPIS("lapis", Items.LAPIS_LAZULI, 0x2F5BD3, 1.5f, a -> a.custo -= 0.10f),
	ESMERALDA("esmeralda", Items.EMERALD, 0x17DD62, 1.7f, a -> a.custo -= 0.20f),
	DIAMANTE("diamante", Items.DIAMOND, 0x4AEDD9, 2.0f, a -> {}),
	CORACAO_DO_MAR("coracao_do_mar", Items.HEART_OF_THE_SEA, 0x2BA4C8, 2.3f,
			a -> a.somarAfinidade(Elemento.AGUA, 3)),
	ECO("eco", Items.ECHO_SHARD, 0x13707F, 2.3f,
			a -> a.somarAfinidade(Elemento.NECROMANCIA, 3)),
	ESTRELA_DO_NETHER("estrela_do_nether", Items.NETHER_STAR, 0xFFF6C8, 2.6f,
			a -> { a.dano += 0.10f; a.custo -= 0.10f; a.recarga -= 0.10f; });

	public static final Codec<Gema> CODEC = StringIdentifiable.createCodec(Gema::values);
	public static final PacketCodec<ByteBuf, Gema> PACKET_CODEC =
			PacketCodecs.VAR_INT.xmap(i -> values()[i], Gema::ordinal);

	public final String id;
	public final Item item;
	public final int cor;
	public final float poder;
	public final Consumer<Atributos> extra;

	Gema(String id, Item item, int cor, float poder, Consumer<Atributos> extra) {
		this.id = id;
		this.item = item;
		this.cor = cor;
		this.poder = poder;
		this.extra = extra;
	}

	public MutableText nome() {
		return Text.translatable("gema.magia." + id);
	}

	/** Descobre qual gema é um item (ou null se não for gema). */
	public static Gema doItem(ItemStack stack) {
		for (Gema gema : values()) {
			if (stack.isOf(gema.item)) {
				return gema;
			}
		}
		return null;
	}

	@Override
	public String asString() {
		return id;
	}
}
