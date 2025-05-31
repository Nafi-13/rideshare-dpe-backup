package com.technonext.driver_priority_engine.common.enums.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorLevel {
    INFO("Informational message"),
    WARN("Warning message"),
    ERROR("Error message"),
    FATAL("Fatal error");

    private final String description;
}
