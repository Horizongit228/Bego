package dev.bego;
import java.util.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.networking.v1.*;
public final class RotationControl {
 private static final Map<UUID,Integer> TURNS=new HashMap<>();
 public record Rotate() implements CustomPayload {
  public static final Id<Rotate> ID=new Id<>(Identifier.of("bego","rotate"));
  public static final PacketCodec<RegistryByteBuf,Rotate> CODEC=PacketCodec.unit(new Rotate());
  public Id<? extends CustomPayload> getId(){return ID;}
 }
 public static int turns(PlayerEntity p){return TURNS.getOrDefault(p.getUuid(),0);}
 public static void init(){PayloadTypeRegistry.playC2S().register(Rotate.ID,Rotate.CODEC);ServerPlayNetworking.registerGlobalReceiver(Rotate.ID,(payload,ctx)->ctx.server().execute(()->TURNS.merge(ctx.player().getUuid(),1,(a,b)->(a+b)%4)));ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->TURNS.remove(handler.player.getUuid()));}
}
