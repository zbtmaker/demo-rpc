package com.demo.rpc.test;

import com.demo.rpc.proxy.DemoRpcProxy;
import com.demo.rpc.registry.ServerInfo;
import com.demo.rpc.registry.ZookeeperRegistry;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Consumer {
    public static void main(String[] args) throws Exception {
        // 创建ZookeeperRegistr对象
        ZookeeperRegistry<ServerInfo> discovery = new ZookeeperRegistry<>();
        discovery.start();

        // 创建代理对象，通过代理调用远端Server
        DemoService demoService = DemoRpcProxy.newInstance(DemoService.class, discovery);
        for (int i = 0; i < 1000; i++) {
            String result = demoService.sayHello("hello" + i);
            log.info("第 {} 个服务", i);
            Thread.sleep(10000);
        }
    }
}