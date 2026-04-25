package com.lion.villagersplus.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityAccessorMixin {

    // In modern MC the field is `wasTouchingWater` (boolean). We keep the public
    // method name `setTouchingWater` so existing callers don't need to change.
    @Accessor("wasTouchingWater")
    void setTouchingWater(boolean inWater);
}
