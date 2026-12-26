package org.mirror.relicgoety.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AreaEffectCloud.class)
abstract class AreaEffectCloudMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<LivingEntity> relicgoety$applySeedEffects(List<LivingEntity> targets) {
        var cloud = (AreaEffectCloud) (Object) this;
        var data = cloud.getPersistentData();
        String key = "relicgoety:protected_seed_thrower";
        if (data.hasUUID(key)) {
            var thrower = data.getUUID(key);
            targets = targets.stream().filter(target -> !thrower.equals(target.getUUID())).toList();
        }
        if (data.getBoolean("relicgoety:wilting")) {
            for (var target : targets) {
                if (target.isAffectedByPotions() && cloud.position().subtract(target.position()).horizontalDistanceSqr()
                        <= cloud.getRadius() * cloud.getRadius()) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40), cloud);
                }
            }
        }
        return targets;
    }
}
