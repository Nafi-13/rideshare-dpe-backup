package com.technonext.driver_priority_engine.common.constant;

public class AppRoutes {

    private static final String API_BASE = "/api/v1";

    public static class DriverPriorityController {
        public static final String ROOT_URL = API_BASE + "/driver-priority";

        public static final String RANK_DRIVERS = "/rank-drivers";
        public static final String HEALTH_CHECK = "/health";
        public static final String BATCH_RANK = "/batch-rank";
        public static final String DRIVER_SCORE = "/driver-score";
    }

    public static class DriverPriorityAdminController {
        public static final String ROOT_URL = API_BASE + "/driver-priority-setup";

        //Priority Factors
        public static final String GET_PRIORITY_FACTORS = "/factors";
        public static final String GET_PRIORITY_FACTOR_BY_ID = "/factors/{pId}";
        public static final String CREATE_OR_UPDATE_PRIORITY_FACTOR = "/create-or-update";
        public static final String DELETE_PRIORITY_FACTOR = "/delete/{pId}";

    }
}