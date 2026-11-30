package io.github.horizongit228.megaend;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
public final class MegaEndTab {
    private static String category(Item item,String name){
        if(item instanceof SpawnEggItem)return "mobs";
        if(item instanceof ToolItem||item instanceof ArmorItem||item instanceof ShieldItem||item instanceof BowItem)return "combat";
        if(name.endsWith("_relic")||name.endsWith("_charm")||name.endsWith("_sigil")||name.equals("end_key")||name.equals("primordial_core")||name.equals("primordial_eye")||name.equals("primordial_wing")||name.equals("primordial_heart")||name.equals("primordial_echo"))return "magic";
        if(item instanceof BlockItem){
            if(name.endsWith("_ore")||name.endsWith("_geode")||name.equals("resin_deposit")||name.endsWith("_log")||name.equals("end_leaves")||name.equals("end_sapling")||name.equals("azure_crystal")||name.equals("crimson_crystal")||name.equals("void_basalt")||name.equals("astral_stone")||name.equals("eclipse_stone"))return "nature";
            return "building";
        }
        if(name.equals("dragonfruit"))return "nature";
        return "main";
    }
    private static void group(String group,String icon){
        Registry.register(Registries.ITEM_GROUP,Identifier.of("mega_end",group),FabricItemGroup.builder()
            .displayName(Text.translatable("itemGroup.mega_end."+group))
            .icon(()->new ItemStack(Registries.ITEM.get(Identifier.of("mega_end",icon))))
            .entries((context,entries)->{
                for(Item item:Registries.ITEM){
                    Identifier id=Registries.ITEM.getId(item);
                    if(id.getNamespace().equals("mega_end")&&category(item,id.getPath()).equals(group))entries.add(item);
                }
            }).build());
    }
    public static void register(){
        group("main","enderite_ingot");
        group("building","polished_end_stone");
        group("nature","end_sapling");
        group("combat","end_shield");
        group("magic","primordial_sigil");
        group("mobs","crystal_sentinel_spawn_egg");
    }
}
