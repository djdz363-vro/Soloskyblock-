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
        Inventory inv=Bukkit.createInventory(holder,45,ColorUtil.color("&8SkyBlock Admin"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(15),edge=ItemBuilder.glassPane(14);
        for(int i=0;i<45;i++)inv.setItem(i,i<9||i>=36?edge:bg);
        boolean flightOn=player.isFlying()||(player.getGameMode()!=GameMode.CREATIVE&&player.getGameMode()!=GameMode.SPECTATOR&&player.getAllowFlight());
        inv.setItem(4,new ItemBuilder(Material.COMMAND,1).name("&cAdmin Tools").lore("&7Testing tools for your server.").build());
        inv.setItem(11,new ItemBuilder(Material.CHEST,1).name("&aItem Browser").lore("&7Every custom SkyBlock item.","","&eClick to browse!").build());
        inv.setItem(13,new ItemBuilder(Material.DIAMOND_CHESTPLATE,1).name("&dItem Stat Studio").lore("&7Build gear with exact stats.","","&eClick to open!").build());
        inv.setItem(15,new ItemBuilder(Material.ARMOR_STAND,1).name("&cDamage Dummy").lore("&7Get a single-use dummy item.","","&eClick to receive!").build());
        inv.setItem(20,new ItemBuilder(Material.GOLD_INGOT,1).name("&6Give Coins").lore("&7Add coins to your Purse.","","&eClick to open!").build());
        inv.setItem(22,new ItemBuilder(Material.GOLDEN_APPLE,1).name("&aRefill Health & Mana").lore("","&eClick to refill!").build());
        inv.setItem(24,new ItemBuilder(Material.FEATHER,1).name("&bFlight: "+(flightOn?"&aON":"&cOFF")).lore("","&eClick to toggle!").build());
        inv.setItem(31,new ItemBuilder(Material.TNT,1).name("&cRemove All Dummies").lore("&7Removes every loaded dummy.","","&eClick to clean up!").build());
        inv.setItem(40,new ItemBuilder(Material.BARRIER,1).name("&cClose").build());
        player.openInventory(inv);
    }

    private void openStatEditor(Player player,StatEditorHolder previous){
        StatEditorHolder holder=previous==null?new StatEditorHolder():previous.copy();
        Inventory inv=Bukkit.createInventory(holder,54,ColorUtil.color("&8Admin Stat Item Studio"));
        holder.setInventory(inv);ItemStack bg=ItemBuilder.glassPane(7);for(int i=0;i<54;i++)inv.setItem(i,bg);
        StatType[] types=StatType.values();
        for(int i=0;i<types.length&&i<STAT_SLOTS.length;i++){
            StatType type=types[i];String label=type==StatType.INTELLIGENCE?"Intelligence / Max Mana":type.getDisplayName();
            inv.setItem(STAT_SLOTS[i],new ItemBuilder(Material.SIGN,1).name("&e"+label+": &a"+holder.getStat(type))
                    .lore("&7-10000 to 10000","","&eClick to type a number!").build());
        }
        inv.setItem(4,new ItemBuilder(holder.getMaterial(),1).name("&dSelected: "+holder.getMaterial().name()).lore("&7Change item type below.").build());
        inv.setItem(31,new ItemBuilder(Material.EMERALD,1).name("&aCreate Stat Item").lore("&7Give yourself the configured item.","","&eClick to create.").glow(true).build());
        inv.setItem(40,new ItemBuilder(Material.CHEST,1).name("&eChange Item Type").lore("&7Current: &f"+holder.getMaterial().name(),"","&eClick to cycle.").build());
        inv.setItem(49,new ItemBuilder(Material.ARROW,1).name("&aBack").build());player.openInventory(inv);
    }

    private void handleMain(Player player,int slot){
        if(slot==11)openItemBrowserCategories(player);
        else if(slot==13)openStatEditor(player,null);
        else if(slot==15){giveCustomItem(player,"damage_dummy",1);player.sendMessage(ColorUtil.color("&aYou received a Damage Dummy."));}
        else if(slot==20)openCoinMenu(player);
        else if(slot==22){player.setHealth(player.getMaxHealth());plugin.getPlayerManager().refillMana(player);player.sendMessage(ColorUtil.color("&aHealth and mana restored."));}
        else if(slot==24){
            if(player.isFlying()){player.setFlying(false);if(player.getGameMode()!=GameMode.CREATIVE&&player.getGameMode()!=GameMode.SPECTATOR)player.setAllowFlight(false);player.sendMessage(ColorUtil.color("&eAdmin flight disabled."));}
            else{player.setAllowFlight(true);player.setFlying(true);player.sendMessage(ColorUtil.color("&aAdmin flight enabled."));}openMain(player);
        }
        else if(slot==31){player.sendMessage(ColorUtil.color("&aRemoved &e"+removeDummies()+" &adummy/dummies."));}
        else if(slot==40)player.closeInventory();
    }

    private static final String[][] CATEGORIES={
            {"ALL","&aAll Items"},{"WEAPONS","&cWeapons"},{"ARMOR","&bArmor"},{"TOOLS","&eTools"},
            {"MATERIALS","&aMaterials"},{"MINIONS","&9Minions"},{"UPGRADES","&6Minion Upgrades"},{"UTILITY","&dUtility"}};
    private static final Material[] CATEGORY_ICONS={Material.NETHER_STAR,Material.DIAMOND_SWORD,Material.DIAMOND_CHESTPLATE,
            Material.DIAMOND_PICKAXE,Material.EMERALD,Material.COBBLESTONE,Material.HOPPER,Material.BLAZE_ROD};
    private static final int[] CATEGORY_SLOTS={13,20,21,22,23,24,30,32};
    private static final int[] PAGE_SLOTS={10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34,37,38,39,40,41,42,43};

    private void openItemBrowserCategories(Player player){
        BrowserHolder holder=new BrowserHolder(true,null,0);
        Inventory inv=Bukkit.createInventory(holder,45,ColorUtil.color("&8Item Browser"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(15);
        for(int i=0;i<45;i++)inv.setItem(i,bg);
        for(int i=0;i<CATEGORIES.length;i++){
            inv.setItem(CATEGORY_SLOTS[i],new ItemBuilder(CATEGORY_ICONS[i],1).name(CATEGORIES[i][1])
                    .lore("&7Items: &e"+browserItems(CATEGORIES[i][0]).size(),"","&eClick to browse!").build());
        }
        inv.setItem(40,new ItemBuilder(Material.ARROW,1).name("&aGo Back").build());
        player.openInventory(inv);
    }

    private List<ItemStack> browserItems(String category){
        List<SkyblockItem> definitions=new ArrayList<SkyblockItem>(plugin.getItemRegistry().getAllDefinitions());
        Collections.sort(definitions,new java.util.Comparator<SkyblockItem>(){@Override public int compare(SkyblockItem a,SkyblockItem b){
            int rarity=b.getRarity().compareTo(a.getRarity());
            return rarity!=0?rarity:a.getDisplayName().compareTo(b.getDisplayName());
        }});
        List<ItemStack> result=new ArrayList<ItemStack>();
        for(SkyblockItem item:definitions){
            if("ALL".equals(category)||category.equals(groupOf(item)))result.add(item.build(1));
        }
        if("ALL".equals(category)||"MINIONS".equals(category)){
            for(com.soloskyblock.minion.MinionType type:com.soloskyblock.minion.MinionType.values())
                for(int tier=1;tier<=11;tier++)result.add(plugin.getMinionManager().createMinionItem(type,tier));
        }
        return result;
    }

    private String groupOf(SkyblockItem item){
        String category=item.getCategory().toUpperCase(Locale.US),id=item.getId();
        if(category.equals("SWORD")||category.equals("BOW"))return "WEAPONS";
        if(category.equals("HELMET")||category.equals("CHESTPLATE")||category.equals("LEGGINGS")||category.equals("BOOTS"))return "ARMOR";
        if(category.equals("PICKAXE")||category.equals("AXE")||category.equals("HOE")||category.equals("SPADE")
                ||id.equals("grappling_hook")||id.equals("builders_wand"))return "TOOLS";
        if(category.startsWith("MINION"))return "UPGRADES";
        if(id.startsWith("enchanted_"))return "MATERIALS";
        return "UTILITY";
    }

    private String categoryLabel(String category){
        for(String[] entry:CATEGORIES)if(entry[0].equals(category))return ColorUtil.color(entry[1]);
        return category;
    }

    private void openItemBrowserPage(Player player,String category,int page){
        List<ItemStack> items=browserItems(category);
        int pageCount=Math.max(1,(items.size()+PAGE_SLOTS.length-1)/PAGE_SLOTS.length);
        int actualPage=Math.max(0,Math.min(page,pageCount-1));
        BrowserHolder holder=new BrowserHolder(false,category,actualPage);
        Inventory inv=Bukkit.createInventory(holder,54,ColorUtil.color("&8Items ("+(actualPage+1)+"/"+pageCount+")"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(15);
        for(int i=0;i<54;i++)inv.setItem(i,bg);
        inv.setItem(4,new ItemBuilder(Material.BOOK,1).name(categoryLabel(category))
                .lore("&7"+items.size()+" items","","&7Left click: get 1","&7Right click: get a stack").build());
        for(int i=0;i<PAGE_SLOTS.length&&actualPage*PAGE_SLOTS.length+i<items.size();i++){
            ItemStack item=items.get(actualPage*PAGE_SLOTS.length+i);
            inv.setItem(PAGE_SLOTS[i],item);
            holder.getEntries().put(PAGE_SLOTS[i],item);
        }
        if(actualPage>0)inv.setItem(45,new ItemBuilder(Material.ARROW,1).name("&ePrevious Page").build());
        inv.setItem(48,new ItemBuilder(Material.ARROW,1).name("&aCategories").build());
        inv.setItem(49,new ItemBuilder(Material.BARRIER,1).name("&cClose").build());
        if(actualPage<pageCount-1)inv.setItem(53,new ItemBuilder(Material.ARROW,1).name("&eNext Page").build());
        player.openInventory(inv);
    }

    private void handleBrowser(Player player,BrowserHolder holder,int slot,boolean rightClick){
        if(holder.isCategories()){
            if(slot==40){openMain(player);return;}
            for(int i=0;i<CATEGORY_SLOTS.length;i++)if(CATEGORY_SLOTS[i]==slot)openItemBrowserPage(player,CATEGORIES[i][0],0);
            return;
        }
        if(slot==45){openItemBrowserPage(player,holder.getCategory(),holder.getPage()-1);return;}
        if(slot==53){openItemBrowserPage(player,holder.getCategory(),holder.getPage()+1);return;}
        if(slot==48){openItemBrowserCategories(player);return;}
        if(slot==49){player.closeInventory();return;}
        ItemStack item=holder.getEntries().get(slot);
        if(item==null)return;
        ItemStack give=item.clone();
        give.setAmount(rightClick?Math.max(1,give.getMaxStackSize()):1);
        for(ItemStack extra:player.getInventory().addItem(give).values())player.getWorld().dropItemNaturally(player.getLocation(),extra);
        player.sendMessage(ColorUtil.color("&aYou received &f"+item.getItemMeta().getDisplayName()));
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

    private void handleStats(final Player player,final StatEditorHolder holder,int slot){
        for(int i=0;i<STAT_SLOTS.length;i++)if(STAT_SLOTS[i]==slot){
            final StatType type=StatType.values()[i];
            plugin.getSignInput().ask(player,type.getDisplayName(),new com.soloskyblock.util.SignInput.Callback(){
                @Override public void accept(String text){
                    double number=com.soloskyblock.util.SignInput.parseNumber(text);
                    if(Double.isNaN(number))player.sendMessage(ColorUtil.color("&cThat is not a number."));
                    else holder.setStat(type,(int)Math.max(-10000,Math.min(10000,number)));
                    openStatEditor(player,holder);
                }
            });
            return;
        }
        if(slot==40){holder.nextMaterial();openStatEditor(player,holder);}
        else if(slot==31){giveStatItem(player,holder);player.sendMessage(ColorUtil.color("&aCreated a Special item. Equip it to apply its stats."));openStatEditor(player,holder);}
        else if(slot==49)openMain(player);
    }

    private void giveStatItem(Player player,StatEditorHolder holder){
        String[] words=holder.getMaterial().name().toLowerCase(Locale.US).split("_");
        String title="";
        for(String word:words)title+=" "+Character.toUpperCase(word.charAt(0))+word.substring(1);
        String category=words[words.length-1].toUpperCase(Locale.US);
        ItemBuilder builder=new ItemBuilder(holder.getMaterial(),1).name(com.soloskyblock.item.Rarity.SPECIAL.getColorCode()+"Admin"+title);
        for(StatType type:StatType.values()){
            if(holder.getStat(type)!=0)builder.lore("&7"+type.getDisplayName()+": &a"+holder.getStat(type));
            builder.tag("admin_stat_"+type.name().toLowerCase(Locale.US),String.valueOf(holder.getStat(type)));
        }
        builder.lore("",com.soloskyblock.item.Rarity.SPECIAL.formatFooter(category));
        ItemStack item=builder.glow(true).unbreakable(true).build();
        for(ItemStack extra:player.getInventory().addItem(item).values())player.getWorld().dropItemNaturally(player.getLocation(),extra);
    }

    private boolean spawnDummy(Player player,Location spawn){
        boolean safe=false;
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
        return true;
    }

    private final Map<UUID,Long> lastPlaced=new HashMap<UUID,Long>();

    @EventHandler(priority=EventPriority.HIGH)
    public void onDummyItem(org.bukkit.event.player.PlayerInteractEvent event){
        org.bukkit.event.block.Action action=event.getAction();
        if(action!=org.bukkit.event.block.Action.RIGHT_CLICK_AIR&&action!=org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK)return;
        Player player=event.getPlayer();
        ItemStack hand=player.getItemInHand();
        if(!"damage_dummy".equals(com.soloskyblock.util.ItemTagUtil.getSkyblockId(hand)))return;
        event.setCancelled(true);
        if(!player.hasPermission("soloskyblock.admin")){player.sendMessage(ColorUtil.color("&cAdmin permission required."));return;}
        Long last=lastPlaced.get(player.getUniqueId());
        if(last!=null&&System.currentTimeMillis()-last<300L)return;
        lastPlaced.put(player.getUniqueId(),System.currentTimeMillis());
        Location spawn;
        if(action==org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK){
            spawn=event.getClickedBlock().getRelative(event.getBlockFace()).getLocation().add(0.5,0.0,0.5);
        }else{
            Vector direction=player.getLocation().getDirection().setY(0.0);
            if(direction.lengthSquared()<0.0001)direction=new Vector(0.0,0.0,1.0);
            spawn=player.getLocation().add(direction.normalize().multiply(3.0));
        }
        spawn.setYaw(player.getLocation().getYaw()+180.0f);
        if(!spawnDummy(player,spawn)){player.sendMessage(ColorUtil.color("&cThere is no room for a dummy there."));return;}
        if(hand.getAmount()<=1)player.setItemInHand(null);
        else{hand.setAmount(hand.getAmount()-1);player.setItemInHand(hand);}
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onDummyRightClick(org.bukkit.event.player.PlayerInteractEntityEvent event){
        if(!isDummy(event.getRightClicked()))return;
        event.setCancelled(true);
        Player player=event.getPlayer();
        if(!player.hasPermission("soloskyblock.admin"))return;
        DummyHolder holder=new DummyHolder(event.getRightClicked());
        Inventory inv=Bukkit.createInventory(holder,27,ColorUtil.color("&8Damage Dummy"));
        holder.inventory=inv;
        ItemStack bg=ItemBuilder.glassPane(15);
        for(int i=0;i<27;i++)inv.setItem(i,bg);
        inv.setItem(13,new ItemBuilder(Material.ARMOR_STAND,1).name("&aPick Up Dummy").lore("&7Remove it and get the item back.","","&eClick to pick up!").build());
        inv.setItem(22,new ItemBuilder(Material.BARRIER,1).name("&cClose").build());
        player.openInventory(inv);
    }

    private void handleDummyMenu(Player player,DummyHolder holder,int slot){
        if(slot==13){
            if(holder.dummy.isValid()){holder.dummy.remove();giveCustomItem(player,"damage_dummy",1);}
            player.closeInventory();
        }else if(slot==22)player.closeInventory();
    }

    private static class DummyHolder implements InventoryHolder{
        private final Entity dummy;private Inventory inventory;
        private DummyHolder(Entity dummy){this.dummy=dummy;}
        @Override public Inventory getInventory(){return inventory;}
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
                &&!(holder instanceof BrowserHolder)&&!(holder instanceof CoinHolder)
                &&!(holder instanceof DummyHolder))return;
        event.setCancelled(true);if(!(event.getWhoClicked() instanceof Player))return;
        Player player=(Player)event.getWhoClicked();
        if(!player.hasPermission("soloskyblock.admin")){player.closeInventory();player.sendMessage(ColorUtil.color("&cAdmin permission required."));return;}
        int slot=event.getRawSlot();if(slot<0||slot>=event.getInventory().getSize())return;
        if(holder instanceof AdminHolder)handleMain(player,slot);
        else if(holder instanceof StatEditorHolder)handleStats(player,(StatEditorHolder)holder,slot);
        else if(holder instanceof DummyHolder)handleDummyMenu(player,(DummyHolder)holder,slot);
        else if(holder instanceof BrowserHolder)handleBrowser(player,(BrowserHolder)holder,slot,
                event.getClick()==org.bukkit.event.inventory.ClickType.RIGHT||event.getClick()==org.bukkit.event.inventory.ClickType.SHIFT_RIGHT);
        else if(holder instanceof CoinHolder)handleCoinMenu(player,slot);
    }

    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void onGuiDrag(InventoryDragEvent event){
        InventoryHolder holder=event.getInventory().getHolder();
        if(holder instanceof AdminHolder||holder instanceof StatEditorHolder
                ||holder instanceof BrowserHolder||holder instanceof CoinHolder||holder instanceof DummyHolder)event.setCancelled(true);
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
        private final Map<Integer,ItemStack> entries=new HashMap<Integer,ItemStack>();
        private Inventory inventory;
        private BrowserHolder(boolean categories,String category,int page){this.categories=categories;this.category=category;this.page=page;}
        private boolean isCategories(){return categories;}
        private String getCategory(){return category;}
        private int getPage(){return page;}
        private Map<Integer,ItemStack> getEntries(){return entries;}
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
