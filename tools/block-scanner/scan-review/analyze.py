#!/usr/bin/env python3
import gzip, json, math, struct
from collections import Counter
from pathlib import Path
from PIL import Image, ImageDraw

HERE=Path(__file__).resolve().parent
OUT=HERE/"review-output"
OUT.mkdir(exist_ok=True)

NAMES={1:"stone",2:"grass",3:"dirt",4:"cobblestone",5:"planks",7:"bedrock",8:"flowing_water",9:"water",10:"flowing_lava",11:"lava",12:"sand",13:"gravel",14:"gold_ore",15:"iron_ore",16:"coal_ore",17:"log",18:"leaves",20:"glass",21:"lapis_ore",22:"lapis_block",23:"dispenser",24:"sandstone",25:"noteblock",30:"cobweb",35:"wool",41:"gold_block",42:"iron_block",45:"bricks",47:"bookshelf",48:"mossy_cobblestone",49:"obsidian",50:"torch",52:"mob_spawner",53:"oak_stairs",54:"chest",56:"diamond_ore",57:"diamond_block",58:"crafting_table",61:"furnace",62:"lit_furnace",63:"standing_sign",68:"wall_sign",73:"redstone_ore",79:"ice",80:"snow",82:"clay",84:"jukebox",85:"fence",87:"netherrack",88:"soul_sand",89:"glowstone",90:"portal",98:"stonebrick",101:"iron_bars",102:"glass_pane",103:"melon",110:"mycelium",112:"nether_brick",116:"enchanting_table",117:"brewing_stand",118:"cauldron",121:"end_stone",123:"redstone_lamp_off",124:"redstone_lamp",127:"cocoa",129:"emerald_ore",130:"ender_chest",133:"emerald_block",137:"command_block",138:"beacon",139:"cobblestone_wall",140:"flower_pot",144:"skull",145:"anvil",146:"trapped_chest",149:"unpowered_comparator",150:"powered_comparator",151:"daylight_detector",152:"redstone_block",153:"quartz_ore",154:"hopper",155:"quartz_block",158:"dropper",159:"stained_hardened_clay",160:"stained_glass_pane",165:"slime_block",168:"prismarine",169:"sea_lantern",170:"hay_block",172:"hardened_clay",173:"coal_block",174:"packed_ice",175:"double_plant",176:"standing_banner",177:"wall_banner",179:"red_sandstone",198:"end_rod",201:"purpur_block",206:"end_bricks",213:"magma",216:"bone_block"}
TE_ALLOWED={"Chest":{54,146},"Furnace":{61,62},"Sign":{63,68},"EnderChest":{130},"RecordPlayer":{84},"MobSpawner":{52},"Music":{25},"Beacon":{138},"Hopper":{154},"Dropper":{158},"Trap":{23},"FlowerPot":{140},"Banner":{176,177},"Skull":{144},"Control":{137,210,211},"DLDetector":{151,178},"Comparator":{149,150},"Cauldron":{118}}

class Reader:
    def __init__(self,b): self.b=b; self.p=0
    def take(self,n):
        if n<0 or self.p+n>len(self.b): raise ValueError("truncated NBT")
        v=self.b[self.p:self.p+n]; self.p+=n; return v
    def u(self,f): return struct.unpack(f,self.take(struct.calcsize(f)))[0]
    def string(self): return self.take(self.u(">H")).decode("utf-8","replace")
    def payload(self,t):
        if t==1:return self.u(">b")
        if t==2:return self.u(">h")
        if t==3:return self.u(">i")
        if t==4:return self.u(">q")
        if t==5:return self.u(">f")
        if t==6:return self.u(">d")
        if t==7:
            n=self.u(">i")
            if n<0:raise ValueError("negative byte array")
            return self.take(n)
        if t==8:return self.string()
        if t==9:
            et,n=self.u(">b"),self.u(">i")
            if n<0 or n>100000000:raise ValueError("invalid list length")
            return (et,[self.payload(et) for _ in range(n)])
        if t==10:
            d={}
            while True:
                ct=self.u(">B")
                if ct==0:break
                d[self.string()]=(ct,self.payload(ct))
            return d
        if t==11:
            n=self.u(">i")
            if n<0:raise ValueError("negative int array")
            return [self.u(">i") for _ in range(n)]
        if t==12:
            n=self.u(">i")
            if n<0:raise ValueError("negative long array")
            return [self.u(">q") for _ in range(n)]
        raise ValueError("unsupported tag type "+str(t))

