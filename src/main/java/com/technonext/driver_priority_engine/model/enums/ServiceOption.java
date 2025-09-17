package com.technonext.driver_priority_engine.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ServiceOption {
    @JsonProperty("economy") ECONOMY,
    @JsonProperty("prime") PRIME,
    @JsonProperty("xl") XL,
    @JsonProperty("xl_plus") XL_PLUS
}
