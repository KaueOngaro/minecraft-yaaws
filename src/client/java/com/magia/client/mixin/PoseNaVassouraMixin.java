package com.magia.client.mixin;

import com.magia.vassoura.VassouraEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Montado na vassoura: pernas penduradas dos dois lados e as mãos livres segurando o cabo. */
@Mixin(BipedEntityModel.class)
public abstract class PoseNaVassouraMixin<T extends LivingEntity> {
	@Shadow @Final public ModelPart rightArm;
	@Shadow @Final public ModelPart leftArm;
	@Shadow @Final public ModelPart rightLeg;
	@Shadow @Final public ModelPart leftLeg;

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void magia$pose(T e, float passo, float forca, float tempo, float giro, float inclinacao, CallbackInfo ci) {
		if (!(e.getVehicle() instanceof VassouraEntity)) return;
		float balanco = (float) Math.sin(tempo * 0.12f) * 0.05f;
		rightLeg.setAngles(-0.55f + balanco, 0.12f, 0.16f);
		leftLeg.setAngles(-0.40f - balanco, -0.12f, -0.16f);
		if (e.handSwingProgress > 0 || e.isUsingItem()) return;
		boolean destro = e.getMainArm() == Arm.RIGHT;
		if ((destro ? e.getMainHandStack() : e.getOffHandStack()).isEmpty()) rightArm.setAngles(-0.95f, -0.42f, 0);
		if ((destro ? e.getOffHandStack() : e.getMainHandStack()).isEmpty()) leftArm.setAngles(-0.95f, 0.42f, 0);
	}
}