def parse(path):
    raw=gzip.decompress(path.read_bytes()); r=Reader(raw)
    if r.u(">B")!=10:raise ValueError("root is not TAG_Compound")
    rootname=r.string()
    if rootname!="Schematic":raise ValueError("root name is "+repr(rootname))
    root=r.payload(10)
    v=lambda k,d=None:root[k][1] if k in root else d
    w,h,l=v("Width"),v("Height"),v("Length"); blocks,meta=v("Blocks"),v("Data")
    if not all(isinstance(x,int) and x>0 for x in (w,h,l)):raise ValueError("invalid dimensions")
    vol=w*h*l
    if not isinstance(blocks,bytes) or len(blocks)!=vol:raise ValueError("Blocks length mismatch")
    if not isinstance(meta,bytes) or len(meta)!=vol:raise ValueError("Data length mismatch")
    tes=v("TileEntities",(9,(10,[])))[1][1]; ents=v("Entities",(9,(10,[])))[1][1]
    issues=[]
    for i,te in enumerate(tes):
        g=lambda k,d=-999999:int(te[k][1]) if k in te else d
        x,y,z=g("x"),g("y"),g("z")
        if not(0<=x<w and 0<=y<h and 0<=z<l):
            issues.append("tile entity %d out of bounds (%d,%d,%d)"%(i,x,y,z)); continue
        bid=blocks[(y*l+z)*w+x]; ident=te.get("id",(8,"?"))[1]
        if ident in TE_ALLOWED and bid not in TE_ALLOWED[ident]:
            issues.append("tile entity %d %s on block ID %d"%(i,ident,bid))
    c=Counter(blocks)
    return {"name":path.name,"w":w,"h":h,"l":l,"blocks":blocks,"meta":meta,"root":root,"tes":tes,"ents":ents,
            "offx":int(v("WEOffsetX",0)),"offy":int(v("WEOffsetY",0)),"offz":int(v("WEOffsetZ",0)),
            "origin":[int(v("WEOriginX",0)),int(v("WEOriginY",0)),int(v("WEOriginZ",0))],
            "volume":vol,"nonair":vol-c.get(0,0),"counts":c,"issues":issues,"unknown":sorted(i for i in c if i>218)}

def put(out,t,v):
    if t==1:out.write(struct.pack(">b",v))
    elif t==2:out.write(struct.pack(">h",v))
    elif t==3:out.write(struct.pack(">i",v))
    elif t==4:out.write(struct.pack(">q",v))
    elif t==5:out.write(struct.pack(">f",v))
    elif t==6:out.write(struct.pack(">d",v))
    elif t==7:out.write(struct.pack(">i",len(v)));out.write(v)
    elif t==8:
        b=v.encode();out.write(struct.pack(">H",len(b)));out.write(b)
    elif t==9:
        et,seq=v;out.write(struct.pack(">bi",et,len(seq)))
        for x in seq:put(out,et,x)
    elif t==10:
        for n,(ct,cv) in v.items():
            b=n.encode();out.write(struct.pack(">BH",ct,len(b)));out.write(b);put(out,ct,cv)
        out.write(b"\0")
    elif t==11:
        out.write(struct.pack(">i",len(v)))
        for x in v:out.write(struct.pack(">i",x))
    elif t==12:
        out.write(struct.pack(">i",len(v)))
        for x in v:out.write(struct.pack(">q",x))
    else:raise ValueError("unsupported NBT output type "+str(t))

