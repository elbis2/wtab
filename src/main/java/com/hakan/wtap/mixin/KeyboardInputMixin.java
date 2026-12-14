package com.hakan.wtap.mixin;

import com.hakan.wtap.WTap;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void wtap$tick(CallbackInfo ci) {
        PlayerInput in = this.playerInput;
        PlayerInput out = WTap.tick(in);
        if (out == in) return;

        this.playerInput = out;
        float forward = (out.forward() ? 1 : 0) - (out.backward() ? 1 : 0);
        float side = (out.left() ? 1 : 0) - (out.right() ? 1 : 0);
        this.movementVector = new Vec2f(side, forward).normalize();
    }
}
