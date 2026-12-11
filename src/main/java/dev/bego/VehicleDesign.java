package dev.bego;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
public final class VehicleDesign {
 public static boolean touches(BuildEngine.Plan a,BuildEngine.Plan b){
  int x=Math.min(a.x()+a.w(),b.x()+b.w())-Math.max(a.x(),b.x());
  int y=Math.min(a.y()+a.h(),b.y()+b.h())-Math.max(a.y(),b.y());
  int z=Math.min(a.z()+a.d(),b.z()+b.d())-Math.max(a.z(),b.z());
  return (x==0&&y>0&&z>0)||(y==0&&x>0&&z>0)||(z==0&&x>0&&y>0);
 }
 public static boolean overlap(BuildEngine.Plan a,BuildEngine.Plan b){
  return a.x()<b.x()+b.w()&&a.x()+a.w()>b.x()&&a.y()<b.y()+b.h()&&a.y()+a.h()>b.y()&&a.z()<b.z()+b.d()&&a.z()+a.d()>b.z();
 }
 public static boolean connected(List<BuildEngine.Plan> list){
  if(list.isEmpty())return false;
  boolean[] seen=new boolean[list.size()];ArrayDeque<Integer> q=new ArrayDeque<>();seen[0]=true;q.add(0);int reached=0;
  while(!q.isEmpty()){var a=list.get(q.remove());reached++;for(int i=0;i<list.size();i++)if(!seen[i]&&touches(a,list.get(i))){seen[i]=true;q.add(i);}}
  return reached==list.size();
 }
 public static NbtCompound encode(List<BuildEngine.Plan> list,UUID user){
  int minX=Integer.MAX_VALUE,minY=Integer.MAX_VALUE,minZ=Integer.MAX_VALUE,maxX=Integer.MIN_VALUE,maxY=Integer.MIN_VALUE,maxZ=Integer.MIN_VALUE,engines=0,wheels=0;
  double power=0,torque=0,mass=0;BuildEngine.Plan seat=null;
  for(var p:list){
   if(VehicleParts.wheel(p.state()))wheels++;
   if(VehicleParts.engine(p.state())){engines++;power+=VehicleParts.power(p.state());torque+=VehicleParts.torque(p.state());}
   if(VehicleParts.kind(p.state()).equals("seat")&&seat==null)seat=p;
   mass+=p.w()*p.h()*p.d()/128.0;
   minX=Math.min(minX,p.x());minY=Math.min(minY,p.y());minZ=Math.min(minZ,p.z());maxX=Math.max(maxX,p.x()+p.w());maxY=Math.max(maxY,p.y()+p.h());maxZ=Math.max(maxZ,p.z()+p.d());
  }
  if(seat==null||wheels<4||engines<1)throw new IllegalArgumentException("missing parts");
  NbtCompound data=new NbtCompound();NbtList entries=new NbtList();double cx=(minX+maxX)/2.0,cz=(minZ+maxZ)/2.0;
  for(var p:list){
   NbtCompound e=new NbtCompound();e.put("state",NbtHelper.fromBlockState(p.state()));e.putDouble("x",(p.x()-cx-8+p.w()/2.0)/16);e.putDouble("y",(p.y()-minY)/16.0);e.putDouble("z",(p.z()-cz-8+p.d()/2.0)/16);e.putInt("w",p.w());e.putInt("h",p.h());e.putInt("d",p.d());entries.add(e);
  }
  data.put("parts",entries);data.putDouble("width",(maxX-minX)/16.0);data.putDouble("height",(maxY-minY)/16.0);data.putDouble("depth",(maxZ-minZ)/16.0);
  data.putDouble("seatX",(seat.x()+seat.w()/2.0-cx)/16);data.putDouble("seatY",(seat.y()+2-minY)/16.0);data.putDouble("seatZ",(seat.z()+seat.d()/2.0-cz)/16);
  data.putInt("frontQuarter",frontQuarter(seat.state()));data.putInt("engines",engines);data.putInt("count",list.size());data.putDouble("power",power);data.putDouble("torque",torque);data.putDouble("mass",mass);data.putInt("wheels",wheels);data.putUuid("owner",user);return data;
 }
 // Seat model back is on local -Z; its open side is the front.
 public static int frontQuarter(net.minecraft.block.BlockState seat){
  return switch(seat.get(CatalogBlock.FACING)){case EAST->1;case SOUTH->2;case WEST->3;default->0;};
 }
 public static int frontQuarter(NbtCompound design){
  if(design.contains("frontQuarter"))return Math.floorMod(design.getInt("frontQuarter"),4);
  NbtList parts=design.getList("parts",10);
  for(int i=0;i<parts.size();i++){
   var state=NbtHelper.toBlockState(net.minecraft.registry.Registries.BLOCK.getReadOnlyWrapper(),parts.getCompound(i).getCompound("state"));
   if(VehicleParts.kind(state).equals("seat"))return frontQuarter(state);
  }return 0;
 }
 public static boolean spawn(ServerWorld world,PlayerEntity player,BlockPos ground,NbtCompound data){
  VehicleEntity vehicle=new VehicleEntity(Bego.VEHICLE,world);vehicle.setDesign(data);vehicle.setYaw(player.getYaw());vehicle.setPosition(ground.getX()+.5,ground.getY()+.01,ground.getZ()+.5);vehicle.setBoundingBox(vehicle.calculateBoundingBox());
  Box b=vehicle.getBoundingBox();
  for(BlockPos pos:BlockPos.iterate(MathHelper.floor(b.minX),MathHelper.floor(b.minY),MathHelper.floor(b.minZ),MathHelper.floor(b.maxX),MathHelper.floor(b.maxY),MathHelper.floor(b.maxZ))){
   if(!world.isInBuildLimit(pos)||!world.isChunkLoaded(pos)||!world.getWorldBorder().contains(pos)||!world.canPlayerModifyAt(player,pos))return false;
  }
  return world.isSpaceEmpty(vehicle,b)&&world.spawnEntity(vehicle);
 }
}
