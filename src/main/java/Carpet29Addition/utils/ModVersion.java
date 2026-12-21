package Carpet29Addition.utils;

import net.fabricmc.loader.api.FabricLoader;

/**
 * 读取本模组的版本号（运行期用）。
 * <p>
 * 版本号本身只写在一处：{@code gradle.properties} 里的 {@code mod_version}。
 * 构建时 {@code build.gradle} 把它拼成 {@code 1.0.7+26.3} 这样的完整版本写进
 * jar 包里的 {@code fabric.mod.json}（{@code "version": "${version}"} 会被展开）。
 * 所以运行期根本不需要、也读不到 {@code gradle.properties}（它不会被打进 jar），
 * 直接问 Fabric 加载器要本模组的元数据即可，拿到的就是 jar 里那份真实版本。
 */
public final class ModVersion
{
    /** 模组 id，要和 fabric.mod.json 里的 "id" 完全一致 */
    public static final String MOD_ID = "carpet-29-addition";

    /** 缓存：版本号运行期不会变，查一次就够 */
    private static String version;

    private ModVersion() {}

    /** 返回完整版本号，例如 "1.0.7+26.3"；模组元数据缺失时返回 "unknown" */
    public static String get()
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
