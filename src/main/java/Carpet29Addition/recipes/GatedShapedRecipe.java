package Carpet29Addition.recipes;
//这个import要留着别删
import Carpet29Addition.RegistrationRules;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.NonNull;

//一条"被规则把门的有序合成表"：材料必须按 pattern 的图案摆放（支持平移）
public class GatedShapedRecipe extends NormalCraftingRecipe
{
    private final String gate;                  //规则名，空串 = 不受控
    private final ShapedRecipePattern pattern;  //图案（原版封装：存形状+符号表+平移匹配）
    private final ItemStackTemplate result;     //产物模板

    //给 JSON codec 用的构造器：散字段进来，先组装成基类要的两个信息盒
    public GatedShapedRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ShapedRecipePattern pattern, ItemStackTemplate result)
    {
        this(gate, new Recipe.CommonInfo(showNotification), new CraftingRecipe.CraftingBookInfo(category, group), pattern, result);
    }

    //给网络通道用的构造器：信息盒已组装好
    public GatedShapedRecipe(String gate, Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ShapedRecipePattern pattern, ItemStackTemplate result)
    {
        super(commonInfo, bookInfo);
        this.gate = gate;
        this.pattern = pattern;
        this.result = result;
    }

    // ========== 通道一：JSON -> Java ==========
    public static final MapCodec<GatedShapedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.optionalFieldOf("gate", "").forGetter(r -> r.gate),
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(r -> r.commonInfo.showNotification()),
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(NormalCraftingRecipe::category),
                    Codec.STRING.optionalFieldOf("group", "").forGetter(NormalCraftingRecipe::group),
                    //注意：ShapedRecipePattern.MAP_CODEC 不加 fieldOf ——它的 "pattern" 和 "key"
                    //两个字段直接平铺到配方 JSON 顶层，和原版 ShapedRecipe 的 JSON 长得一模一样
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                    ItemStackTemplate.MAP_CODEC.fieldOf("result").forGetter(r -> r.result)
            ).apply(instance, GatedShapedRecipe::new)  //对应 6 参数构造器
    );

    // ========== 通道二：网络包 <-> Java ==========
    public static final StreamCodec<RegistryFriendlyByteBuf, GatedShapedRecipe> STREAM_CODEC = StreamCodec.of(
            GatedShapedRecipe::write,
            GatedShapedRecipe::read
    );

    private static void write(RegistryFriendlyByteBuf buf, GatedShapedRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        Recipe.CommonInfo.STREAM_CODEC.encode(buf, recipe.commonInfo);
        CraftingRecipe.CraftingBookInfo.STREAM_CODEC.encode(buf, recipe.bookInfo);
        //图案也有现成的 STREAM_CODEC，宽高和材料序列它自己写
        ShapedRecipePattern.STREAM_CODEC.encode(buf, recipe.pattern);
        ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
    }

    private static GatedShapedRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        Recipe.CommonInfo commonInfo = Recipe.CommonInfo.STREAM_CODEC.decode(buf);
        CraftingRecipe.CraftingBookInfo bookInfo = CraftingRecipe.CraftingBookInfo.STREAM_CODEC.decode(buf);
        ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buf);
        ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
        return new GatedShapedRecipe(gate, commonInfo, bookInfo, pattern, result);
    }

    //翻译官打包盒（和有序版完全同款的一行）
    public static final RecipeSerializer<GatedShapedRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    //第一道门规则开关，第二道门图案平移匹配（原版实现，零自己写的匹配逻辑）
    @Override
    public boolean matches(@NonNull CraftingInput input, @NonNull Level level)
    {
        if (!gateOpen()) return false;
        return pattern.matches(input);
    }

    private boolean gateOpen()
    {
        //? if>=26.4{
        /*if("iciclesCraftIntoIce".equals(gate)) return RegistrationRules.iciclesCraftIntoIce;
        if("iciclesCraftIntoIceCrystal".equals(gate)) return RegistrationRules.iciclesCraftIntoIceCrystal;
        *///?}
        return true;
    }

    @Override
    public @NonNull ItemStack assemble(@NonNull CraftingInput input) {return result.create();}

    @Override
    public @NonNull RecipeSerializer<GatedShapedRecipe> getSerializer() {return SERIALIZER;}

    //图案摆放信息：pattern.ingredients()返回List<Optional<Ingredient>>，
    //图案里空格的位置正好是Optional.empty()，直接丢给createFromOptionals
    @Override
    protected @NonNull PlacementInfo createPlacementInfo()
    {
        return PlacementInfo.createFromOptionals(pattern.ingredients());
    }
}
