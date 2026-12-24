package owlfroggy.terracottaclient.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import owlfroggy.terracottaclient.TCClient;

@Mixin(ClientCommonPacketListenerImpl.class)
public class CommandTreeInterceptor {
    @Inject(
        method = "handleCommands",
        at = @At(
            value = "TAIL"
        )
    )
    private void onCommandTreeReceived(ClientboundCommandsPacket packet, CallbackInfo ci) {
        SuggestionBox box = ((ClientCommonPacketListenerAccessor) TCClient.MCI.getConnection()).getCommandSuggestions();
        @SuppressWarnings("unchecked")
        CommandDispatcher<SuggestionContext> dispatcher = ((CommandBoxAccessor<SuggestionContext>) box).getDispatcher();

        boolean hasLagslayerCommand =
            dispatcher.getRoot()
            .getChildren()
            .stream()
            .anyMatch(node -> node.getName().equals("lagslayer"));

        TCClient.setIsOnDiamondFire(hasLagslayerCommand);
    }
}