package dev.bego;
import java.util.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.*;
public final class PixelKeys {
 private static final Map<UUID,Long> LAST=new HashMap<>();
 public record Nudge(boolean inward) implements CustomPayload{
  public static final Id<Nudge> ID=new Id<>(Identifier.of("bego","nudge"));
  public static final PacketCodec<RegistryByteBuf,Nudge> CODEC=PacketCodec.of((value,buf)->buf.writeBoolean(value.inward()),buf->new Nudge(buf.readBoolean()));
  public Id<? extends CustomPayload> getId(){return ID;}
 }
 static void init(){
  PayloadTypeRegistry.playC2S().register(Nudge.ID,Nudge.CODEC);
  ServerPlayNetworking.registerGlobalReceiver(Nudge.ID,(packet,ctx)->ctx.server().execute(()->{
   var p=ctx.player();var world=p.getWorld();
   if(p.isSpectator()||p.hasVehicle()||!p.getAbilities().allowModifyWorld)return;
   long now=world.getTime();if(Objects.equals(LAST.put(p.getUuid(),now),now))return;
   var ray=p.raycast(p.getBlockInteractionRange(),1f,false);
   if(!(ray instanceof BlockHitResult hit)||hit.getType()!=HitResult.Type.BLOCK)return;
   var move=BuildEngine.movePlan(world,hit,packet.inward());if(move==null)return;
   boolean ok=BuildEngine.relocate(world,p,move);
   p.sendMessage(Text.translatable(ok?"message.bego.moved_pixel":"message.bego.move_blocked"),true);
  }));
  ServerPlayConnectionEvents.DISCONNECT.register((h,s)->LAST.remove(h.player.getUuid()));
 }
}
