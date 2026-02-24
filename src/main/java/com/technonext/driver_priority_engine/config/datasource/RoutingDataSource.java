package com.technonext.driver_priority_engine.config.datasource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class RoutingDataSource extends AbstractRoutingDataSource {

    private static final Logger log = LoggerFactory.getLogger(RoutingDataSource.class);
    // ANSI colors
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_BRIGHT_GREEN = "\u001B[92m"; // WRITE DB
    private static final String ANSI_BRIGHT_CYAN = "\u001B[96m";

    @Override
    protected Object determineCurrentLookupKey() {
        DataSourceType type = DataSourceContextHolder.get();
        String color = (type == DataSourceType.WRITE) ? ANSI_BRIGHT_GREEN : ANSI_BRIGHT_CYAN;
        log.info(color +"[RoutingDataSource] Using {} database" + ANSI_RESET, type);
        return type == null ? DataSourceType.WRITE : type;
    }
}
