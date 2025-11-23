package dev.kuylar.lvbwmgto.mixin;

import dev.kuylar.lvbwmgto.Lvbwmgto;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.math.Vec3i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class MobEntityMixins {
	@Shadow
	protected abstract Vec3i getItemPickUpRangeExpander();

	@Shadow
	protected abstract void loot(ItemEntity item);

	@Shadow
	public abstract boolean canPickUpLoot();

	@Shadow
	public abstract boolean canGather(net.minecraft.item.ItemStack stack);

	@Inject(method = "tickMovement", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/LivingEntity;tickMovement()V",
			shift = At.Shift.AFTER
	), cancellable = true)
	public void tickMovementMixin(CallbackInfo ci) {
		MobEntity mob = (MobEntity) (Object) this;
		if (!(mob instanceof VillagerEntity)) return;
		mob.getWorld().getProfiler().push("lootingVillager");
		if (!mob.getWorld().isClient && this.canPickUpLoot() && mob.isAlive() && !mob.isDead()) {
			Vec3i vec3i = this.getItemPickUpRangeExpander();

			for (ItemEntity itemEntity : mob.getWorld().getNonSpectatingEntities(ItemEntity.class, mob.getBoundingBox().expand((double) vec3i.getX(), (double) vec3i.getY(), (double) vec3i.getZ()))) {
				if (!itemEntity.isRemoved() && !itemEntity.getStack().isEmpty() && !itemEntity.cannotPickup() && this.canGather(itemEntity.getStack())) {
					this.loot(itemEntity);
				}
			}
		}

		mob.getWorld().getProfiler().pop();
		ci.cancel();
	}
}
