package com.magia.servo;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.StringIdentifiable;

/**
 * Do que uma parte do Servo Costurado é feita: sempre um drop "cru" de mob.
 * O mesmo material dá coisas diferentes conforme o encaixe:
 * cabeça = comportamento, tronco = vida e defesa, braços = ataque, pernas = movimento.
 */
public enum Material implements StringIdentifiable {
	//            item                quantidade  vida armadura dano  velocidade
	CARNE("carne", Items.ROTTEN_FLESH, 8,       30,  2,       5,    0.23),
	OSSO("osso", Items.BONE, 8,                 22,  6,       4,    0.30),
	ARANHA("aranha", Items.SPIDER_EYE, 4,       26,  2,       4,    0.28),
	POLVORA("polvora", Items.GUNPOWDER, 6,      20,  0,       6,    0.26),
	FERRO("ferro", Items.IRON_INGOT, 6,         50,  10,      10,   0.20),
	BLAZE("blaze", Items.BLAZE_ROD, 3,          28,  4,       6,    0.25),
	ENDER("ender", Items.ENDER_PEARL, 3,        30,  2,       7,    0.32);

	public static final com.mojang.serialization.Codec<Material> CODEC = StringIdentifiable.createCodec(Material::values);

	public final String id;
	public final Item item;
	/** Quantos itens cada encaixe gasta. */
	public final int quantidade;
	public final float vida, armadura, dano;
	public final double velocidade;

	Material(String id, Item item, int quantidade, float vida, float armadura, float dano, double velocidade) {
		this.id = id;
		this.item = item;
		this.quantidade = quantidade;
		this.vida = vida;
		this.armadura = armadura;
		this.dano = dano;
		this.velocidade = velocidade;
	}

	@Override
	public String asString() {
		return id;
	}

	public Text nome() {
		return Text.translatable("servo.magia.material." + id);
	}

	/** O que este material faz no encaixe dado (uma linha curta). */
	public Text efeito(Encaixe encaixe) {
		return Text.translatable("servo.magia." + encaixe.id + "." + id);
	}

	public static Material de(ItemStack stack) {
		for (Material m : values()) if (stack.isOf(m.item)) return m;
		return null;
	}

	public enum Encaixe {
		CABECA("cabeca"), TRONCO("tronco"), BRACOS("bracos"), PERNAS("pernas");

		public final String id;

		Encaixe(String id) {
			this.id = id;
		}

		public Text nome() {
			return Text.translatable("servo.magia.encaixe." + id);
		}
	}
}
