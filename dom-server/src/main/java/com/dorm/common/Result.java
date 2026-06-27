package com.dorm.common;

import java.util.Collections;
import java.util.List;

/**
 * 扈滉ｸ蜩榊ｺ皮ｻ捺棡蟆∬｣・
 * @param <T> 荳壼苅謨ｰ謐ｮ邀ｻ蝙・
 */
public class Result<T> {

    /** 迥ｶ諤∫・ｼ・=謌仙粥・碁撼0=蠑ょｸｸ */
    private Integer code;

    /** 謠千､ｺ菫｡諱ｯ */
    private String message;

    /** 荳壼苅謨ｰ謐ｮ */
    private T data;

    private Result() {}

    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 謌仙粥蜩榊ｺ・*/
    public static <T> Result<T> success(T data) {
        return new Result<>(0, "success", data);
    }

    /** 謌仙粥蜩榊ｺ費ｼ郁・螳壻ｹ画ｶ域・・・*/
    public static <T> Result<T> success(String message) {
        return new Result<>(0, message, null);
    }

    /** 螟ｱ雍･蜩榊ｺ・*/
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    // ---- getters ----
    public Integer getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }

    /**
     * 蛻・｡ｵ蜩榊ｺ泌ｰ∬｣・
     * @param <T> 蛻苓｡ｨ蜈・ｴ邀ｻ蝙・
     */
    public static class PageResult<T> {
        private Long total;
        private List<T> items;

        public PageResult() {}

        public PageResult(Long total, List<T> items) {
            this.total = total;
            this.items = items != null ? items : Collections.emptyList();
        }

        public static <T> PageResult<T> empty() {
            return new PageResult<>(0L, Collections.emptyList());
        }

        public Long getTotal() { return total; }
        public List<T> getItems() { return items; }
    }
}
