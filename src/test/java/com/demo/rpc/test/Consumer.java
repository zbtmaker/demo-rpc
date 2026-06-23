package com.demo.rpc.test;

import com.demo.rpc.proxy.DemoRpcProxy;
import com.demo.rpc.registry.ServerInfo;
import com.demo.rpc.registry.ZookeeperRegistry;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Consumer {
    public static void main(String[] args) throws Exception {
        String address = "localhost:2181";
        String basePath = "/demo/rpc";
        // 创建ZookeeperRegistr对象
        ZookeeperRegistry<ServerInfo> discovery = new ZookeeperRegistry<>();
        discovery.start(address, basePath);

        discovery.getCache("demoService");

        // 创建代理对象，通过代理调用远端Server
        DemoService demoService = DemoRpcProxy.newInstance(DemoService.class, discovery,"demoService");
        String result = demoService.sayHello("hello1");
        log.info("result {}", result);
    }
}