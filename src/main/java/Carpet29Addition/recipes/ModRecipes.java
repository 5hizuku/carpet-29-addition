package Carpet29Addition.recipes;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

//把"翻译官"登记进原版的序列化器注册表
public class ModRecipes
{
    public static void register()
    {
        //26.x注册只吃一个字符串：冒号前是命名空间，冒号后是名字
        //这个字符串必须和 JSON 里"type"的值一字不差
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, "carpet-29-addition:gated_shapeless", GatedShapelessRecipe.SERIALIZER);
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, "carpet-29-addition:gated_shaped", GatedShapedRecipe.SERIALIZER);
    }
}
