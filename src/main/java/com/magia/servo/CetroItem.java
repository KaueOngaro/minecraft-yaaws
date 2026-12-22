package com.magia.servo;

import com.magia.feitico.Servos;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.List;

/**
 * Cetro dos Mortos: comanda servos e Tupilaks.
 * Clique direito numa criatura sua: seleciona (brilha). Com seleção:
 * outro mob = atacar; parede = cavar (Tupilak com picareta) ou ir até lá; chão = ir até lá e ficar
 * (com enxada, cuida da plantação em volta); Shift = seguir você; nada na mira = desfaz a seleção.
 */
public class CetroItem extends Item {
	private static final double ALCANCE = 32;

	public CetroItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity jogador, Hand mao) {
		ItemStack cetro = jogador.getStackInHand(mao);
		if (!(world instanceof ServerWorld mundo)) return TypedActionResult.success(cetro, true);
		jogador.getItemCooldownManager().set(this, 4);

		Vec3d olho = jogador.getEyePos();
		Vec3d fim = olho.add(jogador.getRotationVec(1f).multiply(ALCANCE));
		BlockHitResult bloco = mundo.raycast(new net.minecraft.world.RaycastContext(olho, fim,
				net.minecraft.world.RaycastContext.ShapeType.OUTLINE, net.minecraft.world.RaycastContext.FluidHandling.NONE, jogador));
		if (bloco.getType() != HitResult.Type.MISS) fim = bloco.getPos();
		EntityHitResult acerto = ProjectileUtil.raycast(jogador, olho, fim, jogador.getBoundingBox().stretch(fim.subtract(olho)).expand(1),
				e -> e instanceof LivingEntity && e.isAlive() && e != jogador, olho.squaredDistanceTo(fim));
		Entity alvo = acerto != null ? acerto.getEntity() : null;

		// Shift: as selecionadas (ou todas por perto) seguem você
		if (jogador.isSneaking()) {
			List<MobEntity> grupo = Comandos.selecionados(mundo, jogador);
			if (grupo.isEmpty()) grupo = Comandos.todasPerto(mundo, jogador);
			for (MobEntity m : grupo) {
				if (m instanceof ServoCosturadoEntity t) t.seguir();
				else Servos.seguir(m);
				rastro(mundo, jogador, m.getPos().add(0, m.getHeight() / 2, 0));
			}
			som(mundo, jogador, 1.2f);
			return avisar(jogador, cetro, grupo.isEmpty() ? "mensagem.magia.cetro.ninguem" : "mensagem.magia.cetro.seguir", grupo.size());
		}

		// Clique numa criatura sua: seleciona ou tira da seleção
		if (alvo instanceof LivingEntity v && Comandos.criaturaDe(v, jogador)) {
			boolean ligou = Comandos.alternar(jogador, v);
			rastro(mundo, jogador, v.getPos().add(0, v.getHeight() / 2, 0));
			som(mundo, jogador, ligou ? 1.6f : 0.9f);
			return avisar(jogador, cetro, ligou ? "mensagem.magia.cetro.selecionou" : "mensagem.magia.cetro.tirou",
					Comandos.selecionados(mundo, jogador).size());
		}

		List<MobEntity> grupo = Comandos.selecionados(mundo, jogador);
		if (grupo.isEmpty()) return avisar(jogador, cetro, "mensagem.magia.cetro.dica", 0);

		// Outro mob: atacar
		if (alvo instanceof LivingEntity v && !(alvo instanceof PlayerEntity)) {
			for (MobEntity m : grupo) {
				if (m instanceof ServoCosturadoEntity t) t.atacar(v);
				else m.setTarget(v);
			}
			v.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 60, 0, false, false));
			rastro(mundo, jogador, v.getPos().add(0, v.getHeight() / 2, 0));
			mundo.spawnParticles(ParticleTypes.SCULK_SOUL, v.getX(), v.getY() + v.getHeight() + 0.3, v.getZ(), 10, 0.2, 0.2, 0.2, 0.02);
			som(mundo, jogador, 0.6f);
			return avisar(jogador, cetro, "mensagem.magia.cetro.atacar", grupo.size());
		}

		// Nada na mira: desfaz a seleção
		if (bloco.getType() == HitResult.Type.MISS) {
			Comandos.limpar(mundo, jogador);
			som(mundo, jogador, 0.7f);
			return avisar(jogador, cetro, "mensagem.magia.cetro.limpou", 0);
		}

		BlockPos pos = bloco.getBlockPos();
		Direction face = bloco.getSide();
		rastro(mundo, jogador, bloco.getPos());
		mundo.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, bloco.getPos().x, bloco.getPos().y + 0.1, bloco.getPos().z, 12, 0.3, 0.05, 0.3, 0.01);
		som(mundo, jogador, 1.0f);
		if (face.getAxis().isHorizontal()) {
			// Parede: quem tem picareta cava um túnel; os outros vão até lá
			int cavando = 0;
			for (MobEntity m : grupo) {
				if (m instanceof ServoCosturadoEntity t && t.cavar(pos, face)) cavando++;
				else if (m instanceof ServoCosturadoEntity t) t.irPara(pos.offset(face));
				else Servos.irPara(m, pos.offset(face));
			}
			return avisar(jogador, cetro, cavando > 0 ? "mensagem.magia.cetro.cavar" : "mensagem.magia.cetro.ir", cavando > 0 ? cavando : grupo.size());
		}
		// Chão (ou teto): ir até lá e ficar
		BlockPos destino = face == Direction.UP ? pos.up() : pos.down(2);
		for (MobEntity m : grupo) {
			if (m instanceof ServoCosturadoEntity t) t.irPara(destino);
			else Servos.irPara(m, destino);
		}
		return avisar(jogador, cetro, "mensagem.magia.cetro.ir", grupo.size());
	}

	private static TypedActionResult<ItemStack> avisar(PlayerEntity jogador, ItemStack cetro, String chave, int n) {
		jogador.sendMessage(Text.translatable(chave, n).formatted(Formatting.DARK_PURPLE), true);
		return TypedActionResult.success(cetro);
	}

	private static void som(ServerWorld mundo, PlayerEntity jogador, float tom) {
		mundo.playSound(null, jogador.getBlockPos(), SoundEvents.PARTICLE_SOUL_ESCAPE.value(), SoundCategory.PLAYERS, 1.2f, tom);
	}

	/** Linha de partículas de alma do cetro até o ponto. */
	private static void rastro(ServerWorld mundo, PlayerEntity jogador, Vec3d ate) {
		Vec3d de = jogador.getEyePos().add(jogador.getRotationVec(1f).multiply(0.8)).subtract(0, 0.3, 0);
		double d = de.distanceTo(ate);
		int n = (int) Math.min(48, d * 2);
		var po = new DustParticleEffect(new Vector3f(0.45f, 0.25f, 0.6f), 0.8f);
		for (int i = 0; i <= n; i++) {
			Vec3d p = de.lerp(ate, i / (double) Math.max(1, n));
			mundo.spawnParticles(po, p.x, p.y, p.z, 1, 0, 0, 0, 0);
		}
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext contexto, List<Text> linhas, TooltipType tipo) {
		for (int i = 1; i <= 4; i++) linhas.add(Text.translatable("tooltip.magia.cetro." + i).formatted(Formatting.GRAY));
	}
}
