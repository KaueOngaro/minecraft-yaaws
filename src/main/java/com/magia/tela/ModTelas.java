package com.magia.tela;

import com.magia.Magia;
import com.magia.altar.AltarScreenHandler;
import com.magia.runas.MesaDeRunasScreenHandler;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;

/**
 * Tipos de tela (menus com espaços de item) do mod.
 */
public class ModTelas {
	public static final ScreenHandlerType<BancadaScreenHandler> BANCADA = Registry.register(
			Registries.SCREEN_HANDLER, Magia.id("bancada_do_artifice"),
			new ScreenHandlerType<>(BancadaScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

	public static final ScreenHandlerType<AltarScreenHandler> ALTAR = Registry.register(
			Registries.SCREEN_HANDLER, Magia.id("altar_arcano"),
			new ScreenHandlerType<>(AltarScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

	public static final ScreenHandlerType<MesaDeRunasScreenHandler> MESA_DE_RUNAS = Registry.register(
			Registries.SCREEN_HANDLER, Magia.id("mesa_de_runas"),
			new ScreenHandlerType<>(MesaDeRunasScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

	public static final ScreenHandlerType<com.magia.servo.MesaDeCosturaScreenHandler> MESA_DE_COSTURA = Registry.register(
			Registries.SCREEN_HANDLER, Magia.id("mesa_de_costura"),
			new ScreenHandlerType<>(com.magia.servo.MesaDeCosturaScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

	public static void registrar() {
		// Só carregar esta classe já registra as telas acima
	}
}
