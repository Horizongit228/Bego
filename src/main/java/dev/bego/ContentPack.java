package dev.bego;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import com.google.gson.*;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
public final class ContentPack {
 public static final List<Block> TRANSPARENT=new ArrayList<>();
 public static final Set<String> SEATS=new HashSet<>();
 static void register(){
  try(var stream=ContentPack.class.getResourceAsStream("/bego_content.json")){
   if(stream==null)throw new IllegalStateException("Missing Bego content manifest");
   JsonArray forms=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonArray();
   Set<String> ids=new HashSet<>();
   for(JsonElement value:forms){
    JsonObject f=value.getAsJsonObject();String shape=f.get("id").getAsString(),group=f.get("group").getAsString();
    int w=f.get("w").getAsInt(),d=f.get("d").getAsInt(),h=f.get("h").getAsInt();
    List<double[]> body=new ArrayList<>(),outline=new ArrayList<>();
    for(JsonElement el:f.getAsJsonArray("boxes")){
     JsonObject element=el.getAsJsonObject();JsonArray box=element.getAsJsonArray("box");double[] b=new double[6];for(int i=0;i<6;i++)b[i]=box.get(i).getAsDouble();
     if(element.get("solid").getAsBoolean())body.add(b);outline.add(b);
    }
    for(JsonElement c:f.getAsJsonArray("colors")){
     String id=shape+(f.has("uncolored")&&f.get("uncolored").getAsBoolean()?"":"_"+c.getAsString());
     if(!ids.add(id)||Registries.BLOCK.containsId(Identifier.of("bego",id)))throw new IllegalStateException("Duplicate part "+id);
     Identifier key=Identifier.of("bego",id);
     Block block=Registry.register(Registries.BLOCK,key,new CatalogBlock(AbstractBlock.Settings.create().strength(.5f).nonOpaque(),w,d,h,"content_"+shape,body,outline));
     Item item=Registry.register(Registries.ITEM,key,new BlockItem(block,new Item.Settings()));BegoGroups.add(group,item);
     if(f.has("transparent")&&f.get("transparent").getAsBoolean())TRANSPARENT.add(block);
     if(shape.startsWith("seat_"))SEATS.add(id);
    }
   }
   System.out.println("Bego content pack: "+ids.size()+" variants / "+forms.size()+" shapes");
  }catch(IOException ex){throw new IllegalStateException("Cannot read Bego content",ex);}
 }
}