def write_schem(path,w,h,l,blocks,meta,tes):
    import io
    root={"Width":(2,w),"Height":(2,h),"Length":(2,l),"Materials":(8,"Alpha"),
          "Blocks":(7,bytes(blocks)),"Data":(7,bytes(meta)),"Entities":(9,(10,[])),
          "TileEntities":(9,(10,tes)),"WEOriginX":(3,0),"WEOriginY":(3,0),"WEOriginZ":(3,0),
          "WEOffsetX":(3,0),"WEOffsetY":(3,0),"WEOffsetZ":(3,0)}
    b=io.BytesIO(); name=b"Schematic";b.write(struct.pack(">BH",10,len(name)));b.write(name);put(b,10,root)
    path.write_bytes(gzip.compress(b.getvalue(),compresslevel=6))

def merge(ts,label):
    if not ts:raise ValueError("no "+label+" schematics")
    hs={t["h"] for t in ts}
    if len(hs)!=1:raise ValueError("inconsistent tile heights "+str(sorted(hs)))
    minx=min(t["offx"] for t in ts);minz=min(t["offz"] for t in ts);miny=min(t["offy"] for t in ts)
    maxx=max(t["offx"]+t["w"] for t in ts);maxz=max(t["offz"]+t["l"] for t in ts);maxy=max(t["offy"]+t["h"] for t in ts)
    w,h,l=maxx-minx,maxy-miny,maxz-minz
    if max(w,h,l)>32767:raise ValueError("merged dimensions exceed legacy schematic limit")
    vol=w*h*l
    if vol>300_000_000:raise ValueError("merged volume too large: "+str(vol))
    ids=bytearray(vol);meta=bytearray(vol);tes=[];overlaps=[];conflicts=[]
    ordered=sorted(ts,key=lambda t:(t["offz"],t["offx"],t["name"]))
    for i,a in enumerate(ordered):
        ax,az=a["offx"],a["offz"]
        for b in ordered[:i]:
            if max(ax,b["offx"])<min(ax+a["w"],b["offx"]+b["w"]) and max(az,b["offz"])<min(az+a["l"],b["offz"]+b["l"]):
                overlaps.append(a["name"]+" overlaps "+b["name"])
        for y in range(a["h"]):
            dy=a["offy"]-miny+y
            for z in range(a["l"]):
                dz=a["offz"]-minz+z;src=(y*a["l"]+z)*a["w"];dst=(dy*l+dz)*w+(ax-minx)
                for x in range(a["w"]):
                    bid=a["blocks"][src+x]
                    if not bid:continue
                    k=dst+x
                    if ids[k] and (ids[k]!=bid or meta[k]!=a["meta"][src+x]):
                        if len(conflicts)<50:conflicts.append({"tile":a["name"],"old":ids[k],"new":bid,"index":k})
                    elif not ids[k]:ids[k]=bid;meta[k]=a["meta"][src+x]
        for te in a["tes"]:
            item=dict(te)
            for key,delta in (("x",ax-minx),("y",a["offy"]-miny),("z",az-minz)):
                if key in item:item[key]=(item[key][0],int(item[key][1])+delta)
            tes.append(item)
    output=OUT/("combined_"+label+".schematic")
    write_schem(output,w,h,l,ids,meta,tes)
    count=Counter(ids);nonair=vol-count.get(0,0)
    xs=sorted(set(t["offx"] for t in ts));zs=sorted(set(t["offz"] for t in ts));gaps=[]
    if xs and zs and all((x-minx)%128==0 for x in xs) and all((z-minz)%128==0 for z in zs):
        present={(t["offx"],t["offz"]) for t in ts}
        gaps=[{"x":x-minx,"z":z-minz} for z in range(minz,maxz,128) for x in range(minx,maxx,128) if (x,z) not in present]
    return {"label":label,"w":w,"h":h,"l":l,"volume":vol,"nonair":nonair,"air":vol-nonair,
            "counts":{NAMES.get(i,"unknown_"+str(i)):n for i,n in sorted(count.items()) if i},
            "tile_entities":len(tes),"overlaps":overlaps,"conflicts":conflicts,"potential_gaps":gaps,
            "tiles":[{"name":t["name"],"offset":[t["offx"]-minx,t["offy"]-miny,t["offz"]-minz],
                       "size":[t["w"],t["h"],t["l"]],"nonair":t["nonair"],"tile_entities":len(t["tes"]),
                       "entities":len(t["ents"]),"tile_entity_issues":t["issues"],"unknown_block_ids":t["unknown"]} for t in ordered],
            "_ids":ids}

