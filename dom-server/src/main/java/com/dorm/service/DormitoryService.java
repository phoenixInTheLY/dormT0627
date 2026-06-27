package com.dorm.service;

import com.dorm.common.Result.PageResult;
import com.dorm.entity.dto.DormitoryDTO;
import com.dorm.entity.vo.DormitoryDetailVO;
import com.dorm.entity.vo.DormitoryListVO;

import java.util.Map;

/**
 * 寮管理サービス
 */
public interface DormitoryService {

    PageResult<DormitoryListVO> list(int page, int size, String dormitoryId, String type, String layout, Integer roomCount, String keyword);

    DormitoryDetailVO getById(String dormitoryId);

    String create(DormitoryDTO dto);

    void update(String dormitoryId, DormitoryDTO dto);

    void delete(String dormitoryId);

    Map<String, Object> getVacancySummary(String dormitoryId);
}
