package com.demo.rpc.test.app;

import com.demo.rpc.proxy.DemoRpcProxy;
import com.demo.rpc.registry.ServerInfo;
import com.demo.rpc.registry.ZookeeperRegistry;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zoubaitao
 * date 2026/06/22
 */
@Slf4j
public class AppConsumer {

    public static void main(String[] args) throws Exception {
        String address = "localhost:2181";
        String basePath = "/app/rpc";
        // 创建ZookeeperRegistr对象
        ZookeeperRegistry<ServerInfo> discovery = new ZookeeperRegistry<>();
        discovery.start(address, basePath);

        discovery.getCache("appService");

        // 创建代理对象，通过代理调用远端Server
        AppService appService = DemoRpcProxy.newInstance(AppService.class, discovery,"appService");
        Boolean result = appService.isAppOnSale("hello1");
        log.info("result {}", result);
    }
}
