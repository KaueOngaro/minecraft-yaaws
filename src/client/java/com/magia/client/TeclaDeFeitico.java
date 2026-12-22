package com.magia.client;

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
 * Abre o grimório (tela de livro com a lista de feitiços): tecla R ou clique direito com ele na mão.
 * A tecla pode ser trocada em Opções → Controles.
 */
public class TeclaDeFeitico {
	private static KeyBinding roda;
	private static KeyBinding comandar;

	public static void registrar() {
		roda = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.magia.abrir_grimorio", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.magia"));
		// Tecla G: poder do item de cabeça (Chapéu do Necromante comanda os servos, Capuz do Vazio teleporta)
		comandar = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.magia.comandar_servos", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.magia"));
		ClientTickEvents.END_CLIENT_TICK.register(cliente -> {
			while (roda.wasPressed()) {
				abrir(cliente, roda);
			}
			while (comandar.wasPressed()) {
				if (cliente.player != null && cliente.currentScreen == null) {
					net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(
							new com.magia.acessorio.ComandarServosPayload(cliente.player.isSneaking()));
				}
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
		cliente.setScreen(new GrimorioScreen(roda));
	}
}
