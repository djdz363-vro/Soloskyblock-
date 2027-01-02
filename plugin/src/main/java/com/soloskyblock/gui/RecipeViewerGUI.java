package com.soloskyblock.gui;

import com.soloskyblock.progression.RecipeCatalog;
import com.soloskyblock.progression.RecipeCategory;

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
    public static final int SLOT_PREV=45, SLOT_BACK=48, SLOT_CLOSE=49, SLOT_NEXT=53, SLOT_PREVIEW_BACK=48;
    private static final int[] ITEM_SLOTS={10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34,37,38,39,40,41,42,43};
    private RecipeViewerGUI(){}

    public static void openCategory(SoloSkyblockPlugin plugin,Player player,String category,int page){
        List<RecipeEntry> entries=getEntries(plugin,category);
        int pages=Math.max(1,(entries.size()+ITEM_SLOTS.length-1)/ITEM_SLOTS.length);
        int safePage=Math.max(0,Math.min(page,pages-1));
        RecipeHolder holder=new RecipeHolder(View.LIST,category,safePage);
        Inventory inv=Bukkit.createInventory(holder,54,ColorUtil.color("&8"+categoryName(category)+" Recipes"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(15);
        for(int i=0;i<54;i++)inv.setItem(i,bg);
        inv.setItem(4,new ItemBuilder(RecipeCategory.valueOf(category).getIcon(),1).name("&a"+categoryName(category)+" Recipes")
                .lore("&7Recipes: &f"+entries.size(),"&7Page &f"+(safePage+1)+"&7/&f"+pages).build());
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
        if(safePage>0)inv.setItem(SLOT_PREV,new ItemBuilder(Material.ARROW,1).name("&ePrevious Page").build());
        inv.setItem(SLOT_BACK,new ItemBuilder(Material.ARROW,1).name("&aGo Back").lore("&7To Recipe Book").build());
        inv.setItem(SLOT_CLOSE,new ItemBuilder(Material.BARRIER,1).name("&cClose").build());
        if(safePage<pages-1)inv.setItem(SLOT_NEXT,new ItemBuilder(Material.ARROW,1).name("&eNext Page").build());
        player.openInventory(inv);
    }

    public static void openPreview(SoloSkyblockPlugin plugin,Player player,String category,int page,int index){
        List<RecipeEntry> entries=getEntries(plugin,category);
        if(index<0||index>=entries.size()){openCategory(plugin,player,category,page);return;}
        RecipeEntry entry=entries.get(index);
        if(entry.isLocked()||entry.getRecipe()==null){player.sendMessage(ColorUtil.color("&cThat recipe is locked and is not craftable yet."));return;}
        RecipeManager.CustomRecipe recipe=entry.getRecipe();
        RecipeHolder holder=new RecipeHolder(View.PREVIEW,category,page);
        Inventory inv=Bukkit.createInventory(holder,54,ColorUtil.color("&8"+entry.getName()+" Recipe"));
        holder.setInventory(inv);
        ItemStack bg=ItemBuilder.glassPane(15);for(int i=0;i<54;i++)inv.setItem(i,bg);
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
        inv.setItem(23,new ItemBuilder(Material.WORKBENCH,1).name("&aCrafting Table").lore("&7Place the items as shown.").build());
        inv.setItem(25,recipe.result.clone());
        inv.setItem(SLOT_CLOSE,new ItemBuilder(Material.BARRIER,1).name("&cClose").build());
        inv.setItem(SLOT_PREVIEW_BACK,new ItemBuilder(Material.ARROW,1).name("&aGo Back").lore("&7To "+categoryName(category)+" Recipes").build());
        player.openInventory(inv);
    }

    private static List<RecipeEntry> getEntries(SoloSkyblockPlugin plugin,String category){
        List<RecipeEntry> entries=new ArrayList<RecipeEntry>();
        for(RecipeManager.CustomRecipe recipe:plugin.getRecipeManager().getRecipes()){
            String id=ItemTagUtil.getSkyblockId(recipe.result);
            String minionType=ItemTagUtil.getTag(recipe.result,"minion_type");
            if(minionType!=null)id="minion_"+minionType.toLowerCase(java.util.Locale.US);
            RecipeCatalog.RecipeDef listed=null;
            for(RecipeCatalog.RecipeDef def:RecipeCatalog.getByCategory(RecipeCategory.valueOf(category)))
                if(def.getKey().equals(id))listed=def;
            if(listed==null&&!(isUncatalogued(id)&&category.equals("COMBAT")))continue;
            entries.add(new RecipeEntry(id,recipe.name,recipe.result.clone(),recipe,false,entries.size()));
        }
        return Collections.unmodifiableList(entries);
    }

    /** A custom recipe that the catalog does not list still has to show up somewhere. */
    private static boolean isUncatalogued(String id){
        for(RecipeCategory category:RecipeCategory.values())
            for(RecipeCatalog.RecipeDef def:RecipeCatalog.getByCategory(category))
                if(def.getKey().equals(id))return false;
        return true;
    }

    private static String categoryName(String category){
        return RecipeCategory.valueOf(category).getDisplayName();
    }

    public enum View{LIST,PREVIEW}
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
