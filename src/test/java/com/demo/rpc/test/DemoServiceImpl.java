package com.demo.rpc.test;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DemoServiceImpl implements DemoService {
    public String sayHello(String param) {
        log.info("param : {}" ,param);
        return "hello:" + param;
    }
}