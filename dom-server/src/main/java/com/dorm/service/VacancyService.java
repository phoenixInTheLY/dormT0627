package com.dorm.service;

import com.dorm.entity.vo.VacancyListVO;

import java.util.Map;

/**
 * 空室管理サービス
 */
public interface VacancyService {

    /** 空室一覧（性別・地区フィルタ付き） */
    VacancyListVO list(String gender, String area);

    /** 空室統計 */
    Map<String, Object> stats();
}
