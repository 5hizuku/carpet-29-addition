package Carpet29Addition.helpers;

import net.minecraft.world.item.DyeColor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 指令和 HUD logger 里“颜色名”的统一入口。

 * 为什么要单独抽一个类：
 *   DyeColor 有两个拿名字的方法，结果完全不一样——
 *     DyeColor#getName()       → 小写的 vanilla 名："red"、"light_blue"（1.19 之后从 getSerializedName 改名而来）
 *     DyeColor#toString()      → Java 枚举常量名，大写："RED"、"LIGHT_BLUE"
 *   以前 /counterBox 用 getName() 生成命令节点、用 toString() 生成 HUD 选项，
 *   于是 HUD 里选了 RED，匹配时拿 "RED" 去比 "red"，永远匹配不上，最后全都 fallback 成白色。

 * 现在规矩只有一条：**凡是玩家能看到/能输入的颜色名，一律用小写**，
 * 统一调用 {@link #commandName(DyeColor)}；解析回来统一调用 {@link #fromCommandName(String)}。
 * 以后要加颜色相关指令，不要再直接写 color.getName() 或 color.toString()。
 */
public final class DyeColors
{
    //小写颜色名 -> DyeColor 的查表，避免每次 HUD 刷新都 Arrays.stream().filter() 一遍
    private static final Map<String, DyeColor> BY_COMMAND_NAME = new LinkedHashMap<>();
    //按 DyeColor.values() 的固定顺序排好的小写名字，给 Brigadier 建议 / HUDLogger 选项用
    private static final String[] COMMAND_NAMES;

    static
    {
        DyeColor[] values = DyeColor.values();
        COMMAND_NAMES = new String[values.length];
        for (int i = 0; i < values.length; i++)
        {
            String name = commandName(values[i]);
            COMMAND_NAMES[i] = name;
            BY_COMMAND_NAME.put(name, values[i]);
        }
    }

    private DyeColors() {}

    /**
     * 全部颜色名（小写，按 DyeColor.values() 的顺序）。
     * 返回的是副本：调用方（Brigadier 建议、HUDLogger 选项）拿到后随便用，不会改到这张表本身。
     */
    public static String[] commandNames()
    {
        return COMMAND_NAMES.clone();
    }

    /**
     * 指令 / HUD 选项里显示的颜色名，永远是小写（red、light_blue）。
     */
    public static String commandName(DyeColor color)
    {
        return color.getName();
    }

    /**
     * 把玩家输入的颜色名解析回 DyeColor。
     * 解析不出来时返回 fallback（默认白色），保证 HUD 不会因为一个拼错的名字整个挂掉。
     */
    public static DyeColor fromCommandName(String name, DyeColor fallback)
    {
        return BY_COMMAND_NAME.getOrDefault(name, fallback);
    }

    public static DyeColor fromCommandName(String name)
    {
        return fromCommandName(name, DyeColor.WHITE);
    }
}
