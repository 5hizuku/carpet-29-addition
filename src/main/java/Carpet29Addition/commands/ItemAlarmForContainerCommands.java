package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static Carpet29Addition.RegistrationRules.itemAlarmForContainer;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

//  功能概述：三个模式，一个黑名单一个白名单一个数量检测
//           黑名单模式：容器进入指定的物品即报警
//                      /itemAlarmForContainer blacklist <pos> <item>
//           白名单模式：容器进入非指定的物品即报警
//                      /itemAlarmForContainer whitelist <pos> <item>
//           数量检测模式：再细分四个模式，一个等于指定数量则报警，一个不等于指定数量则报警，一个大于指定数量则报警，一个小于指定数量则报警
//                      /itemAlarmForContainer capacity <pos> <item> <mode> <capacity>
//           周期：修改与获取当前检测周期
//                 修改周期：
//                      /itemAlarmForContainer cycle <tick>
//                 获取当前周期：
//                      /itemAlarmForContainer cycle
//           停止：停止所有检测
//                      /itemAlarmForContainer stop
//           状态：获取当前检测状态
//                      /itemAlarmForContainer status
public class ItemAlarmForContainerCommands implements CommandRegistrar
{
    public static class Alarm
    {
        public int mode; //警报器的模式，1=黑名单，2=白名单，3=大于，4=小于，5=等于，6=不等于
        public BlockPos pos;//检测的容器的坐标
        public String itemId;//指令输入的物品，例如白色混凝土->white_concrete
        public int capacity;//数量模式的数量阈值
        public int tick = 1;//指令输入的周期，默认1gt
        public int offset;//检测周期的偏移值
        public boolean isRunning;//开关
        public float startTick;//报警器启动的tick
    }
    public static final Map<UUID, Alarm> runningAlarm = new HashMap<>();
    public static void onTick(MinecraftServer server)
    {

    }
    private static void check(ServerPlayer player, Alarm alarm)
    {

    }
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> itemAlarmForContainerCommands = literal("itemAlarmForContainer")
                .requires(Requires.booleanRulesAndOps(() -> itemAlarmForContainer));
        //黑名单模式 /itemAlarmForContainer blacklist <pos> <item>
        itemAlarmForContainerCommands.then(literal("blacklist")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        .then(argument("item", StringArgumentType.string())
                                .executes(c -> blacklist(c.getSource(), c.getArgument("blockPos", BlockPos.class), c.getArgument("item", String.class))))));
        dispatcher.register(itemAlarmForContainerCommands);
    }
    public int blacklist(CommandSourceStack source, BlockPos pos, String item)
    {
        return 1;
    }
}
