package com.magia.client;

import com.magia.Magia;
import com.magia.servo.Material;
import com.magia.servo.Material.Encaixe;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/** Um modelo por material, cada um com seus volumes 3D (costelas, placas, olhos, chamas...). */
public final class PecasDoTupilak {
	private static final Map<Material, EntityModelLayer> CAMADAS = new EnumMap<>(Material.class);
	private static final Map<Material, Supplier<TexturedModelData>> MOLDES = new EnumMap<>(Material.class);

	static {
		MOLDES.put(Material.CARNE, ModelosDoTupilak::carne);
		MOLDES.put(Material.OSSO, ModelosDoTupilak::osso);
		MOLDES.put(Material.ARANHA, ModelosDoTupilak::aranha);
		MOLDES.put(Material.POLVORA, ModelosDoTupilak::polvora);
		MOLDES.put(Material.FERRO, ModelosDoTupilak::ferro);
		MOLDES.put(Material.BLAZE, ModelosDoTupilak::blaze);
		MOLDES.put(Material.ENDER, ModelosDoTupilak::ender);
		for (Material m : Material.values()) CAMADAS.put(m, new EntityModelLayer(Magia.id("tupilak_" + m.id), "main"));
	}

	/** Registra as camadas de modelo (chamado no MagiaClient). */
	public static void registrar() {
		for (Material m : Material.values()) {
			Supplier<TexturedModelData> molde = MOLDES.get(m);
			net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(CAMADAS.get(m), molde::get);
		}
	}

	private final Map<Material, ModelPart> raizes = new EnumMap<>(Material.class);

	public PecasDoTupilak(Function<EntityModelLayer, ModelPart> carregar) {
		for (Material m : Material.values()) raizes.put(m, carregar.apply(CAMADAS.get(m)));
	}

	/** As peças do modelo daquele material que formam o encaixe. */
	public ModelPart[] pecas(Material m, Encaixe e) {
		ModelPart r = raizes.get(m);
		return switch (e) {
			case CABECA -> new ModelPart[]{r.getChild("head")};
			case TRONCO -> new ModelPart[]{r.getChild("body")};
			case BRACOS -> new ModelPart[]{r.getChild("right_arm"), r.getChild("left_arm")};
			case PERNAS -> new ModelPart[]{r.getChild("right_leg"), r.getChild("left_leg")};
		};
	}
}
