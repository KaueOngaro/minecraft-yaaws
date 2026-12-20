package com.magia.client;

import com.magia.feitico.GrimorioData;
import com.magia.item.GrimorioItem;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.TypedActionResult;
import org.lwjgl.glfw.GLFW;

/**
 * Abre a roda de feitiços: segurando R (solta para escolher) ou clicando com o grimório na mão.
 * A tecla pode ser trocada em Opções → Controles.
 */
public class TeclaDeFeitico {
	private static KeyBinding roda;

	public static void registrar() {
		roda = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.magia.roda_de_feiticos", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.magia"));
		ClientTickEvents.END_CLIENT_TICK.register(cliente -> {
			while (roda.wasPressed()) {
				abrir(cliente, roda);
			}
		});
		// Clique direito com o grimório na mão
		UseItemCallback.EVENT.register((jogador, mundo, mao) -> {
			ItemStack stack = jogador.getStackInHand(mao);
			if (!(stack.getItem() instanceof GrimorioItem)) return TypedActionResult.pass(stack);
			if (mundo.isClient()) abrir(MinecraftClient.getInstance(), null);
			return TypedActionResult.success(stack, mundo.isClient());
		});
	}

	private static void abrir(MinecraftClient cliente, KeyBinding tecla) {
		if (cliente.player == null || cliente.currentScreen != null) return;
		ItemStack grimorio = GrimorioItem.encontrar(cliente.player);
		if (grimorio.isEmpty()) {
			cliente.player.sendMessage(Text.translatable("mensagem.magia.sem_grimorio").formatted(Formatting.GRAY), true);
			return;
		}
		GrimorioData d = GrimorioItem.dados(grimorio);
		if (d.feiticos().isEmpty()) {
			cliente.player.sendMessage(Text.translatable("mensagem.magia.grimorio_vazio").formatted(Formatting.GRAY), true);
			return;
		}
		cliente.setScreen(new RodaDeFeiticos(tecla));
	}
}
