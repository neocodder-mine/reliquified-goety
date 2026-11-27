package org.mirror.relicgoety.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AreaEffectCloud.class)
abstract class AreaEffectCloudMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<LivingEntity> relicgoety$excludeSeedThrower(List<LivingEntity> targets) {
        var data = ((AreaEffectCloud) (Object) this).getPersistentData();
        String key = "relicgoety:protected_seed_thrower";
        if (!data.hasUUID(key)) {
            return targets;
        }
        var thrower = data.getUUID(key);
        return targets.stream().filter(target -> !thrower.equals(target.getUUID())).toList();
    }
}
