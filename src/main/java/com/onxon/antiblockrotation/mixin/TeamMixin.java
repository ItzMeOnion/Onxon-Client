package com.onxon.antiblockrotation.mixin;

import com.onxon.antiblockrotation.SidebarEditor;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.MutableText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Team.class)
public class TeamMixin {
    @Inject(method = "decorateName", at = @At("RETURN"), cancellable = true)
    private static void abr$line(CallbackInfoReturnable<MutableText> cir) {
        cir.setReturnValue(SidebarEditor.line(cir.getReturnValue()));
    }
}