def colour(i):
    fixed={1:(125,125,125),2:(85,155,65),3:(125,85,50),4:(105,105,105),5:(155,115,70),7:(40,40,45),8:(45,85,220),9:(55,105,235),10:(245,85,15),11:(250,105,20),12:(220,205,135),13:(135,125,115),14:(220,180,55),15:(205,155,125),16:(65,65,65),17:(115,85,50),20:(180,220,225),21:(45,65,190),24:(200,175,125),41:(240,195,45),42:(205,205,210),49:(35,25,55),50:(255,220,90),54:(145,90,45),56:(70,210,235),57:(60,220,230),73:(190,65,55),89:(235,215,120),98:(120,120,125),112:(100,45,45),121:(210,205,135),129:(55,205,105),130:(70,35,125),138:(120,220,220),154:(105,80,55),155:(220,220,225),159:(180,105,80),168:(70,145,155),169:(145,225,210),172:(175,145,120),173:(45,45,45),174:(180,220,240),179:(205,120,65),201:(165,135,195),206:(220,215,195),213:(190,60,35),216:(220,210,170)}
    return fixed.get(i,((i*73+71)%180+50,(i*47+113)%180+50,(i*97+37)%180+50))

def previews(g,label):
    ids=g["_ids"];w,h,l=g["w"],g["h"],g["l"]
    top=bytearray(w*l);height=[-1]*(w*l)
    for y in range(h-1,-1,-1):
        base=y*l*w
        for z in range(l):
            row=base+z*w;col=z*w
            for x in range(w):
                k=col+x
                if height[k]<0 and ids[row+x]:height[k]=y;top[k]=ids[row+x]
    scale=max(1,math.ceil(max(w,l)/1200));tw=math.ceil(w/scale);th=math.ceil(l/scale)
    im=Image.new("RGB",(tw,th),(16,19,26));p=im.load()
    for z in range(th):
        for x in range(tw):
            bid=top[min(l-1,z*scale)*w+min(w-1,x*scale)]
            p[x,z]=colour(bid) if bid else (16,19,26)
    im.save(OUT/(label+"_topdown.png"))
    # Isometric relief, sampled to at most 150 columns per axis.
    step=max(1,math.ceil(max(w,l)/150));sw=math.ceil(w/step);sl=math.ceil(l/step);cell=5;elev=.18
    ymax=max(height,default=0);cw=(sw+sl)*cell+80;ch=(sw+sl)*(cell//2+1)+int(max(0,ymax)*elev)+100
    iso=Image.new("RGB",(cw,ch),(20,25,36));d=ImageDraw.Draw(iso);ox=cw//2;oy=30+int(max(0,ymax)*elev)
    for s in range(sw+sl):
        for sx in range(max(0,s-sl+1),min(sw-1,s)+1):
            sz=s-sx
            if not 0<=sz<sl:continue
            x=min(w-1,sx*step);z=min(l-1,sz*step);k=z*w+x;bid=top[k];yy=height[k]
            if not bid:continue
            cx=ox+(sx-sz)*cell;cy=oy+(sx+sz)*(cell//2+1)-int(yy*elev);rgb=colour(bid)
            d.polygon([(cx,cy-cell),(cx+cell,cy),(cx,cy+cell),(cx-cell,cy)],fill=rgb,outline=(25,28,35))
            dark=tuple(int(v*.62) for v in rgb)
            d.polygon([(cx,cy+cell),(cx+cell,cy),(cx+cell,cy+2),(cx,cy+cell+2)],fill=dark)
    iso.save(OUT/(label+"_isometric.png"))

def main():
    files=sorted(HERE.glob("*.schematic"))
    groups={"hub":[p for p in files if p.name.lower().startswith("hub")],
            "island":[p for p in files if p.name.lower().startswith("island")]}
    report={"scanner_version":"0.1.1","files_found":[p.name for p in files],"valid_files":[],"errors":[]}
    parsed={}
    for p in files:
        try:
            t=parse(p);parsed[p.name]=t
            report["valid_files"].append({"name":p.name,"dimensions":[t["w"],t["h"],t["l"]],
                "volume":t["volume"],"non_air":t["nonair"],"offset":[t["offx"],t["offy"],t["offz"]],
                "tile_entities":len(t["tes"]),"entities":len(t["ents"]),"tile_entity_issues":t["issues"],
                "unknown_block_ids":t["unknown"]})
        except Exception as e:report["errors"].append({"file":p.name,"error":str(e)})
    for label,paths in groups.items():
        ts=[parsed[p.name] for p in paths if p.name in parsed]
        if not ts:continue
        try:
            g=merge(ts,label);previews(g,label);g.pop("_ids")
            report[label]=g
        except Exception as e:report["errors"].append({"group":label,"error":str(e)})
    report["file_count"]=len(files);report["invalid_count"]=len(files)-len(parsed)
    (OUT/"report.json").write_text(json.dumps(report,indent=2),encoding="utf-8")
    lines=["# Schematic review","", "Files: %d; valid: %d; invalid: %d"%(len(files),len(parsed),len(files)-len(parsed)),""]
    for label in groups:
        if label not in report:continue
        g=report[label]
        lines += ["## "+label.title(),"","- Combined dimensions: %d × %d × %d"%(g["w"],g["h"],g["l"]),
          "- Non-air blocks: %s"%format(g["nonair"],","),"- Tile entities: %d"%g["tile_entities"],
          "- Overlapping tile bounds: %d"%len(g["overlaps"]),"- Block conflicts: %d"%len(g["conflicts"]),
          "- Potential absent tile origins: %d"%len(g["potential_gaps"]),
          "- Preview images: "+label+"_topdown.png and "+label+"_isometric.png","",
          "| File | Offset X/Z | Dimensions W×H×L | Non-air | Tile entities |","|---|---:|---:|---:|---:|"]
        for t in g["tiles"]:
            lines.append("| %s | %s / %s | %s × %s × %s | %s | %s |"%(t["name"],t["offset"][0],t["offset"][2],*t["size"],format(t["nonair"],","),t["tile_entities"]))
        if g["potential_gaps"]:lines += ["","Potentially absent tile origins (not proof of scan failure; empty tiles are omitted):",", ".join("(%s,%s)"%(x["x"],x["z"]) for x in g["potential_gaps"])]
        if g["overlaps"]:lines += ["","Overlaps:"]+["- "+x for x in g["overlaps"]]
        if g["conflicts"]:lines += ["","Conflict samples:"]+["- "+str(x) for x in g["conflicts"]]
        issues=[t["name"]+": "+x for t in g["tiles"] for x in t["tile_entity_issues"]]
        if issues:lines += ["","Tile-entity issues:"]+["- "+x for x in issues]
        lines.append("")
    if report["errors"]:lines += ["## Errors",""]+["- %s: %s"%(x.get("file",x.get("group","unknown")),x["error"]) for x in report["errors"]]
    (OUT/"report.md").write_text("\n".join(lines)+"\n",encoding="utf-8")
    print("\n".join(lines))
    if report["invalid_count"] or report["errors"]:raise SystemExit(1)

if __name__=="__main__":main()
