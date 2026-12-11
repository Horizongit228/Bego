package dev.bego;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
public final class VehicleNetwork {
 public record Input(int bits) implements CustomPayload {
  public static final Id<Input> ID=new Id<>(Identifier.of("bego","drive"));
  public static final PacketCodec<RegistryByteBuf,Input> CODEC=PacketCodec.of((value,buf)->buf.writeByte(value.bits()),buf->new Input(buf.readUnsignedByte()));
  public Id<? extends CustomPayload> getId(){return ID;}
 }
 static void init(){PayloadTypeRegistry.playC2S().register(Input.ID,Input.CODEC);ServerPlayNetworking.registerGlobalReceiver(Input.ID,(data,ctx)->ctx.server().execute(()->{if(ctx.player().getVehicle() instanceof VehicleEntity vehicle)vehicle.input(ctx.player(),data.bits());}));}
}
