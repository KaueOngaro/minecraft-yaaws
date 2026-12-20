package com.magia.essencia;

import java.util.Locale;

/**
 * O que um núcleo (essência) faz com os feitiços.
 * "Desperto" = já funciona. Os adormecidos dependem de feitiços que ainda vão ser criados
 * (servos, marcas, raios, invocações...).
 */
public enum Efeito {
	// Despertos: funcionam com a bola de fogo
	QUICAR(true),               // Slime: projétil quica 1 vez
	QUICAR_E_CHAMAS(true),      // Cubo de Magma: quica e incendeia o chão
	CHAO_EM_CHAMAS(true),       // Blaze: deixa o chão em chamas
	EXPLOSAO_MAIOR(true),       // Creeper: explosão 30% maior
	ATRAVESSAR(true),           // Phantom: atravessa blocos
	CEGAR(true),                // Lula: cega o alvo
	BRILHO(true),               // Lula Brilhante: alvo brilha através das paredes
	CRITICO(true),              // Coelho: 20% de chance de crítico
	PENA(true),                 // Galinha: sem dano de queda segurando a varinha
	TELEPORTE(true),            // Enderman: 25% de chance de te levar até o impacto
	LEVITAR(true),              // Shulker: alvo levita
	EMPURRAO(true),             // Breeze: empurra o alvo para longe
	WITHER(true),               // Wither Esqueleto: aplica Wither
	VENENO(true),               // Bruxa: envenena
	FOME(true),                 // Zumbi: causa fome
	NUVEM(true),                // Ender Dragon: deixa uma nuvem de bafo do dragão
	WITHER_FORTE(true),         // Wither: Wither II
	ECO_SONICO(true),           // Warden: +50% de dano e escuridão

	// Adormecidos: esperando os próximos feitiços
	SERVO(false),               // Esqueleto: +1 servo
	MARCAS_LONGAS(false),       // Aranha: marcas duram o dobro
	RAIO_LONGO(false),          // Guardião: raios com o dobro de alcance
	INVOCACAO_REGENERA(false),  // Ghast: invocações regeneram
	INVOCACAO_VEXES(false),     // Evocador: invocações duram o dobro + vexes
	AGUA_EM_TERRA(false),       // Afogado: água com força total fora d'água
	ESCUDO(false);              // Tatu: menos dano enquanto conjura

	public final boolean desperto;

	Efeito(boolean desperto) {
		this.desperto = desperto;
	}

	public String chave() {
		return "efeito.magia." + name().toLowerCase(Locale.ROOT);
	}
}
