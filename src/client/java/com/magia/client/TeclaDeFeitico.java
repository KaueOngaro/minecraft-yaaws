package com.magia.client;

import com.magia.feitico.TrocarFeiticoPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Tecla R: passa para o próximo feitiço do grimório (dá para trocar em Opções → Controles).
 */
public class TeclaDeFeitico {
	private static KeyBinding trocar;

	public static void registrar() {
		trocar = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.magia.trocar_feitico", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.magia"));
		ClientTickEvents.END_CLIENT_TICK.register(cliente -> {
			while (trocar.wasPressed()) {
				if (cliente.player != null) ClientPlayNetworking.send(TrocarFeiticoPayload.INSTANCIA);
			}
		});
	}
}
