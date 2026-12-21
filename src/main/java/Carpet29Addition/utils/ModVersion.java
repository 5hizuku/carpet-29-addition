package Carpet29Addition.utils;

import net.fabricmc.loader.api.FabricLoader;

import static Carpet29Addition.Carpet29AdditionServer.MOD_ID;

public final class ModVersion
{
    /** 缓存：版本号运行期不会变，查一次就够 */
    private static String version;

    private ModVersion() {}

    /** 返回完整版本号，例如 "1.0.7+26.3"；模组元数据缺失时返回 "unknown" */
    public static String getVersion()
    {
        if (version == null)
        {
            version = FabricLoader.getInstance()
                    .getModContainer(MOD_ID)
                    .map(container -> container.getMetadata().getVersion().getFriendlyString())
                    .orElse("unknown");
        }
        return version;
    }
}
