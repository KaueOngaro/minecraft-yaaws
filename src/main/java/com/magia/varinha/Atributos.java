package com.magia.varinha;

import com.magia.Elemento;

import java.util.EnumMap;

/**
 * Os números de uma varinha, somando cabo + ponta + gema.
 * Valores como "dano = 0.20" significam +20%.
 */
public class Atributos {
	public float poder = 1f;           // multiplicador da gema
	public float dano;                 // +% de dano
	public float custo;                // +% de custo de mana (negativo = mais barato)
	public float recarga;              // +% de recarga (negativo = mais rápido)
	public float velocidade;           // +% de velocidade dos projéteis
	public float manaMaxima;           // + pontos de mana máxima
	public float regeneracao;          // +% de regeneração de mana
	public float regeneracaoAgua;      // +% de regeneração na chuva ou na água
	public float duracao;              // +% de duração dos efeitos
	public float chanceGratis;         // chance (0 a 1) de não gastar mana

	/** Pontos de afinidade por elemento. Cada ponto = +10% de força naquele elemento. */
	public final EnumMap<Elemento, Integer> afinidade = new EnumMap<>(Elemento.class);

	public void somarAfinidade(Elemento elemento, int pontos) {
		afinidade.merge(elemento, pontos, Integer::sum);
	}

	public int afinidade(Elemento elemento) {
		return afinidade.getOrDefault(elemento, 0);
	}

	/** Quanto um feitiço do elemento fica mais forte. Ex.: 3 pontos de Fogo = ×1,3. */
	public float multiplicador(Elemento elemento) {
		return 1f + 0.10f * afinidade(elemento);
	}
}
