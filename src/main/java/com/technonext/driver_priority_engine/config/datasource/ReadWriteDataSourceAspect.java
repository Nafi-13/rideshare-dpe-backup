package com.technonext.driver_priority_engine.config.datasource;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Aspect
@Component
@Order(-1) // VERY IMPORTANT: run before @Transactional
@Slf4j
public class ReadWriteDataSourceAspect {

    @Around("@annotation(transactional)")
    public Object routeDataSource(ProceedingJoinPoint pjp, Transactional transactional) throws Throwable {
        try {
            if (transactional.readOnly()) {
                DataSourceContextHolder.set(DataSourceType.READ);
                log.debug("Using READ datasource");
            } else {
                DataSourceContextHolder.set(DataSourceType.WRITE);
                log.debug("Using WRITE datasource");
            }
            return pjp.proceed();
        } finally {
            DataSourceContextHolder.clear();
        }
    }
}
