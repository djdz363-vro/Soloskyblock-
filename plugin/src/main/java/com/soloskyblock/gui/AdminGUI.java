package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.item.StatType;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** Admin-only testing tools for damage, item stats, flight, and ability resources. */
public class AdminGUI implements Listener {
    private static final String DUMMY_META="soloskyblock_damage_dummy";
    private static final double DUMMY_HEALTH=2048.0;
    private static final int[] STAT_SLOTS={10,11,12,13,14,15,16,19};
    private static final Material[] ITEM_TYPES={Material.DIAMOND_HELMET,Material.DIAMOND_CHESTPLATE,Material.DIAMOND_LEGGINGS,Material.DIAMOND_BOOTS,Material.DIAMOND_SWORD};
    private final SoloSkyblockPlugin plugin;
    public AdminGUI(SoloSkyblockPlugin plugin){this.plugin=plugin;}
    public static void open(Player player){openMain(player);}

    private static void openMain(Player player){
        AdminHolder holder=new AdminHolder();
        Inventory inv=Bukkit.createInventory(holder,27,ColorUtil.color("&4SoloSkyblock Admin"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(15);for(int i=0;i<27;i++)inv.setItem(i,bg);
        boolean flightOn=player.isFlying()||(player.getGameMode()!=GameMode.CREATIVE&&player.getGameMode()!=GameMode.SPECTATOR&&player.getAllowFlight());
        inv.setItem(11,new ItemBuilder(Material.SKULL_ITEM,1,2).name("&cDamage Dummy")
                .lore("&7Spawn a stationary high-health target","&7to test weapon and ability damage","","&eClick to spawn.").build());
        inv.setItem(13,new ItemBuilder(Material.DIAMOND_HELMET,1).name("&dStat Item Studio")
                .lore("&7Create custom armor or a sword with","&7editable Skyblock stats.","&7Intelligence increases maximum Mana.","","&eClick to edit.").build());
        inv.setItem(15,new ItemBuilder(Material.FEATHER,1).name("&bAdmin Flight: "+(flightOn?"&aON":"&cOFF"))
                .lore("&7Toggle flight in Survival or Creative.","","&eClick to toggle.").build());
        inv.setItem(16,new ItemBuilder(Material.GOLDEN_APPLE,1).name("&aRefill Health & Mana")
                .lore("&7Restore health and refill mana","&7to your current maximum.","","&eClick to refill.").build());
        inv.setItem(22,new ItemBuilder(Material.BARRIER,1).name("&cRemove All Damage Dummies")
                .lore("&7Remove every dummy spawned by","&7this testing menu.","","&eClick to clean up.").build());
        inv.setItem(26,new ItemBuilder(Material.REDSTONE,1).name("&cClose").build());
        player.openInventory(inv);
    }

    private void openStatEditor(Player player,StatEditorHolder previous){
        StatEditorHolder holder=previous==null?new StatEditorHolder():previous.copy();
        Inventory inv=Bukkit.createInventory(holder,54,ColorUtil.color("&8Admin Stat Item Studio"));
        holder.setInventory(inv);ItemStack bg=ItemBuilder.glassPane(7);for(int i=0;i<54;i++)inv.setItem(i,bg);
        StatType[] types=StatType.values();
        for(int i=0;i<types.length&&i<STAT_SLOTS.length;i++){
            StatType type=types[i];String label=type==StatType.INTELLIGENCE?"Intelligence / Max Mana":type.getDisplayName();
            inv.setItem(STAT_SLOTS[i],new ItemBuilder(Material.PAPER,1).name("&e"+label+": &a"+holder.getStat(type))
                    .lore("&7Left click: &a+10","&7Right click: &c-10","&7Shift-click changes by &e100","","&8Negative values allowed.").build());
        }
        inv.setItem(4,new ItemBuilder(holder.getMaterial(),1).name("&dSelected: "+holder.getMaterial().name()).lore("&7Change item type below.").build());
        inv.setItem(31,new ItemBuilder(Material.EMERALD,1).name("&aCreate Stat Item").lore("&7Give yourself the configured item.","","&eClick to create.").glow(true).build());
        inv.setItem(40,new ItemBuilder(Material.CHEST,1).name("&eChange Item Type").lore("&7Current: &f"+holder.getMaterial().name(),"","&eClick to cycle.").build());
        inv.setItem(49,new ItemBuilder(Material.ARROW,1).name("&aBack").build());player.openInventory(inv);
    }

    private void handleMain(Player player,int slot){
        if(slot==11){if(spawnDummy(player))player.sendMessage(ColorUtil.color("&aDamage dummy spawned in front of you."));
            else player.sendMessage(ColorUtil.color("&cNo safe space was found to spawn the dummy."));openMain(player);}
        else if(slot==13)openStatEditor(player,null);
        else if(slot==15){
            if(player.isFlying()){player.setFlying(false);if(player.getGameMode()!=GameMode.CREATIVE&&player.getGameMode()!=GameMode.SPECTATOR)player.setAllowFlight(false);player.sendMessage(ColorUtil.color("&eAdmin flight disabled."));}
            else{player.setAllowFlight(true);player.setFlying(true);player.sendMessage(ColorUtil.color("&aAdmin flight enabled."));}openMain(player);
        }else if(slot==16){player.setHealth(player.getMaxHealth());plugin.getPlayerManager().refillMana(player);player.sendMessage(ColorUtil.color("&aHealth and mana restored."));openMain(player);}
        else if(slot==22){player.sendMessage(ColorUtil.color("&aRemoved &e"+removeDummies()+" &adummy/dummies."));openMain(player);}
        else if(slot==26)player.closeInventory();
    }

    private void handleStats(Player player,StatEditorHolder holder,int slot,boolean right,boolean shift){
        for(int i=0;i<STAT_SLOTS.length;i++)if(STAT_SLOTS[i]==slot){
            StatType type=StatType.values()[i];int step=shift?100:10;if(right)step=-step;
            holder.setStat(type,Math.max(-10000,Math.min(10000,holder.getStat(type)+step)));openStatEditor(player,holder);return;
        }
        if(slot==40){holder.nextMaterial();openStatEditor(player,holder);}
        else if(slot==31){giveStatItem(player,holder);player.sendMessage(ColorUtil.color("&aCreated custom test equipment. Equip it to apply its stats."));openStatEditor(player,holder);}
        else if(slot==49)openMain(player);
    }

    private void giveStatItem(Player player,StatEditorHolder holder){
        ItemBuilder builder=new ItemBuilder(holder.getMaterial(),1).name("&dAdmin Stat "+holder.getMaterial().name()).lore("&7Custom testing equipment.","");
        for(StatType type:StatType.values()){
            builder.lore("&7"+type.getDisplayName()+": &a"+holder.getStat(type));
            builder.tag("admin_stat_"+type.name().toLowerCase(Locale.US),String.valueOf(holder.getStat(type)));
        }
        ItemStack item=builder.glow(true).unbreakable(true).build();
        Map<Integer,ItemStack> overflow=player.getInventory().addItem(item);
        for(ItemStack extra:overflow.values())player.getWorld().dropItemNaturally(player.getLocation(),extra);
    }

    private boolean spawnDummy(Player player){
        Location base=player.getLocation().clone();Vector direction=base.getDirection().setY(0.0).normalize();
        if(direction.lengthSquared()<0.0001)direction=new Vector(0.0,0.0,1.0);
        Location spawn=base.add(direction.multiply(3.0));boolean safe=false;
        for(int rise=0;rise<=3;rise++){
            if(!spawn.getBlock().getType().isSolid()&&!spawn.getBlock().getRelative(0,1,0).getType().isSolid()){safe=true;break;}
            spawn.add(0.0,1.0,0.0);
        }
        if(!safe)return false;
        Entity entity=player.getWorld().spawnEntity(spawn,EntityType.ZOMBIE);
        if(!(entity instanceof Zombie)){entity.remove();return false;}
        Zombie dummy=(Zombie)entity;dummy.setBaby(false);dummy.setCustomName(dummyName(DUMMY_HEALTH));dummy.setCustomNameVisible(true);
        dummy.setRemoveWhenFarAway(false);dummy.setCanPickupItems(false);dummy.setMaxHealth(DUMMY_HEALTH);dummy.setHealth(DUMMY_HEALTH);
        dummy.addPotionEffect(new PotionEffect(PotionEffectType.SLOW,Integer.MAX_VALUE,255),true);
        dummy.addPotionEffect(new PotionEffect(PotionEffectType.JUMP,Integer.MAX_VALUE,200),true);
        dummy.setMetadata(DUMMY_META,new org.bukkit.metadata.FixedMetadataValue(plugin,true));return true;
    }

    private String dummyName(double hp){return ColorUtil.color("&cDamage Dummy &7["+(int)Math.ceil(hp)+" HP]");}
    private int removeDummies(){
        int removed=0;
        for(org.bukkit.World world:Bukkit.getWorlds())for(Entity entity:new ArrayList<Entity>(world.getEntities()))
            if(entity.hasMetadata(DUMMY_META)){entity.remove();removed++;}
        return removed;
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onGuiClick(InventoryClickEvent event){
        InventoryHolder holder=event.getInventory().getHolder();
        if(!(holder instanceof AdminHolder)&&!(holder instanceof StatEditorHolder))return;
        event.setCancelled(true);if(!(event.getWhoClicked() instanceof Player))return;
        Player player=(Player)event.getWhoClicked();
        if(!player.hasPermission("soloskyblock.admin")){player.closeInventory();player.sendMessage(ColorUtil.color("&cAdmin permission required."));return;}
        int slot=event.getRawSlot();if(slot<0||slot>=event.getInventory().getSize())return;
        if(holder instanceof AdminHolder)handleMain(player,slot);
        else handleStats(player,(StatEditorHolder)holder,slot,event.getClick()==org.bukkit.event.inventory.ClickType.RIGHT,event.isShiftClick());
    }

    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void onGuiDrag(InventoryDragEvent event){
        InventoryHolder holder=event.getInventory().getHolder();
        if(holder instanceof AdminHolder||holder instanceof StatEditorHolder)event.setCancelled(true);
    }

    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void onDummyDamage(EntityDamageEvent event){
        final Entity entity=event.getEntity();if(!entity.hasMetadata(DUMMY_META))return;
        Bukkit.getScheduler().runTaskLater(plugin,new Runnable(){@Override public void run(){
            if(entity.isValid()&&!entity.isDead()&&entity instanceof Zombie)entity.setCustomName(dummyName(((Zombie)entity).getHealth()));
        }},1L);
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onDummyTarget(EntityTargetEvent event){
        if((event.getTarget()!=null&&event.getTarget().hasMetadata(DUMMY_META))||event.getEntity().hasMetadata(DUMMY_META))event.setCancelled(true);
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onDummyDeath(EntityDeathEvent event){
        if(event.getEntity().hasMetadata(DUMMY_META)){event.getDrops().clear();event.setDroppedExp(0);}
    }

    private static class AdminHolder implements InventoryHolder{
        private Inventory inventory;public void setInventory(Inventory inventory){this.inventory=inventory;}
        @Override public Inventory getInventory(){return inventory;}
    }
    private static class StatEditorHolder implements InventoryHolder{
        private final EnumMap<StatType,Integer> stats=new EnumMap<StatType,Integer>(StatType.class);
        private int materialIndex;private Inventory inventory;
        private StatEditorHolder(){for(StatType type:StatType.values())stats.put(type,0);}
        private StatEditorHolder(StatEditorHolder other){stats.putAll(other.stats);materialIndex=other.materialIndex;}
        private StatEditorHolder copy(){return new StatEditorHolder(this);}
        private int getStat(StatType type){return stats.get(type);}
        private void setStat(StatType type,int value){stats.put(type,value);}
        private Material getMaterial(){return ITEM_TYPES[materialIndex];}
        private void nextMaterial(){materialIndex=(materialIndex+1)%ITEM_TYPES.length;}
        public void setInventory(Inventory inventory){this.inventory=inventory;}
        @Override public Inventory getInventory(){return inventory;}
    }
}
