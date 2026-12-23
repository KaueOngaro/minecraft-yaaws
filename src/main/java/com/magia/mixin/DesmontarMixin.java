package com.magia.mixin;

import com.magia.vassoura.VassouraEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Na vassoura, shift desce em vez de desmontar no ar. */
@Mixin(PlayerEntity.class)
public abstract class DesmontarMixin {
	@Inject(method = "shouldDismount", at = @At("RETURN"), cancellable = true)
	private void magia$soNoChao(CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && ((PlayerEntity) (Object) this).getVehicle() instanceof VassouraEntity v && !v.podeDesmontar()) {
			cir.setReturnValue(false);
		}
	}
}
