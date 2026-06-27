package com.dorm.service;

import com.dorm.common.Result.PageResult;
import com.dorm.entity.dto.EmployeeDTO;
import com.dorm.entity.vo.EmployeeVO;

import java.util.List;

/**
 * 社員管理サービス
 */
public interface EmployeeService {

    /** 社員一覧（ページング+絞り込み） */
    PageResult<EmployeeVO> list(int page, int size, String employeeType, String gender, String keyword);

    /** 社員詳細 */
    EmployeeVO getById(String employeeId);

    /** 社員新規登録 */
    void create(EmployeeDTO dto);

    /** 社員編集 */
    void update(String employeeId, EmployeeDTO dto);

    /** 社員削除（論理削除） */
    void delete(String employeeId);

    /** 高速検索（入居登録用、2文字以上） */
    List<EmployeeVO> search(String keyword, Integer limit);

    /** 日本社員判定（JP_REGULAR or JP_CONTRACT） */
    boolean isJapanEmployee(String employeeId);

    /** 削除済み社員一覧 */
    PageResult<EmployeeVO> listDeleted(int page, int size);

    /** 社員復元 */
    void restore(String employeeId);
}
