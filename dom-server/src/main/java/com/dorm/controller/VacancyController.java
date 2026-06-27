package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.vo.VacancyListVO;
import com.dorm.service.VacancyService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 空室管理コントローラー — /api/vacancies
 */
@RestController
@RequestMapping("/api/vacancies")
public class VacancyController {

    private final VacancyService vacancyService;

    public VacancyController(VacancyService vacancyService) {
        this.vacancyService = vacancyService;
    }

    /** 空室一覧 */
    @GetMapping
    public Result<VacancyListVO> list(
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String area) {
        return Result.success(vacancyService.list(gender, area));
    }

    /** 空室統計 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(vacancyService.stats());
    }
}
