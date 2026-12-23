package com.magia.entity;

import com.magia.Magia;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Lista de todas as entidades (coisas que se movem no mundo) do mod.
 */
public class ModEntities {
	public static final EntityType<BolaDeFogoEntity> BOLA_DE_FOGO = Registry.register(
			Registries.ENTITY_TYPE,
			Magia.id("bola_de_fogo"),
			EntityType.Builder.<BolaDeFogoEntity>create(BolaDeFogoEntity::new, SpawnGroup.MISC)
					.dimensions(0.4f, 0.4f)
					.maxTrackingRange(4)
					.trackingTickInterval(10)
					.build("bola_de_fogo"));

	public static final EntityType<ProjetilMagicoEntity> PROJETIL_MAGICO = Registry.register(
			Registries.ENTITY_TYPE,
			Magia.id("projetil_magico"),
			EntityType.Builder.<ProjetilMagicoEntity>create(ProjetilMagicoEntity::new, SpawnGroup.MISC)
					.dimensions(0.35f, 0.35f)
					.maxTrackingRange(4)
					.trackingTickInterval(10)
					.build("projetil_magico"));

	public static final EntityType<NuvemDoDragaoEntity> NUVEM_DO_DRAGAO = Registry.register(
			Registries.ENTITY_TYPE,
			Magia.id("nuvem_do_dragao"),
			EntityType.Builder.<NuvemDoDragaoEntity>create(NuvemDoDragaoEntity::new, SpawnGroup.MISC)
					.makeFireImmune()
					.dimensions(6.0f, 0.5f)
					.maxTrackingRange(10)
					.trackingTickInterval(Integer.MAX_VALUE)
					.build("nuvem_do_dragao"));

	public static final EntityType<InvocacaoEntity> INVOCACAO = Registry.register(
			Registries.ENTITY_TYPE,
			Magia.id("invocacao"),
			EntityType.Builder.<InvocacaoEntity>create(InvocacaoEntity::new, SpawnGroup.MISC)
					.makeFireImmune()
					.dimensions(0.5f, 0.5f)
					.maxTrackingRange(10)
					.trackingTickInterval(20)
					.build("invocacao"));

	public static final EntityType<com.magia.servo.ServoCosturadoEntity> SERVO_COSTURADO = Registry.register(
			Registries.ENTITY_TYPE,
			Magia.id("servo_costurado"),
			EntityType.Builder.<com.magia.servo.ServoCosturadoEntity>create(com.magia.servo.ServoCosturadoEntity::new, SpawnGroup.MISC)
					.dimensions(0.6f, 1.95f)
					.eyeHeight(1.74f)
					.maxTrackingRange(10)
					.build("servo_costurado"));

	/** A caixa cobre também quem está montado, para a cabeça não entrar nos blocos. */
	public static final EntityType<com.magia.vassoura.VassouraEntity> VASSOURA = Registry.register(
			Registries.ENTITY_TYPE,
			Magia.id("vassoura"),
			EntityType.Builder.<com.magia.vassoura.VassouraEntity>create(com.magia.vassoura.VassouraEntity::new, SpawnGroup.MISC)
					.makeFireImmune()
					.disableSummon()
					.dimensions(0.6f, 1.9f)
					.passengerAttachments(0.7f)
					.maxTrackingRange(10)
					.trackingTickInterval(2)
					.build("vassoura"));

	public static void registrar() {
		net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(
				SERVO_COSTURADO, com.magia.servo.ServoCosturadoEntity.atributos());
	}
}
