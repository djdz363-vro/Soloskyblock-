package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.item.RecipeManager;
import com.soloskyblock.item.SkyblockItem;
import com.soloskyblock.minion.MinionType;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import com.soloskyblock.util.ItemTagUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Categorized Recipe Book with craftable previews and non-craftable locked entries. */
public final class RecipeViewerGUI {
    public static final int SLOT_PREV=45, SLOT_BACK=49, SLOT_NEXT=53, SLOT_PREVIEW_BACK=40, SLOT_CATEGORIES_BACK=31;
    private static final int[] ITEM_SLOTS={10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34,37,38,39,40,41,42,43};
    private RecipeViewerGUI(){}

    public static void openCategories(SoloSkyblockPlugin plugin, Player player) {
        RecipeHolder holder=new RecipeHolder(View.CATEGORIES,null,0);
        Inventory inv=Bukkit.createInventory(holder,36,ColorUtil.color("&8Recipe Book"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(7);
        for(int i=0;i<36;i++)inv.setItem(i,bg);
        setCategory(plugin,inv,11,"MATERIALS",Material.EMERALD,"&aEnchanted Materials");
        setCategory(plugin,inv,13,"MINIONS",Material.COBBLESTONE,"&9Minions");
        setCategory(plugin,inv,15,"UPGRADES",Material.HOPPER,"&eMinion Upgrades");
        setCategory(plugin,inv,20,"WEAPONS_ARMOR",Material.DIAMOND_SWORD,"&dWeapons & Armor");
        setCategory(plugin,inv,22,"TOOLS",Material.DIAMOND_PICKAXE,"&bTools & Utility");
        inv.setItem(SLOT_CATEGORIES_BACK,new ItemBuilder(Material.ARROW,1).name("&aBack").build());
        player.openInventory(inv);
    }

    private static void setCategory(SoloSkyblockPlugin plugin,Inventory inv,int slot,String category,Material icon,String name){
        List<RecipeEntry> entries=getEntries(plugin,category);
        int locked=0; for(RecipeEntry e:entries)if(e.isLocked())locked++;
        inv.setItem(slot,new ItemBuilder(icon,1).name(name)
                .lore("&7Browse recipes in this category.","","&7Entries: &e"+entries.size(),"&7Locked: &c"+locked,"","&eClick to browse!").build());
    }

    public static String categoryForSlot(int slot){
        switch(slot){case 11:return "MATERIALS";case 13:return "MINIONS";case 15:return "UPGRADES";case 20:return "WEAPONS_ARMOR";case 22:return "TOOLS";default:return null;}
    }

    public static void openCategory(SoloSkyblockPlugin plugin,Player player,String category,int page){
        List<RecipeEntry> entries=getEntries(plugin,category);
        int pages=Math.max(1,(entries.size()+ITEM_SLOTS.length-1)/ITEM_SLOTS.length);
        int safePage=Math.max(0,Math.min(page,pages-1));
        RecipeHolder holder=new RecipeHolder(View.LIST,category,safePage);
        Inventory inv=Bukkit.createInventory(holder,54,ColorUtil.color("&8"+categoryName(category)+" &7("+(safePage+1)+"/"+pages+")"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(7);
        for(int i=0;i<54;i++)inv.setItem(i,bg);
        int start=safePage*ITEM_SLOTS.length;
        for(int i=0;i<ITEM_SLOTS.length&&start+i<entries.size();i++){
            RecipeEntry entry=entries.get(start+i);
            ItemStack display;
            if(entry.isLocked()){
                display=new ItemBuilder(Material.STAINED_GLASS_PANE,1,7).name("&c"+entry.getName())
                        .lore("&8LOCKED","&7This recipe is not available to craft yet.","","&8Shown for progression reference only.").build();
            }else{
                display=entry.getIcon().clone();
                ItemMeta meta=display.getItemMeta();
                if(meta!=null){
                    List<String> lore=meta.hasLore()?new ArrayList<String>(meta.getLore()):new ArrayList<String>();
                    lore.add("");lore.add(ColorUtil.color("&eClick to view recipe."));
                    meta.setLore(lore);display.setItemMeta(meta);
                }
            }
            int slot=ITEM_SLOTS[i];inv.setItem(slot,display);holder.getEntrySlots().put(slot,entry);
        }
        inv.setItem(SLOT_PREV,new ItemBuilder(Material.ARROW,1).name("&ePrevious Page").build());
        inv.setItem(SLOT_BACK,new ItemBuilder(Material.BARRIER,1).name("&cCategories").build());
        inv.setItem(SLOT_NEXT,new ItemBuilder(Material.ARROW,1).name("&eNext Page").build());
        player.openInventory(inv);
    }

    public static void openPreview(SoloSkyblockPlugin plugin,Player player,String category,int page,int index){
        List<RecipeEntry> entries=getEntries(plugin,category);
        if(index<0||index>=entries.size()){openCategory(plugin,player,category,page);return;}
        RecipeEntry entry=entries.get(index);
        if(entry.isLocked()||entry.getRecipe()==null){player.sendMessage(ColorUtil.color("&cThat recipe is locked and is not craftable yet."));return;}
        RecipeManager.CustomRecipe recipe=entry.getRecipe();
        RecipeHolder holder=new RecipeHolder(View.PREVIEW,category,page);
        Inventory inv=Bukkit.createInventory(holder,45,ColorUtil.color("&8Recipe: "+entry.getName()));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(7);for(int i=0;i<45;i++)inv.setItem(i,bg);
        int[] gridSlots={10,11,12,19,20,21,28,29,30};
        for(int i=0;i<9;i++){
            RecipeManager.Ingredient ingredient=recipe.grid[i];
            if(ingredient==null)inv.setItem(gridSlots[i],null);
            else if(ingredient.skyblockId!=null){
                SkyblockItem definition=plugin.getItemRegistry().getDefinition(ingredient.skyblockId);
                inv.setItem(gridSlots[i],definition!=null?definition.build(Math.min(64,ingredient.amount)):new ItemStack(Material.BARRIER));
            }else{
                inv.setItem(gridSlots[i],new ItemStack(ingredient.material,Math.min(64,ingredient.amount),(short)ingredient.data));
            }
        }
        inv.setItem(22,new ItemBuilder(Material.WORKBENCH,1).name("&eCrafting Pattern").build());
        inv.setItem(24,recipe.result.clone());
        inv.setItem(SLOT_PREVIEW_BACK,new ItemBuilder(Material.ARROW,1).name("&aBack to "+categoryName(category)).build());
        player.openInventory(inv);
    }

    private static List<RecipeEntry> getEntries(SoloSkyblockPlugin plugin,String category){
        List<RecipeEntry> entries=new ArrayList<RecipeEntry>();
        Set<String> craftableIds=new HashSet<String>();
        for(RecipeManager.CustomRecipe recipe:plugin.getRecipeManager().getRecipes()){
            String id=ItemTagUtil.getSkyblockId(recipe.result);
            String minionType=ItemTagUtil.getTag(recipe.result,"minion_type");
            if(minionType!=null)id="minion_"+minionType.toLowerCase(java.util.Locale.US);
            if(id!=null)craftableIds.add(id);
            if(category.equals(categoryForItem(id)))entries.add(new RecipeEntry(id,recipe.name,recipe.result.clone(),recipe,false,entries.size()));
        }
        for(SkyblockItem def:plugin.getItemRegistry().getAllDefinitions()){
            String id=def.getId();
            if("skyblock_menu".equals(id)||craftableIds.contains(id))continue;
            if(category.equals(categoryForItem(id)))entries.add(new RecipeEntry(id,def.getDisplayName(),def.build(1),null,true,entries.size()));
        }
        if("MINIONS".equals(category)){
            for(MinionType type:MinionType.values()){
                String id="minion_"+type.name().toLowerCase(java.util.Locale.US);
                if(!craftableIds.contains(id))entries.add(new RecipeEntry(id,type.getDisplayName()+" Minion I",
                        plugin.getMinionManager().createMinionItem(type,1),null,true,entries.size()));
            }
        }
        return Collections.unmodifiableList(entries);
    }

    private static String categoryForItem(String id){
        String v=id==null?"":id.toLowerCase(java.util.Locale.US);
        if(v.startsWith("enchanted_"))return "MATERIALS";
        if(v.startsWith("minion_"))return "MINIONS";
        if("compactor".equals(v)||"super_compactor_3000".equals(v)||"budget_hopper".equals(v)||"enchanted_lava_bucket".equals(v))return "UPGRADES";
        if("aote".equals(v)||"hyperion".equals(v)||"rogue_sword".equals(v)||"asotj".equals(v)||v.startsWith("farm_suit_")||v.startsWith("lapis_"))return "WEAPONS_ARMOR";
        return "TOOLS";
    }

    private static String categoryName(String category){
        if("MATERIALS".equals(category))return "Enchanted Materials";
        if("MINIONS".equals(category))return "Minions";
        if("UPGRADES".equals(category))return "Minion Upgrades";
        if("WEAPONS_ARMOR".equals(category))return "Weapons & Armor";
        return "Tools & Utility";
    }

    public enum View{CATEGORIES,LIST,PREVIEW}
    public static class RecipeEntry{
        private final String id,name;
        private final ItemStack icon;
        private final RecipeManager.CustomRecipe recipe;
        private final boolean locked;
        private final int index;
        public RecipeEntry(String id,String name,ItemStack icon,RecipeManager.CustomRecipe recipe,boolean locked,int index){
            this.id=id;this.name=name;this.icon=icon;this.recipe=recipe;this.locked=locked;this.index=index;
        }
        public String getId(){return id;} public String getName(){return name;} public ItemStack getIcon(){return icon;}
        public RecipeManager.CustomRecipe getRecipe(){return recipe;} public boolean isLocked(){return locked||recipe==null;}
        public int getIndex(){return index;}
    }
    public static class RecipeHolder implements InventoryHolder{
        private final View view;private final String category;private final int page;
        private final Map<Integer,RecipeEntry> entrySlots=new HashMap<Integer,RecipeEntry>();private Inventory inventory;
        public RecipeHolder(View view,String category,int page){this.view=view;this.category=category;this.page=page;}
        public View getView(){return view;}public String getCategory(){return category;}public int getPage(){return page;}
        public Map<Integer,RecipeEntry> getEntrySlots(){return entrySlots;}public RecipeEntry getEntryAtSlot(int slot){return entrySlots.get(slot);}
        public void setInventory(Inventory inventory){this.inventory=inventory;}@Override public Inventory getInventory(){return inventory;}
    }
}
