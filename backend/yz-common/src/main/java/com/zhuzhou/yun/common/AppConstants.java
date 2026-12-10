package com.zhuzhou.yun.common;

public final class AppConstants {
    private AppConstants() {}

    public static final String REDIS_HOT_KEY = "spot:hot";
    public static final String REDIS_TOKEN_BLACKLIST = "auth:blacklist:";
    public static final String REDIS_IDEMPOTENCY = "idem:";
    public static final String REDIS_STOCK_KEY = "stock:slot:";
    public static final String REDIS_SEARCH_HISTORY = "search:history:";
    public static final int ACCESS_TOKEN_HOURS = 2;
    public static final int REFRESH_TOKEN_DAYS = 7;
    public static final int ORDER_EXPIRE_MINUTES = 30;
    public static final int PAGE_SIZE_DEFAULT = 10;
    public static final int PAGE_SIZE_MAX = 50;
    public static final int MAX_QUANTITY_PER_ORDER = 5;
    public static final int POINTS_PER_YUAN = 1;
    public static final int POINTS_PER_CNY = 100;
    public static final double MAX_DISCOUNT_RATIO = 0.30;
}
