package com.dorm.constant;

/**
 * Redis Key 蟶ｸ驥・窶・蜻ｽ蜷崎ｧ・激: 鬘ｹ逶ｮ蜷・讓｡蝮怜錐:荳壼苅蜷・
 */
public final class RedisKeyConstants {

    private RedisKeyConstants() {}

    /** 逕ｨ謌ｷ莨夊ｯ抖oken: dorm:session:{userId}:token */
    public static final String SESSION_TOKEN = "dorm:session:%s:token";

    /** 逋ｻ蠖募､ｱ雍･隶｡謨ｰ蝎ｨ: dorm:login:attempt:{username} */
    public static final String LOGIN_ATTEMPT = "dorm:login:attempt:%s";

    /** 逋ｻ蠖暮煤螳壽・ｮｰ: dorm:login:locked:{username} */
    public static final String LOGIN_LOCKED = "dorm:login:locked:%s";

    /** 譬ｼ蠑丞喧Session Token Key */
    public static String sessionTokenKey(String userId) {
        return String.format(SESSION_TOKEN, userId);
    }

    /** 譬ｼ蠑丞喧Login Attempt Key */
    public static String loginAttemptKey(String username) {
        return String.format(LOGIN_ATTEMPT, username);
    }

    /** 譬ｼ蠑丞喧Login Locked Key */
    public static String loginLockedKey(String username) {
        return String.format(LOGIN_LOCKED, username);
    }
}
