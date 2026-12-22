package com.magia.mana;

import com.magia.Elemento;
import net.minecraft.util.StringIdentifiable;

/** A energia que corre dentro de uma Pedra de Mana: mana pura ou a de um elemento. */
public enum Energia implements StringIdentifiable {
	NENHUMA(null), FOGO(Elemento.FOGO), AGUA(Elemento.AGUA), AR(Elemento.AR), TERRA(Elemento.TERRA), TROVAO(Elemento.TROVAO),
	GELO(Elemento.GELO), NATUREZA(Elemento.NATUREZA), LUZ(Elemento.LUZ), NECROMANCIA(Elemento.NECROMANCIA), VAZIO(Elemento.VAZIO);

	public final Elemento elemento;

	Energia(Elemento elemento) {
		this.elemento = elemento;
	}

	public static Energia de(Elemento e) {
		for (Energia x : values()) if (x.elemento == e) return x;
		return NENHUMA;
	}

	@Override
	public String asString() {
		return elemento == null ? "nenhuma" : elemento.id;
	}
}
