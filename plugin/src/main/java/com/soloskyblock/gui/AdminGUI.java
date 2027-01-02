package com.soloskyblock.gui;

import com.soloskyblock.util.NoAi;


import com.soloskyblock.item.Rarity;
import com.soloskyblock.item.SkyblockItem;
import com.soloskyblock.island.IslandData;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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
import org.bukkit.scheduler.BukkitTask;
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
    private final Set<UUID> awaitingCustomCoinAmount =
            Collections.newSetFromMap(new ConcurrentHashMap<UUID, Boolean>());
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
        inv.setItem(18,new ItemBuilder(Material.CHEST,1).name("&bAll Item Browser")
                .lore("&7Browse every available item","&7in organized categories.","","&eClick to browse.").build());
        inv.setItem(20,new ItemBuilder(Material.GOLD_INGOT,1).name("&6Give Coins")
                .lore("&7Add coins to your Purse for testing","&7shops, selling, and the Bank.","","&eClick to open.").build());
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
        else if(slot==18)openItemBrowserCategories(player);
        else if(slot==20)openCoinMenu(player);
        else if(slot==22){player.sendMessage(ColorUtil.color("&aRemoved &e"+removeDummies()+" &adummy/dummies."));openMain(player);}
        else if(slot==26)player.closeInventory();
    }

    private void openItemBrowserCategories(Player player){
        BrowserHolder holder=new BrowserHolder(true,null,0);
        Inventory inv=Bukkit.createInventory(holder,27,ColorUtil.color("&8Admin Item Browser"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(15);
        for(int i=0;i<27;i++)inv.setItem(i,bg);
        inv.setItem(10,new ItemBuilder(Material.GRASS,1).name("&aBuilding Blocks").lore("&7All placeable block materials.","","&eClick to browse.").build());
        inv.setItem(12,new ItemBuilder(Material.APPLE,1).name("&cFood").lore("&7Food and edible items.","","&eClick to browse.").build());
        inv.setItem(14,new ItemBuilder(Material.DIAMOND_SWORD,1).name("&cTools & Combat").lore("&7Weapons, tools, and equipment.","","&eClick to browse.").build());
        inv.setItem(16,new ItemBuilder(Material.BREWING_STAND_ITEM,1).name("&5Brewing").lore("&7Potions and brewing ingredients.","","&eClick to browse.").build());
        inv.setItem(22,new ItemBuilder(Material.IRON_INGOT,1).name("&eMaterials & Miscellaneous").lore("&7Other materials and utility items.","","&eClick to browse.").build());
        inv.setItem(26,new ItemBuilder(Material.ARROW,1).name("&aBack to Admin Menu").build());
        player.openInventory(inv);
    }

    private void openItemBrowserPage(Player player,String category,int page){
        List<Material> materials=new ArrayList<Material>(); // custom items only
        List<SkyblockItem> customItems=getCustomItemsForCategory(category);
        int totalItems=materials.size()+customItems.size();
        int pageCount=Math.max(1,(totalItems+44)/45);
        int actualPage=Math.max(0,Math.min(page,pageCount-1));
        BrowserHolder holder=new BrowserHolder(false,category,actualPage);
        Inventory inv=Bukkit.createInventory(holder,54,ColorUtil.color("&8Items: "+categoryLabel(category)));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(7);
        for(int i=0;i<54;i++)inv.setItem(i,bg);
        int first=actualPage*45;
        int last=Math.min(totalItems,first+45);
        for(int index=first;index<last;index++){
            int slot=index-first;
            if(index<materials.size()){
                Material material=materials.get(index);
                inv.setItem(slot,new ItemBuilder(material,1).name("&f"+formatMaterialName(material))
                        .lore("&7Rarity: &fCOMMON","","&eLeft-click: &fGet 1","&eRight-click: &fGet 64").build());
                holder.getMaterialSlots().put(slot,material);
            }else{
                SkyblockItem definition=customItems.get(index-materials.size());
                inv.setItem(slot,definition.build(1));
                holder.getCustomItemSlots().put(slot,definition.getId());
            }
        }
        inv.setItem(45,new ItemBuilder(Material.BOOK,1).name("&aCategories").lore("&7Return to item categories.").build());
        inv.setItem(48,new ItemBuilder(Material.ARROW,1).name("&ePrevious Page").build());
        inv.setItem(50,new ItemBuilder(Material.PAPER,1).name("&ePage "+(actualPage+1)+" / "+pageCount).lore("&7"+totalItems+" item types in this category.").build());
        inv.setItem(52,new ItemBuilder(Material.ARROW,1).name("&eNext Page").build());
        inv.setItem(53,new ItemBuilder(Material.BARRIER,1).name("&cClose").build());
        player.openInventory(inv);
    }

    private void handleBrowser(Player player,BrowserHolder holder,int slot,boolean rightClick){
        if(holder.isCategories()){
            if(slot==26){openMain(player);return;}
            if(slot==10)openItemBrowserPage(player,"BLOCKS",0);
            else if(slot==12)openItemBrowserPage(player,"FOOD",0);
            else if(slot==14)openItemBrowserPage(player,"TOOLS",0);
            else if(slot==16)openItemBrowserPage(player,"BREWING",0);
            else if(slot==22)openItemBrowserPage(player,"MATERIALS",0);
            return;
        }
        if(slot==45){openItemBrowserCategories(player);return;}
        if(slot==48){openItemBrowserPage(player,holder.getCategory(),holder.getPage()-1);return;}
        if(slot==52){openItemBrowserPage(player,holder.getCategory(),holder.getPage()+1);return;}
        if(slot==53){player.closeInventory();return;}
        String customId=holder.getCustomItemSlots().get(slot);
        if(customId!=null){
            int amount=rightClick?64:1;
            SkyblockItem definition=plugin.getItemRegistry().getDefinition(customId);
            if(definition==null){
                player.sendMessage(ColorUtil.color("&cThat custom item is no longer registered."));
            }else{
                giveCustomItem(player,customId,amount);
                player.sendMessage(ColorUtil.color("&aGave &e"+amount+"x &f"+definition.getDisplayName()
                        +"&a. Rarity: "+definition.getRarity().getColorCode()+definition.getRarity().name()));
            }
            openItemBrowserPage(player,holder.getCategory(),holder.getPage());
            return;
        }
        Material material=holder.getMaterialSlots().get(slot);
        if(material!=null){
            int amount=rightClick?64:1;
            giveVanillaItem(player,material,amount);
            player.sendMessage(ColorUtil.color("&aGave &e"+amount+"x &f"+formatMaterialName(material)+"&a. Rarity: &fCOMMON"));
            openItemBrowserPage(player,holder.getCategory(),holder.getPage());
        }
    }

    private List<Material> getMaterialsForCategory(String category){
        List<Material> result=new ArrayList<Material>();
        for(Material material:Material.values()){
            if(!isSelectableMaterial(material))continue;
            if(category.equals(categoryFor(material)))result.add(material);
        }
        return result;
    }

    private List<SkyblockItem> getCustomItemsForCategory(String category){
        List<SkyblockItem> result=new ArrayList<SkyblockItem>();
        for(SkyblockItem item:plugin.getItemRegistry().getAllDefinitions()){
            if(category.equals(categoryFor(item)))result.add(item);
        }
        return result;
    }

    private String categoryFor(SkyblockItem item){
        String itemCategory=item.getCategory();
        if("SWORD".equalsIgnoreCase(itemCategory)||"PICKAXE".equalsIgnoreCase(itemCategory)
                ||"AXE".equalsIgnoreCase(itemCategory)||"HOE".equalsIgnoreCase(itemCategory)
                ||"SPADE".equalsIgnoreCase(itemCategory)||"HELMET".equalsIgnoreCase(itemCategory)
                ||"CHESTPLATE".equalsIgnoreCase(itemCategory)||"LEGGINGS".equalsIgnoreCase(itemCategory)
                ||"BOOTS".equalsIgnoreCase(itemCategory)||"BOW".equalsIgnoreCase(itemCategory)){
            return "TOOLS";
        }
        return categoryFor(item.getMaterial());
    }

    private void giveCustomItem(Player player,String id,int amount){
        SkyblockItem definition=plugin.getItemRegistry().getDefinition(id);
        if(definition==null)return;
        int remaining=amount;
        int maxStack=Math.max(1,definition.getMaterial().getMaxStackSize());
        while(remaining>0){
            int count=Math.min(remaining,maxStack);
            ItemStack stack=plugin.getItemRegistry().createItem(id,count);
            if(stack==null)return;
            Map<Integer,ItemStack> overflow=player.getInventory().addItem(stack);
            for(ItemStack extra:overflow.values())player.getWorld().dropItemNaturally(player.getLocation(),extra);
            remaining-=count;
        }
    }

    private boolean isSelectableMaterial(Material material){
        if(material==Material.AIR||material.getMaxStackSize()<=0)return false;
        String name=material.name();
        return !name.equals("WATER")&&!name.equals("STATIONARY_WATER")
                &&!name.equals("LAVA")&&!name.equals("STATIONARY_LAVA")
                &&!name.equals("FIRE")&&!name.equals("PORTAL")
                &&!name.equals("ENDER_PORTAL")&&!name.equals("ENDER_PORTAL_FRAME")
                &&!name.equals("PISTON_EXTENSION")&&!name.equals("PISTON_MOVING_PIECE")
                &&!name.equals("REDSTONE_WIRE")&&!name.equals("CROPS")
                &&!name.equals("SUGAR_CANE_BLOCK")&&!name.equals("CARROT")
                &&!name.equals("POTATO");
    }

    private String categoryFor(Material material){
        String name=material.name();
        if(name.contains("POTION")||name.contains("BOTTLE")||name.contains("BREWING")
                ||name.equals("BLAZE_POWDER")||name.equals("BLAZE_ROD")
                ||name.equals("GHAST_TEAR")||name.equals("SPIDER_EYE")
                ||name.equals("FERMENTED_SPIDER_EYE")||name.equals("SUGAR")
                ||name.equals("GLOWSTONE_DUST")||name.equals("GUNPOWDER")
                ||name.equals("REDSTONE")||name.equals("NETHER_STALK"))return "BREWING";
        if(material.isEdible())return "FOOD";
        if(material.isBlock())return "BLOCKS";
        if(name.endsWith("SWORD")||name.endsWith("PICKAXE")||name.endsWith("AXE")
                ||name.endsWith("HOE")||name.endsWith("SPADE")||name.endsWith("BOW")
                ||name.endsWith("ARROW")||name.equals("FISHING_ROD")||name.equals("SHEARS")
                ||name.equals("FLINT_AND_STEEL")||name.equals("CARROT_STICK")
                ||name.equals("SADDLE")||name.equals("LEASH")||name.equals("NAME_TAG")
                ||name.equals("SHIELD"))return "TOOLS";
        return "MATERIALS";
    }

    private String categoryLabel(String category){
        if("BLOCKS".equals(category))return "Building Blocks";
        if("FOOD".equals(category))return "Food";
        if("TOOLS".equals(category))return "Tools & Combat";
        if("BREWING".equals(category))return "Brewing";
        return "Materials";
    }

    private String formatMaterialName(Material material){
        String[] parts=material.name().toLowerCase(Locale.US).split("_");
        StringBuilder name=new StringBuilder();
        for(String part:parts){
            if(name.length()>0)name.append(' ');
            if(part.length()>0)name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return name.toString();
    }

    private void giveVanillaItem(Player player,Material material,int amount){
        int remaining=amount;
        int maxStack=Math.max(1,material.getMaxStackSize());
        try{
            while(remaining>0){
                int count=Math.min(remaining,maxStack);
                ItemStack stack=Rarity.applyDefaultCommon(new ItemStack(material,count));
                Map<Integer,ItemStack> overflow=player.getInventory().addItem(stack);
                for(ItemStack extra:overflow.values())player.getWorld().dropItemNaturally(player.getLocation(),extra);
                remaining-=count;
            }
        }catch(IllegalArgumentException ex){
            player.sendMessage(ColorUtil.color("&cThat material cannot be obtained as an item."));
        }
    }

    private void openCoinMenu(Player player){
        CoinHolder holder=new CoinHolder();
        Inventory inv=Bukkit.createInventory(holder,27,ColorUtil.color("&8Admin Coin Tools"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(15);
        for(int i=0;i<27;i++)inv.setItem(i,bg);
        inv.setItem(10,new ItemBuilder(Material.GOLD_NUGGET,1).name("&e+1,000 Coins").lore("&7Add 1,000 coins to your Purse.","","&eClick to give.").build());
        inv.setItem(12,new ItemBuilder(Material.GOLD_INGOT,1).name("&6+10,000 Coins").lore("&7Add 10,000 coins to your Purse.","","&eClick to give.").build());
        inv.setItem(14,new ItemBuilder(Material.GOLD_BLOCK,1).name("&6+100,000 Coins").lore("&7Add 100,000 coins to your Purse.","","&eClick to give.").build());
        inv.setItem(16,new ItemBuilder(Material.EMERALD,1).name("&a+1,000,000 Coins").lore("&7Add 1,000,000 coins to your Purse.","","&eClick to give.").build());
        inv.setItem(22,new ItemBuilder(Material.PAPER,1).name("&bCustom Amount").lore("&7Enter any positive amount in chat.","&7Suffixes K, M, and B are supported.","","&eClick, then type the amount.").build());
        inv.setItem(26,new ItemBuilder(Material.ARROW,1).name("&aBack to Admin Menu").build());
        player.openInventory(inv);
    }

    private void handleCoinMenu(Player player,int slot){
        if(slot==10){giveCoins(player,1000.0);openCoinMenu(player);}
        else if(slot==12){giveCoins(player,10000.0);openCoinMenu(player);}
        else if(slot==14){giveCoins(player,100000.0);openCoinMenu(player);}
        else if(slot==16){giveCoins(player,1000000.0);openCoinMenu(player);}
        else if(slot==22){
            awaitingCustomCoinAmount.add(player.getUniqueId());
            player.closeInventory();
            player.sendMessage(ColorUtil.color("&eEnter amount (&7examples: 2500, 10k, 2.5m&e). Type &ccancel &eto stop."));
        }else if(slot==26)openMain(player);
    }

    private void giveCoins(Player player,double amount){
        if(!Double.isFinite(amount)||amount<=0.0)return;
        IslandData island=plugin.getIslandManager().getOrCreateIsland(player);
        double current=island.getCoins();
        if(!Double.isFinite(current)||current<0.0||!Double.isFinite(current+amount)){
            player.sendMessage(ColorUtil.color("&cThat amount cannot be added safely to your Purse."));
            return;
        }
        island.setCoins(current+amount);
        plugin.getIslandManager().save();
        player.sendMessage(ColorUtil.color("&aAdded &6"+ColorUtil.formatCoins(amount)+" coins &ato your Purse."));
    }

    private double parseCoinAmount(String raw){
        if(raw==null)return Double.NaN;
        String value=raw.trim().toLowerCase(Locale.US).replace(",","");
        if(value.isEmpty())return Double.NaN;
        double multiplier=1.0;
        char last=value.charAt(value.length()-1);
        if(last=='k'||last=='m'||last=='b'){
            multiplier=last=='k'?1000.0:(last=='m'?1000000.0:1000000000.0);
            value=value.substring(0,value.length()-1);
        }
        try{return Double.parseDouble(value)*multiplier;}
        catch(NumberFormatException ignored){return Double.NaN;}
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onCustomCoinChat(final AsyncPlayerChatEvent event){
        final Player player=event.getPlayer();
        if(!awaitingCustomCoinAmount.remove(player.getUniqueId()))return;
        event.setCancelled(true);
        final String raw=event.getMessage();
        Bukkit.getScheduler().runTask(plugin,new Runnable(){@Override public void run(){
            if(!player.isOnline())return;
            if("cancel".equalsIgnoreCase(raw.trim())){
                player.sendMessage(ColorUtil.color("&eCustom coin entry cancelled."));
                return;
            }
            double amount=parseCoinAmount(raw);
            if(!Double.isFinite(amount)||amount<=0.0){
                player.sendMessage(ColorUtil.color("&cInvalid amount. Reopen Admin > Give Coins and try again."));
                return;
            }
            giveCoins(player,amount);
        }});
    }

    @EventHandler
    public void onAdminQuit(PlayerQuitEvent event){awaitingCustomCoinAmount.remove(event.getPlayer().getUniqueId());}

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
        ItemStack item=Rarity.applyDefaultCommon(builder.glow(true).unbreakable(true).build());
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
        Zombie dummy=(Zombie)entity;dummy.setBaby(false);dummy.setVillager(false);dummy.setCustomName(dummyName(DUMMY_HEALTH));dummy.setCustomNameVisible(true);
        dummy.setRemoveWhenFarAway(false);dummy.setCanPickupItems(false);dummy.setMaxHealth(DUMMY_HEALTH);dummy.setHealth(DUMMY_HEALTH);
        dummy.addPotionEffect(new PotionEffect(PotionEffectType.SLOW,Integer.MAX_VALUE,255),true);
        dummy.addPotionEffect(new PotionEffect(PotionEffectType.JUMP,Integer.MAX_VALUE,200),true);
        dummy.setMetadata(DUMMY_META,new org.bukkit.metadata.FixedMetadataValue(plugin,true));
        NoAi.freeze(dummy);
        final Zombie protectedDummy=dummy;
        final BukkitTask[] velocityTask=new BukkitTask[1];
        velocityTask[0]=Bukkit.getScheduler().runTaskTimer(plugin,new Runnable(){@Override public void run(){
            if(!protectedDummy.isValid()||protectedDummy.isDead()){
                if(velocityTask[0]!=null)velocityTask[0].cancel();
                return;
            }
            protectedDummy.setVelocity(new Vector(0.0,0.0,0.0));
            protectedDummy.setFallDistance(0.0f);
        }},1L,1L);
        return true;
    }

    private String dummyName(double hp){return ColorUtil.color("&cDamage Dummy &7["+(int)Math.ceil(hp)+" HP]");}
    private int removeDummies(){
        int removed=0;
        for(org.bukkit.World world:Bukkit.getWorlds())for(Entity entity:new ArrayList<Entity>(world.getEntities()))
            if(isDummy(entity)){entity.remove();removed++;}
        return removed;
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onGuiClick(InventoryClickEvent event){
        InventoryHolder holder=event.getInventory().getHolder();
        if(!(holder instanceof AdminHolder)&&!(holder instanceof StatEditorHolder)
                &&!(holder instanceof BrowserHolder)&&!(holder instanceof CoinHolder))return;
        event.setCancelled(true);if(!(event.getWhoClicked() instanceof Player))return;
        Player player=(Player)event.getWhoClicked();
        if(!player.hasPermission("soloskyblock.admin")){player.closeInventory();player.sendMessage(ColorUtil.color("&cAdmin permission required."));return;}
        int slot=event.getRawSlot();if(slot<0||slot>=event.getInventory().getSize())return;
        if(holder instanceof AdminHolder)handleMain(player,slot);
        else if(holder instanceof StatEditorHolder)handleStats(player,(StatEditorHolder)holder,slot,event.getClick()==org.bukkit.event.inventory.ClickType.RIGHT,event.isShiftClick());
        else if(holder instanceof BrowserHolder)handleBrowser(player,(BrowserHolder)holder,slot,
                event.getClick()==org.bukkit.event.inventory.ClickType.RIGHT||event.getClick()==org.bukkit.event.inventory.ClickType.SHIFT_RIGHT);
        else if(holder instanceof CoinHolder)handleCoinMenu(player,slot);
    }

    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void onGuiDrag(InventoryDragEvent event){
        InventoryHolder holder=event.getInventory().getHolder();
        if(holder instanceof AdminHolder||holder instanceof StatEditorHolder
                ||holder instanceof BrowserHolder||holder instanceof CoinHolder)event.setCancelled(true);
    }

    /** The name also counts, because metadata is lost when the server restarts. */
    private boolean isDummy(Entity entity){
        if(entity.hasMetadata(DUMMY_META))return true;
        if(!(entity instanceof Zombie)||((Zombie)entity).getCustomName()==null)return false;
        return org.bukkit.ChatColor.stripColor(((Zombie)entity).getCustomName()).startsWith("Damage Dummy");
    }

    /** Puts a dummy back into a clean state, including ones saved before a restart. */
    private void prepareDummy(Zombie dummy){
        dummy.setMetadata(DUMMY_META,new org.bukkit.metadata.FixedMetadataValue(plugin,true));
        dummy.setBaby(false);
        dummy.setVillager(false);
        dummy.setFireTicks(0);
        NoAi.freeze(dummy);
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onDummyCombust(org.bukkit.event.entity.EntityCombustEvent event){
        if(isDummy(event.getEntity()))event.setCancelled(true);       // sunlight, lava, fire aspect
    }

    @EventHandler
    public void onDummyChunkLoad(org.bukkit.event.world.ChunkLoadEvent event){
        for(Entity entity:event.getChunk().getEntities())if(isDummy(entity))prepareDummy((Zombie)entity);
    }

    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void onDummyDamage(EntityDamageEvent event){
        if(!isDummy(event.getEntity()))return;
        final Zombie dummy=(Zombie)event.getEntity();
        prepareDummy(dummy);
        EntityDamageEvent.DamageCause cause=event.getCause();
        if(cause==EntityDamageEvent.DamageCause.FIRE||cause==EntityDamageEvent.DamageCause.FIRE_TICK
                ||cause==EntityDamageEvent.DamageCause.LAVA){event.setCancelled(true);return;}
        dummy.setHealth(dummy.getMaxHealth());                       // full before the hit
        if(event.getDamage()>1000.0){                                // never a one-shot
            com.soloskyblock.combat.Combat.rememberUncapped(event,event.getFinalDamage());
            event.setDamage(1000.0);
        }
        Bukkit.getScheduler().runTask(plugin,new Runnable(){@Override public void run(){
            if(dummy.isValid()&&!dummy.isDead()){
                dummy.setHealth(dummy.getMaxHealth());               // and full after it
                dummy.setFireTicks(0);
                dummy.setCustomName(dummyName(dummy.getMaxHealth()));
            }
        }});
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
    private static class BrowserHolder implements InventoryHolder{
        private final boolean categories;
        private final String category;
        private final int page;
        private final Map<Integer,Material> materialSlots=new HashMap<Integer,Material>();
        private final Map<Integer,String> customItemSlots=new HashMap<Integer,String>();
        private Inventory inventory;
        private BrowserHolder(boolean categories,String category,int page){this.categories=categories;this.category=category;this.page=page;}
        private boolean isCategories(){return categories;}
        private String getCategory(){return category;}
        private int getPage(){return page;}
        private Map<Integer,Material> getMaterialSlots(){return materialSlots;}
        private Map<Integer,String> getCustomItemSlots(){return customItemSlots;}
        public void setInventory(Inventory inventory){this.inventory=inventory;}
        @Override public Inventory getInventory(){return inventory;}
    }
    private static class CoinHolder implements InventoryHolder{
        private Inventory inventory;
        public void setInventory(Inventory inventory){this.inventory=inventory;}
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
