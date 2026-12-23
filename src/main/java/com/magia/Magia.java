package com.magia;

import com.magia.bloco.ModBlocks;
import com.magia.entity.ModEntities;
import com.magia.essencia.Essencias;
import com.magia.feitico.Feiticos;
import com.magia.feitico.ModEfeitos;
import com.magia.tela.ModTelas;
import com.magia.item.ModComponents;
import com.magia.item.ModItems;
import com.magia.receita.ModReceitas;
import com.magia.mana.Mana;
import com.magia.mana.ManaComando;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ponto de entrada do mod. O Minecraft chama onInitialize() quando o jogo carrega.
 */
public class Magia implements ModInitializer {
	public static final String MOD_ID = "magia";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Cria um identificador do tipo "magia:nome". */
	public static Identifier id(String nome) {
		return Identifier.of(MOD_ID, nome);
	}

	@Override
	public void onInitialize() {
		ModComponents.registrar();
		ModItems.registrar();
		ModBlocks.registrar();
		ModTelas.registrar();
		ModReceitas.registrar();
		ModEntities.registrar();
		Mana.registrar();
		com.magia.mana.Torre.registrar();
		Essencias.registrar();
		Feiticos.registrar();
		ModEfeitos.registrar();
		com.magia.feitico.Servos.registrar();
		com.magia.servo.Comandos.registrar();
		com.magia.feitico.Basicos.registrar();
		com.magia.feitico.Raizes.registrar();
		com.magia.acessorio.PoderesDeCabeca.registrar();
		ManaComando.registrar();
		com.magia.showcase.Showcase.registrar();
		LOGGER.info("Magia carregada!");
	}
}
