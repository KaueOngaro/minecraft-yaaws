package com.magia.vassoura;

import com.magia.entity.ModEntities;
import com.magia.item.ModComponents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/** A vassoura voadora na mão: o botão direito monta nela. A carga fica guardada no item. */
public class VassouraItem extends Item {
	/** Carga cheia, em ticks de voo normal (5 minutos). */
	public static final int CARGA_MAXIMA = 5 * 60 * 20;

	public VassouraItem(Settings settings) {
		super(settings);
	}

	public static int carga(ItemStack stack) {
		return MathHelper.clamp(stack.getOrDefault(ModComponents.CARGA, CARGA_MAXIMA), 0, CARGA_MAXIMA);
	}

	public static void carga(ItemStack stack, int valor) {
		stack.set(ModComponents.CARGA, MathHelper.clamp(valor, 0, CARGA_MAXIMA));
	}

	@Override
	public TypedActionResult<ItemStack> use(World mundo, PlayerEntity jogador, Hand mao) {
		ItemStack stack = jogador.getStackInHand(mao);
		if (jogador.hasVehicle()) return TypedActionResult.pass(stack);
		if (carga(stack) <= 0 && !jogador.isCreative()) {
			if (!mundo.isClient()) jogador.sendMessage(Text.translatable("mensagem.magia.vassoura.sem_carga").formatted(Formatting.RED), true);
			return TypedActionResult.fail(stack);
		}
		if (mundo.isClient()) return TypedActionResult.success(stack);
		VassouraEntity v = new VassouraEntity(ModEntities.VASSOURA, mundo);
		v.refreshPositionAndAngles(jogador.getX(), jogador.getY(), jogador.getZ(), jogador.getYaw(), 0);
		if (!mundo.isSpaceEmpty(v)) return TypedActionResult.fail(stack);
		v.guardarItem(stack.copyWithCount(1), mao == Hand.OFF_HAND ? 40 : jogador.getInventory().selectedSlot);
		if (!mundo.spawnEntity(v) || !jogador.startRiding(v)) {
			v.discard();
			return TypedActionResult.fail(stack);
		}
		mundo.playSound(null, jogador.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA.value(), SoundCategory.PLAYERS, 1f, 1.2f);
		// o item agora está dentro da vassoura; ela devolve ao desmontar
		return TypedActionResult.success(ItemStack.EMPTY);
	}

	@Override
	public boolean isItemBarVisible(ItemStack stack) {
		return carga(stack) < CARGA_MAXIMA;
	}

	@Override
	public int getItemBarStep(ItemStack stack) {
		return Math.round(13f * carga(stack) / CARGA_MAXIMA);
	}

	@Override
	public int getItemBarColor(ItemStack stack) {
		return carga(stack) < CARGA_MAXIMA / 10 ? 0xFF4A4A : 0xC77BFF;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		int s = carga(stack) / 20;
		linhas.add(Text.translatable("tooltip.magia.vassoura.carga", String.format("%d:%02d", s / 60, s % 60), 100 * carga(stack) / CARGA_MAXIMA)
				.formatted(Formatting.LIGHT_PURPLE));
		linhas.add(Text.translatable("tooltip.magia.vassoura.uso").formatted(Formatting.GRAY));
		linhas.add(Text.translatable("tooltip.magia.vassoura.recarga").formatted(Formatting.DARK_GRAY));
	}
}
