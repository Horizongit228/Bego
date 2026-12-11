import json, pathlib, struct, zlib, math
root=pathlib.Path('src/main/resources')
colors=["white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"]
sizes=[[1,5],[1,7],[2,5],[2,7],[3,4],[3,5],[3,6],[3,8],[4,5],[4,7],[5,5],[5,6],[5,8],[6,7],[7,7],[7,8],[1,1],[1,2],[1,3],[1,4],[1,6],[1,8],[2,2],[2,3],[2,4],[2,6],[2,8],[3,3],[4,4],[4,6],[4,8],[6,6],[6,8],[8,8]]
types=["brick","plate","tile","step","slope"]
def put(path,obj):
 p=root/path;p.parent.mkdir(parents=True,exist_ok=True);data=json.dumps(obj,ensure_ascii=False,separators=(',',':'))
 if not p.exists() or p.read_text(encoding='utf-8')!=data:p.write_text(data,encoding='utf-8')
def png(path):
 # Original 3x5 pixel lettering, transparent background not required.
 glyphs=['110 101 110 101 110','111 100 110 100 111','111 100 101 101 111','111 101 101 101 111']
 rows=[b'\x00'+bytes(v for x in range(32) for v in ((255,255,255,255) if 8<=y<23 and 2<=x<30 and (x-2)//7<4 and (x-2)%7<6 and glyphs[(x-2)//7].split()[(y-8)//3][((x-2)%7)//2]=='1' else (90,90,90,255))) for y in range(32)]
 def chunk(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
 p=root/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',32,32,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(b''.join(rows)))+chunk(b'IEND',b''))

palette=['f1f1ec','ef8424','c54ba6','69b9e9','f6cf32','8bc53e','ed94b4','4d5056','b1b5b7','169ca5','7948b6','315fc2','805137','3b914c','d52c32','25272d']
def plastic(color,hexcode):
 rgb=tuple(bytes.fromhex(hexcode))
 def write(name,logo):
  rows=[]
  glyphs=['110 101 110 101 110','111 100 110 100 111','111 100 101 101 111','111 101 101 101 111']
  for y in range(32):
   row=bytearray([0])
   for x in range(32):
    factor=1.07 if y<2 or x==0 else .88 if y>=30 or x==31 else 1.0
    if logo and 8<=y<23 and 2<=x<30 and (x-2)%7<6 and glyphs[(x-2)//7].split()[(y-8)//3][((x-2)%7)//2]=='1':factor=.72
    row.extend([min(255,int(c*factor)) for c in rgb]+[255])
   rows.append(row)
  def chunk(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
  p=root/f'assets/bego/textures/block/{name}.png';p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',32,32,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(b''.join(rows)))+chunk(b'IEND',b''))
 write(color+'_plastic',False);write(color+'_logo',True)
for c,hx in zip(colors,palette):plastic(c,hx)
faces={k:{'texture':'#all'} for k in ['north','south','east','west','up','down']}
def box(a,b,stud=False):
 f=dict(faces)
 if stud:f['up']={'texture':'#logo','uv':[0,0,16,16]}
 return {'from':a,'to':b,'faces':f}
def gui_transform(w,d,top):
 # Project the model bounds at the actual inventory viewing angle.
 # Keep a generous margin within the 16-pixel slot.
 span=(2*w+2*d)/math.sqrt(2)
 projected_height=math.cos(math.pi/6)*top+math.sin(math.pi/6)*span
 scale=min(3.2,12.0/max(span,projected_height))
 center=8-top/2
 return {'rotation':[30,225,0],'translation':[0,round(center*math.cos(math.pi/6)*scale,4),round(center*math.sin(math.pi/6)*scale,4)],'scale':[round(scale,4)]*3}
ru_colors=['белый','оранжевый','пурпурный','голубой','жёлтый','лаймовый','розовый','серый','светло-серый','бирюзовый','фиолетовый','синий','коричневый','зелёный','красный','чёрный']
langs={l:json.loads((root/f'assets/bego/lang/{l}.json').read_text(encoding='utf-8')) for l in ['en_us','ru_ru']}
for w,d in sizes:
 for t in types:
  if t in ['step','slope'] and d<2:continue
  # Build geometry once; color variants share this model and display transform.
  for color in colors:
   if t in ['step','slope'] and d<2:continue
   name=f'{t}_{w}x{d}_{color}';x,z=8-w,8-d;h=3 if t=='brick' else 1
   geom=f'{t}_{w}x{d}'
   if color==colors[0]:
    els=[box([x,0,z],[x+2*w,h,z+2*d])]
    if t in ['step','slope']:
     for j in range(d):
      top=(3 if j>=d//2 else 1) if t=='step' else 1+2*j/(d-1)
      if top>1:els.append(box([x,1,z+2*j],[x+2*w,top,z+2*j+2]))
    if t in ['brick','plate']:
     for i in range(w):
      for j in range(d):
       a,b=x+2*i,z+2*j
       els.append(box([a+.3,h,b+.5],[a+1.7,h+.8,b+1.5],True))
       els.append(box([a+.5,h,b+.3],[a+1.5,h+.8,b+.5],False))
       els.append(box([a+.5,h,b+1.5],[a+1.5,h+.8,b+1.7],False))
    else:
     # small brand tile on the top surface of the last row
     top=3 if t in ['step','slope'] else h
     els.append(box([x+.2,top,z+2*d-1.8],[x+1.8,top+.02,z+2*d-.2],True))
    display={'gui':gui_transform(w,d,max(e['to'][1] for e in els)),'ground':{'translation':[0,3,0],'scale':[0.7]*3},'fixed':{'rotation':[0,180,0],'translation':[0,4,0],'scale':[1.2]*3}}
    put(f'assets/bego/models/block/geometry/{geom}.json',{'elements':els,'display':display})
   put(f'assets/bego/models/block/{name}.json',{'parent':f'bego:block/geometry/{geom}','textures':{'all':f'bego:block/{color}_plastic','particle':f'bego:block/{color}_plastic','logo':f'bego:block/{color}_logo'}})
   put(f'assets/bego/models/item/{name}.json',{'parent':f'bego:block/{name}'})
   put(f'assets/bego/blockstates/{name}.json',{'variants':{f'facing={direction}':{'model':f'bego:block/{name}','y':angle} for direction,angle in [('north',0),('east',90),('south',180),('west',270)]}})
   put(f'data/bego/loot_table/blocks/{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'bego:{name}'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
   langs['en_us'][f'block.bego.{name}']=f'Bego {color.replace("_"," ")} {t} {w}x{d}'
   langs['ru_ru'][f'block.bego.{name}']=f'Bego '+{'brick':'кирпич','plate':'пластина','tile':'плитка','step':'ступень','slope':'скос'}[t]+f' {w}×{d} ({ru_colors[colors.index(color)]})'
for l,data in langs.items():put(f'assets/bego/lang/{l}.json',data)
for p in (root/'assets/bego/models/block').glob('slot*.json'):
 m=json.loads(p.read_text());m['textures'].update({'logo':'bego:block/red_logo','all':'bego:block/red_plastic','particle':'bego:block/red_plastic'})
 for e in m['elements'][1:]:e['faces']['up']={'texture':'#logo','uv':[0,0,16,16]}
 put(str(p.relative_to(root)),m)
p=root/'assets/bego/models/block/brick.json'
m=json.loads(p.read_text());m['textures'].update({'logo':'bego:block/red_logo','all':'bego:block/red_plastic','particle':'bego:block/red_plastic'})
for e in m['elements'][1:]:e['faces']['up']={'texture':'#logo','uv':[0,0,16,16]}
put(str(p.relative_to(root)),m)

put('assets/bego/models/item/brick.json',{'parent':'bego:block/brick','display':{'gui':gui_transform(4,2,4)}})

# Mechanical parts, using original Bego plastic materials.
for name,w,d,h in [('wheel',2,4,8),('wheel_small',1,2,4),('wheel_medium',2,3,6),('wheel_large',3,6,12),('wheel_monster',4,8,16),('engine',4,4,5),('engine_sport',4,4,6),('engine_diesel',4,6,6),('engine_electric',3,4,4),('seat',3,3,4),('axle',1,6,2),('chassis',4,8,2)]:
 x,z=8-w,8-d
 els=[box([x,0,z],[x+2*w,h,z+2*d])]
 if name.startswith('wheel'):
  els=[]
  radius=h/2
  for j in range(h):
   half=min(radius,math.sqrt(max(0,radius**2-(j+.5-radius)**2)))
   els.append(box([x,j,8-half],[x+2*w,j+1,8+half]))
  # Contrasting hub and asymmetric spoke stripe make rotation visible.
  for side in [x,x+2*w-.15]:
   for a,b in [(radius*.42,radius*.42),(radius*.10,radius*.78)]:
    e=box([side,radius-b,8-a],[side+.15,radius+b,8+a])
    e['faces']={k:{'texture':'#hub'} for k in faces}
    # Move decorative face slightly outward to avoid tire-face z-fighting.
    if side==x:e['from'][0]-=.015
    else:e['to'][0]+=.015
    els.append(e)
 if name.startswith('engine'):
  els=[box([x,0,z],[x+2*w,h-1,z+2*d])]
  for i in range(w-1):els.append(box([x+i*2+1,h-1,z+1],[x+i*2+2,h,z+2*d-1]))
 if name=='seat':
  els=[box([x,0,z],[x+2*w,2,z+2*d]),box([x,2,z],[x+2*w,h,z+2])]
 if name=='axle':
  els=[box([x,0,z],[x+2*w,h,z+2*d])]
 color='black' if name.startswith('wheel') else {'engine':'gray','engine_sport':'red','engine_diesel':'brown','engine_electric':'cyan','seat':'blue','axle':'light_gray','chassis':'gray'}[name]
 put(f'assets/bego/models/block/{name}.json',{'textures':{'all':f'bego:block/{color}_plastic','particle':f'bego:block/{color}_plastic','logo':f'bego:block/{color}_logo','hub':'bego:block/light_gray_plastic'},'elements':els})
 put(f'assets/bego/models/item/{name}.json',{'parent':f'bego:block/{name}','display':{'gui':gui_transform(w,d,h)}})
 put(f'assets/bego/blockstates/{name}.json',{'variants':{f'facing={di}':{'model':f'bego:block/{name}','y':a} for di,a in [('north',0),('east',90),('south',180),('west',270)]}})
 put(f'data/bego/loot_table/blocks/{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'bego:{name}'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
put('assets/bego/models/item/vehicle_tool.json',{'parent':'minecraft:item/handheld','textures':{'layer0':'minecraft:item/iron_hoe'}})

for name in ['compact','pickup','buggy']:
 put(f'assets/bego/models/item/blueprint_{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'minecraft:item/paper'}})

put('assets/bego/models/item/precision_tool.json',{'parent':'minecraft:item/handheld','textures':{'layer0':'minecraft:item/compass'}})

# Shared content manifest: same cuboids drive Java selection/collision and model generation.
pack=json.loads((root/'bego_content.json').read_text(encoding='utf-8'))
def glass_texture(color,hexcode):
 rgb=tuple(bytes.fromhex(hexcode))
 rows=[]
 for y in range(32):
  row=bytearray([0])
  for x in range(32):
   edge=x in (0,31) or y in (0,31)
   shine=(x+y in (12,13,18)) and 2<x<29 and 2<y<29
   row.extend([min(255,int(c*(1.15 if shine else 1))) for c in rgb]+[210 if edge else 130 if shine else 75])
  rows.append(row)
 def chunk(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
 p=root/f'assets/bego/textures/block/{color}_glass.png';p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',32,32,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(b''.join(rows)))+chunk(b'IEND',b''))
glass_colors={c for f in pack if any(e['mat']=='glass' for e in f['boxes']) for c in f['colors']}
for c,hx in zip(colors,palette):
 if c in glass_colors:glass_texture(c,hx)
 else:
  stale=root/f'assets/bego/textures/block/{c}_glass.png'
  if stale.exists():stale.unlink()
seen=set()
for f in pack:
 w,d,h=f['w'],f['d'],f['h']
 els=[]
 for e in f['boxes']:
  a,b=e['box'][:3],e['box'][3:]
  assert all(-.0001<=a[i]<b[i]<=16.0001 for i in range(3)),(f['id'],e)
  element=box(a,b)
  element['faces']={k:{'texture':'#'+e['mat']} for k in faces}
  els.append(element)
 geom='content_'+f['id']
 put(f'assets/bego/models/block/geometry/{geom}.json',{'elements':els,'display':{'gui':gui_transform(w,d,max(e['box'][4] for e in f['boxes']))}})
 for c in f['colors']:
  name=f['id'] if f.get('uncolored') else f['id']+'_'+c
  assert name not in seen,name
  seen.add(name)
  materials={e['mat'] for e in f['boxes']}
  textures={'all':f'bego:block/{c}_plastic','particle':'#all','metal':'bego:block/light_gray_plastic','dark':'bego:block/black_plastic','leaf':'bego:block/green_plastic','wood':'bego:block/brown_plastic','lens':f'bego:block/{c}_plastic' if f.get('lens') else 'bego:block/yellow_plastic','glass':f'bego:block/{c}_glass'}
  textures={k:v for k,v in textures.items() if k in materials or k in ('all','particle')}
  put(f'assets/bego/models/block/{name}.json',{'parent':f'bego:block/geometry/{geom}','textures':textures})
  put(f'assets/bego/models/item/{name}.json',{'parent':f'bego:block/{name}'})
  stale=root/f'assets/bego/models/item/geometry/{geom}.json'
  if stale.exists():stale.unlink()
  put(f'assets/bego/blockstates/{name}.json',{'variants':{f'facing={di}':{'model':f'bego:block/{name}','y':a} for di,a in [('north',0),('east',90),('south',180),('west',270)]}})
  put(f'data/bego/loot_table/blocks/{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'bego:{name}'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
  langs['en_us'][f'block.bego.{name}']='Bego '+f['en']+('' if f.get('uncolored') else ' ('+c.replace('_',' ')+')')
  langs['ru_ru'][f'block.bego.{name}']='Bego '+f['ru']+('' if f.get('uncolored') else ' ('+ru_colors[colors.index(c)]+')')
for l,data in langs.items():put(f'assets/bego/lang/{l}.json',data)
print(f'Content pack: {len(seen)} variants, {len(pack)} shapes; base catalog: {sum(1 for w,d in sizes for t in types if not(t in ("step","slope") and d<2))*len(colors)}')
