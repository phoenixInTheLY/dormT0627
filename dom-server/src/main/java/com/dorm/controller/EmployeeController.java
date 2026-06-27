package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.common.Result.PageResult;
import com.dorm.entity.dto.EmployeeDTO;
import com.dorm.entity.vo.EmployeeVO;
import com.dorm.service.EmployeeService;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

/**
 * 社員管理コントローラー — /api/employees
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /** 社員一覧（ページング+絞り込み） */
    @GetMapping
    public Result<PageResult<EmployeeVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String employeeType,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String keyword) {
        PageResult<EmployeeVO> result = employeeService.list(page, size, employeeType, gender, keyword);
        return Result.success(result);
    }

    /** 高速検索（入居登録用） */
    @GetMapping("/search")
    public Result<List<EmployeeVO>> search(
            @RequestParam("q") String keyword,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<EmployeeVO> result = employeeService.search(keyword, limit);
        return Result.success(result);
    }

    /** 社員詳細 */
    @GetMapping("/{id}")
    public Result<EmployeeVO> getById(@PathVariable("id") String employeeId) {
        EmployeeVO vo = employeeService.getById(employeeId);
        return Result.success(vo);
    }

    /** 社員新規登録 */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody EmployeeDTO dto) {
        employeeService.create(dto);
        return Result.success("社員を登録しました");
    }

    /** 社員編集 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable("id") String employeeId,
                                @Valid @RequestBody EmployeeDTO dto) {
        employeeService.update(employeeId, dto);
        return Result.success("社員情報を更新しました");
    }

    /** 社員削除（論理削除） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") String employeeId) {
        employeeService.delete(employeeId);
        return Result.success("社員を削除しました");
    }

    /** 削除済み社員一覧 */
    @GetMapping("/deleted")
    public Result<PageResult<EmployeeVO>> listDeleted(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<EmployeeVO> result = employeeService.listDeleted(page, size);
        return Result.success(result);
    }

    /** 社員復元 */
    @PutMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable("id") String employeeId) {
        employeeService.restore(employeeId);
        return Result.success("社員を復元しました");
    }
}
