package com.dorm.service.impl;

import com.dorm.common.Result.PageResult;
import com.dorm.entity.Employee;
import com.dorm.entity.dto.EmployeeDTO;
import com.dorm.entity.vo.EmployeeVO;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.EmployeeMapper;
import com.dorm.service.EmployeeService;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 社員管理サービス実装
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMapper employeeMapper;

    /** 社員区分→表示ラベル */
    private static final java.util.Map<String, String> TYPE_LABEL = java.util.Map.of(
        "JP_REGULAR", "日本正社員",
        "JP_CONTRACT", "日本契約社員",
        "CN_BUSINESS", "中国出張社員"
    );

    /** 性別→表示ラベル */
    private static final java.util.Map<String, String> GENDER_LABEL = java.util.Map.of(
        "MALE", "男性",
        "FEMALE", "女性"
    );

    public EmployeeServiceImpl(EmployeeMapper employeeMapper) {
        this.employeeMapper = employeeMapper;
    }

    @Override
    public PageResult<EmployeeVO> list(int page, int size, String employeeType, String gender, String keyword) {
        int offset = (page - 1) * size;
        List<Employee> employees = employeeMapper.selectPage(employeeType, gender, keyword, offset, size);
        long total = employeeMapper.countFiltered(employeeType, gender, keyword);

        List<EmployeeVO> items = new ArrayList<>();
        for (Employee e : employees) {
            items.add(toVO(e));
        }
        return new PageResult<>(total, items);
    }

    @Override
    public EmployeeVO getById(String employeeId) {
        Employee e = employeeMapper.selectById(employeeId);
        if (e == null) {
            throw new BusinessException(ErrorCode.EMPLOYEE_NOT_FOUND);
        }
        return toVO(e);
    }

    @Override
    public void create(EmployeeDTO dto) {
        // 社員IDの重複チェック（論理削除済みも含めてチェック）
        if (employeeMapper.countByEmployeeId(dto.getEmployeeId()) > 0) {
            throw new BusinessException(ErrorCode.EMPLOYEE_DUPLICATE_ID);
        }

        Employee e = new Employee();
        e.setEmployeeId(dto.getEmployeeId());
        e.setEmployeeName(dto.getEmployeeName());
        e.setEmployeeType(dto.getEmployeeType());
        e.setGender(dto.getGender());
        employeeMapper.insert(e);
    }

    @Override
    public void update(String employeeId, EmployeeDTO dto) {
        // 存在チェック
        Employee existing = employeeMapper.selectById(employeeId);
        if (existing == null) {
            throw new BusinessException(ErrorCode.EMPLOYEE_NOT_FOUND);
        }

        Employee e = new Employee();
        e.setEmployeeId(employeeId);
        e.setEmployeeName(dto.getEmployeeName());
        e.setEmployeeType(dto.getEmployeeType());
        e.setGender(dto.getGender());
        employeeMapper.update(e);
    }

    @Override
    public void delete(String employeeId) {
        Employee existing = employeeMapper.selectById(employeeId);
        if (existing == null) {
            throw new BusinessException(ErrorCode.EMPLOYEE_NOT_FOUND);
        }
        employeeMapper.deleteById(employeeId);
    }

    @Override
    public List<EmployeeVO> search(String keyword, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        List<Employee> employees = employeeMapper.searchByKeyword(keyword, limit);
        List<EmployeeVO> items = new ArrayList<>();
        for (Employee e : employees) {
            items.add(toVO(e));
        }
        return items;
    }

    @Override
    public boolean isJapanEmployee(String employeeId) {
        Employee e = employeeMapper.selectById(employeeId);
        if (e == null) {
            return false;
        }
        return "JP_REGULAR".equals(e.getEmployeeType()) || "JP_CONTRACT".equals(e.getEmployeeType());
    }

    @Override
    public PageResult<EmployeeVO> listDeleted(int page, int size) {
        int offset = (page - 1) * size;
        List<Employee> employees = employeeMapper.selectDeleted(offset, size);
        long total = employeeMapper.countDeleted();

        List<EmployeeVO> items = new ArrayList<>();
        for (Employee e : employees) {
            items.add(toVO(e));
        }
        return new PageResult<>(total, items);
    }

    @Override
    public void restore(String employeeId) {
        int rows = employeeMapper.restoreById(employeeId);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.EMPLOYEE_NOT_FOUND);
        }
    }

    /**
     * Entity → VO 変換
     */
    private EmployeeVO toVO(Employee e) {
        EmployeeVO vo = new EmployeeVO();
        vo.setEmployeeId(e.getEmployeeId());
        vo.setEmployeeName(e.getEmployeeName());
        vo.setEmployeeType(e.getEmployeeType());
        vo.setEmployeeTypeLabel(TYPE_LABEL.getOrDefault(e.getEmployeeType(), e.getEmployeeType()));
        vo.setGender(e.getGender());
        vo.setGenderLabel(GENDER_LABEL.getOrDefault(e.getGender(), e.getGender()));

        // 初回利用日フラグ（occupancy_history の first_use_date は Service 層で取得）
        vo.setHasFirstUseDate(false);
        vo.setFirstUseDate(null);

        // 現在状態（入居中/未入居） — デフォルトは未入居
        vo.setCurrentStatus("未入居");

        // 作成日時
        if (e.getCreatedAt() != null) {
            vo.setCreatedAt(e.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        return vo;
    }
}
