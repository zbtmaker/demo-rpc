package com.demo.rpc.test.app;

import com.demo.rpc.factory.BeanManager;
import com.demo.rpc.registry.ServerInfo;
import com.demo.rpc.registry.ZookeeperRegistry;
import com.demo.rpc.test.DemoServiceImpl;
import com.demo.rpc.transport.DemoRpcServer;
import org.apache.curator.x.discovery.ServiceInstance;

/**
 * @author zoubaitao
 * date 2026/06/22
 */
public class AppProvider {

    public static void main(String[] args) throws Exception {
        // 创建DemoServiceImpl，并注册到BeanManager中
        BeanManager.registerBean("appService", new AppServiceImpl());
        // 创建ZookeeperRegistry，并将Provider的地址信息封装成ServerInfo
        // 对象注册到Zookeeper
        String address = "localhost:2181";
        String basePath = "/app/rpc";
        ZookeeperRegistry<ServerInfo> discovery = new ZookeeperRegistry<>();
        discovery.start(address, basePath);
        ServerInfo serverInfo = new ServerInfo("127.0.0.1", 20880);
        discovery.registerService(
                ServiceInstance.<ServerInfo>builder().name("appService").payload(serverInfo).build());
        // 启动DemoRpcServer，等待Client的请求
        DemoRpcServer rpcServer = new DemoRpcServer(20880);
        rpcServer.start();
        Thread.sleep(100000000L);
    }
}
