package Carpet29Addition.client.utils;

import com.mojang.brigadier.CommandDispatcher;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.minecraft.commands.CommandBuildContext;

/**
 * 客户端指令注册约定——CommandRegistrar 的客户端翻版。
 * <p>
 * 只要在客户端源集（src/client/java）的 {@code Carpet29Addition.client.commands} 包（含子包）下
 * 新建一个实现本接口、且带公开无参构造器的类，它就会被 {@link ClientCommandLoader} 自动扫描并注册，
 * 不需要改 Carpet29AdditionClient，也不需要往 fabric.mod.json 里加任何东西。
 * <p>
 * 之所以单独放客户端源集：这里的类会 import {@code FabricClientCommandSource}、{@code Minecraft}
 * 这类只在客户端存在的类，放进主源集的话，专用服务器上加载就会炸。
 * <p>
 * 注意客户端指令只在进世界之后才存在（Fabric 在收到服务器的命令树后才触发注册回调），
 * 主菜单里打不出来是正常的；而且指令不会发到服务器，多人服上也能用。
 */
public interface ClientCommandRegistrar
{
    /**
     * 把本类负责的客户端指令挂到 dispatcher 上。
     * <p>
     * 本方法经 ClientCommandLoader 在 ClientCommandRegistrationCallback 里被调用，只在物理客户端上执行。
     *
     * @param dispatcher   客户端命令分发器，用 {@code ClientCommands.literal(...)} 构建节点
     * @param buildContext 提供游戏内注册表内容的构建上下文，带物品/方块等参数时要用
     */
    void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext buildContext);
}