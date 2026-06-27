package com.dorm.constant;

/**
 * 荳壼苅蟶ｸ驥・
 */
public final class BusinessConstants {

    private BusinessConstants() {}

    /** Token霑・悄譌ｶ髣ｴ・育ｧ抵ｼ・ 15蛻・帖 */
    public static final long TOKEN_EXPIRE_SECONDS = 900;

    /** 譛螟ｧ逋ｻ蠖募､ｱ雍･谺｡謨ｰ */
    public static final int MAX_LOGIN_ATTEMPTS = 5;

    /** 逋ｻ蠖暮煤螳壽慮髣ｴ・育ｧ抵ｼ・ 15蛻・帖 */
    public static final long LOCK_DURATION_SECONDS = 900;

    /** 髟ｿ譛溷茜逕ｨ隴ｦ蜻企・蛟ｼ・域律・・ 3蟷ｴ */
    public static final int LONG_TERM_DAYS = 1095;

    /** 鮟倩ｮ､豈城｡ｵ譚｡謨ｰ */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /** 鮟倩ｮ､蟇ｮ雍ｹ蜊穂ｻｷ・亥・/緕｡/譌･・・*/
    public static final int DEFAULT_UNIT_PRICE = 200;

    /** 譁・ｻｶ荳贋ｼ譛螟ｧ螟ｧ蟆・ 10MB */
    public static final long MAX_UPLOAD_SIZE = 10 * 1024 * 1024;
}
