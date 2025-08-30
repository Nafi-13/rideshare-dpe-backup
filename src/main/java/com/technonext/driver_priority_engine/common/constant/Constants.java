package com.technonext.driver_priority_engine.common.constant;

public final class Constants {

    // Response Messages
    public static final String SUCCESS_MESSAGE = "Drivers ranked successfully";
    public static final String NO_DRIVERS_MESSAGE = "No drivers provided for ranking";
    public static final String VALIDATION_ERROR_MESSAGE = "Validation failed";
    public static final String INTERNAL_ERROR_MESSAGE = "Internal server error occurred";
    public static final String RATING_PREFERENCE_NOT_MATCHED = "Rating is below preferred rating";
    public static final String VEHICLE_PREFERENCE_NOT_MATCHED = "Vehicle type not preferred";
    public static final String SCORE_BELOW_THRESHOLD = "Driver score is below threshold";

    //Priority Factors Configuration Messages
    public static final String FETCH_FACTORS = "Fetched Priority Factor Data Successfully";

    // Business Logic Constants
    public static final int MAX_DRIVERS_TO_RANK = 50;
    public static final int DEFAULT_RANKING_LIMIT = 10;

    // Logging Messages
    public static final String LOG_RANKING_START = "Starting driver ranking for {} drivers";
    public static final String LOG_RANKING_SUCCESS = "Successfully ranked {} drivers";
    public static final String LOG_RANKING_ERROR = "Error occurred while ranking drivers";
    public static final String LOG_REQUEST_RECEIVED = "Received ranking request with {} drivers";

    private Constants() {
        // Utility class - prevent instantiation
    }
}