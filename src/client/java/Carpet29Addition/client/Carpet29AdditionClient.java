package Carpet29Addition.client;

import Carpet29Addition.client.utils.ClientCommandLoader;
import Carpet29Addition.client.network.ClientNetworkLoader;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public class Carpet29AdditionClient implements ClientModInitializer {

    @Override
    public void onInitializeClient()
    {
        //自动扫描并注册所有客户端网络接收器（Carpet29Addition.client.network 包及其子包下实现了 ClientNetworkRegistrar 的类）
        //以后加客户端接收器不用再往 fabric.mod.json 的 client 入口里加类
        ClientNetworkLoader.registerAll();

        //客户端指令必须在 Fabric 的注册回调里挂（要等收到服务器的命令树之后才触发），
        //这里只挂一次监听，真正的扫包注册交给 ClientCommandLoader
        //以后加客户端指令只要在 Carpet29Addition.client.commands 包下实现 ClientCommandRegistrar 即可
        ClientCommandRegistrationCallback.EVENT.register(ClientCommandLoader::registerAll);
    }
}