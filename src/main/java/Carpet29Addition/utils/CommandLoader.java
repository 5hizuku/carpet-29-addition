package Carpet29Addition.utils;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 自动发现并注册 {@code Carpet29Addition.commands} 包（含子包）下所有
 * {@link CommandRegistrar} 的实现类。
 * <p>
 * 开发环境与打包后的 jar 都能工作：前者走 build/classes 目录，后者走 jar 文件系统。
 * 扫包、反射、排序这些通用活儿在 {@link RegistrarLoader} 里，四个 Loader 共用一份。
 */
public final class CommandLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger("carpet-29-addition");

    /** 要扫描的包，子包会被一并扫描 */
    private static final String COMMAND_PACKAGE = "Carpet29Addition.commands";

    /** 扫描结果缓存：类路径在运行期不会变，扫一次就够 */
    private static List<CommandRegistrar> commandInstances;

    private CommandLoader() {}

    /** 供 Carpet 扩展的 registerCommands 调用 */
    public static void registerAll(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        List<CommandRegistrar> commands = instances();
        for (CommandRegistrar command : commands)
        {
            command.register(dispatcher);
        }
        LOGGER.info("[carpet-29-addition] 已自动注册 {} 个命令类", commands.size());
    }

    private static synchronized List<CommandRegistrar> instances()
    {
        if (commandInstances != null)
        {
            return commandInstances;
        }
        //“register(CommandDispatcher)”是漏写 implements 时的提示依据
        return commandInstances = RegistrarLoader.load
                (
                        COMMAND_PACKAGE,
                        CommandLoader.class,
                        CommandRegistrar.class,
                        "命令类",
                        "register",
                        CommandDispatcher.class
                );
    }
}
