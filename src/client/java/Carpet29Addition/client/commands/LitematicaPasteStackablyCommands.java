package Carpet29Addition.client.commands;

import Carpet29Addition.client.utils.ClientCommandRegistrar;
import Carpet29Addition.client.commands.validators.Requires;
import Carpet29Addition.helpers.LitematicaSelectionHelper;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import static Carpet29Addition.RegistrationRules.litematicaPasteStackably;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

//堆叠粘贴投影指令
//第一次写客户端指令，要慢慢来
//客户端注册指令和服务端注册指令不一样，要勤加注意
//OK大致掌握了客户端指令的开头写法
//现在开始写完整的指令
//指令：
//    /pastescheme <steps> <times> -> 粘贴投影，隔几个方块，粘贴几次，没有times就只粘贴投影本身和粘贴一次步进
//    /pastescheme <times> -> 自动解析当前投影大小，让投影互相紧贴着粘贴
public class LitematicaPasteStackablyCommands implements ClientCommandRegistrar
{
    private static final SimpleCommandExceptionType NO_LITEMATICA = new SimpleCommandExceptionType(Component.literal("安装投影模组后方可使用该指令！"));
    private static final SimpleCommandExceptionType RULE_OFF = new SimpleCommandExceptionType(Component.literal("规则未开启！"));
    private static final SimpleCommandExceptionType UNSELECTED = new SimpleCommandExceptionType(Component.literal("当前尚未选择任意一个放置！"));

    @Override
    public void register
            (
                    CommandDispatcher<FabricClientCommandSource> dispatcher,
                    CommandBuildContext buildContext
            )
    {
        LiteralArgumentBuilder<FabricClientCommandSource> pasteScheme = literal("stackAndPasteScheme")// /stackAndPasteScheme
                .requires(Requires.booleanRules(() -> litematicaPasteStackably))//判断对应规则是否开启
                .executes(context -> pasteStackably(context.getSource()));

        pasteScheme.then(argument("steps", IntegerArgumentType.integer(1))
                        .executes(context -> pasteStackably(context.getSource(), context.getArgument("steps", Integer.class), 1))
                        .then(argument("times", IntegerArgumentType.integer(1))
                        .executes(context -> pasteStackably(context.getSource(), context.getArgument("steps", Integer.class), context.getArgument("times", Integer.class))))
        );

        dispatcher.register(pasteScheme);
    }

    // /pastescheme
    public int pasteStackably(FabricClientCommandSource source) throws CommandSyntaxException
    {
        if(!LitematicaSelectionHelper.isAvailable())throw NO_LITEMATICA.create();
        if(!litematicaPasteStackably)throw RULE_OFF.create();
        DataManager.getSchematicPlacementManager().pasteCurrentPlacementToWorld(source.getClient());//InputHandler类里就是这么写的，我们直接照抄😋
        return 1;
    }
    // /pastescheme <steps> <times>
    public int pasteStackably(FabricClientCommandSource source, int steps, int times) throws CommandSyntaxException
    {
        if(!LitematicaSelectionHelper.isAvailable())throw NO_LITEMATICA.create();
        if(!litematicaPasteStackably)throw RULE_OFF.create();
        DataManager.getSchematicPlacementManager().pasteCurrentPlacementToWorld(source.getClient());//先把当前位置的投影粘贴了
//下面照抄方法actionPerformedWithButton里的写法
        //然后一点点把投影移动过去然后粘贴times次
        //不能拿一个投影移一次贴一次，不然只会粘贴最后一个位置的
        //得贴一个再创建下一个放置
        //要移动就得确定方向，这里就不让玩家输入方向了，直接用玩家的朝向来当作堆叠的方向
        Direction direction = source.getPlayer().getDirection();
        SchematicPlacement currentPlacement = DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement();//当前选中的投影的放置
        if(currentPlacement == null ){throw UNSELECTED.create();}//玩家可能没选到某个具体的放置，此时如果强行执行会报空指针
        BlockPos pos = currentPlacement.getOrigin();//当前选中的投影的原坐标
        LitematicaSchematic currentSchematic = currentPlacement.getSchematic();//当前选中的投影的schematic
        String name = currentSchematic.getMetadata().getName();//当前选中的投影的名称
        SchematicPlacementManager manager = DataManager.getSchematicPlacementManager();
        for(int i = 0; i < times; i++)
        {
            //要创建一个新放置，坐标要先取当前选中的放置的原坐标，然后根据玩家的朝向，让对应坐标的x/y/z增加步进得到新坐标
            //方向和XYZ的关系是：上 ：+Y ； 下 ：-Y ； 东 ：+X ； 西 ：-X ； 南 ：+Z ； 北 ：-Z
            pos = switch(direction)
            {
                case NORTH -> new BlockPos(pos.getX(), pos.getY(), pos.getZ() - steps);
                case SOUTH -> new BlockPos(pos.getX(), pos.getY(), pos.getZ() + steps);
                case EAST -> new BlockPos(pos.getX() + steps, pos.getY(), pos.getZ());
                case WEST -> new BlockPos(pos.getX() - steps, pos.getY(), pos.getZ());
                case UP -> new BlockPos(pos.getX(), pos.getY() + steps, pos.getZ());
                default -> new BlockPos(pos.getX(), pos.getY() - steps, pos.getZ());//DOWN
            };
            //然后在新坐标的位置创建临时的新放置
            SchematicPlacement placement = SchematicPlacement.createFor(currentSchematic, pos, name, true, true);
            manager.addSchematicPlacement(placement, true);
            //粘贴该放置
            //这里不用判断区块是否加载，因为自带判断，未加载区块他会直接暂停粘贴任务
            manager.pastePlacementToWorld(placement, source.getClient());
            //现在有个问题，如何避免在放置列表拉屎
            //暂时没有什么好办法，有但是特别麻烦，所以干脆就拉屎吧，自己删放置吧哈哈
        }
        return 1;
    }
}
