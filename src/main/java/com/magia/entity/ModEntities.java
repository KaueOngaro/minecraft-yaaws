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

	public static void registrar() {
		// Só carregar esta classe já registra as entidades acima
	}
}
