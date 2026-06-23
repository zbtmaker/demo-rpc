package com.demo.rpc.registry;

import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.curator.x.discovery.ServiceCache;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.apache.curator.x.discovery.details.InstanceSerializer;
import org.apache.curator.x.discovery.details.JsonInstanceSerializer;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
public class ZookeeperRegistry<T> implements Registry<T> {

    private final InstanceSerializer serializer = new JsonInstanceSerializer<>(ServerInfo.class);

    private ServiceDiscovery<T> serviceDiscovery;

    private Map<String, ServiceCache<T>> serviceCacheMap = new ConcurrentHashMap<>();

    public void start(String address, String basePath) throws Exception {

        // 初始化CuratorFramework
        CuratorFramework client = CuratorFrameworkFactory.newClient(address, new ExponentialBackoffRetry(1000, 3));
        client.start();  // 启动Curator客户端
        client.blockUntilConnected();  // 阻塞当前线程，等待连接成功

        // 初始化ServiceDiscovery
        serviceDiscovery = ServiceDiscoveryBuilder.builder(ServerInfo.class)
                .client(client).basePath(basePath)
                .serializer(serializer)
                .build();
        serviceDiscovery.start(); // 启动ServiceDiscovery
    }

    @Override
    public void registerService(ServiceInstance<T> service) throws Exception {
        serviceDiscovery.registerService(service);
    }

    @Override
    public void unregisterService(ServiceInstance service) throws Exception {
        serviceDiscovery.unregisterService(service);
    }

    @Override
    public List<ServiceInstance<T>> queryForInstances(String name) throws Exception {
        // 直接根据name进行过滤ServiceCache中的缓存数据
        ServiceCache<T> serviceCache = serviceCacheMap.get(name);
        if (Objects.isNull(serviceCache)) {
            log.warn("{} can't find service cache", name);
            return null;
        }
        return serviceCache.getInstances().stream()
                .filter(s -> s.getName().equals(name))
                .collect(Collectors.toList());
    }

    public ServiceCache<T> getCache(String serviceName) {
        return serviceCacheMap.computeIfAbsent(serviceName, name -> {
            try {
                ServiceCache<T> cache =
                        serviceDiscovery.serviceCacheBuilder()
                                .name(name)
                                .build();
                cache.start();
                return cache;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
}
