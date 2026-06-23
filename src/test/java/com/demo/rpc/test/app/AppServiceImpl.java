package com.demo.rpc.test.app;

import lombok.extern.slf4j.Slf4j;

/**
 * @author zoubaitao
 * date 2026/06/22
 */
@Slf4j
public class AppServiceImpl implements AppService{
    @Override
    public Boolean isAppOnSale(String packageName) {
        log.info("isAppOnSale param ::{}", packageName);
        return Boolean.TRUE;
    }
}
