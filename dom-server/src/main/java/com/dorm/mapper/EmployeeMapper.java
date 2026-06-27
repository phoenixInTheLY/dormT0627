package com.dorm.mapper;

import com.dorm.entity.Employee;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社員 Mapper
 */
public interface EmployeeMapper {

    /** ページング検索（絞り込み対応） */
    List<Employee> selectPage(@Param("employeeType") String employeeType,
                              @Param("gender") String gender,
                              @Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("size") int size);

    /** 絞り込み条件での総件数 */
    long countFiltered(@Param("employeeType") String employeeType,
                       @Param("gender") String gender,
                       @Param("keyword") String keyword);

    /** 社員IDで検索 */
    Employee selectById(@Param("employeeId") String employeeId);

    /** 社員IDの存在チェック（論理削除含む全レコード対象） */
    int countByEmployeeId(@Param("employeeId") String employeeId);

    /** 新規登録 */
    int insert(Employee employee);

    /** 更新 */
    int update(Employee employee);

    /** 論理削除 */
    int deleteById(@Param("employeeId") String employeeId);

    /** 高速検索（入居登録用） */
    List<Employee> searchByKeyword(@Param("keyword") String keyword,
                                   @Param("limit") int limit);

    /** 削除済み社員一覧（ページング） */
    List<Employee> selectDeleted(@Param("offset") int offset,
                                 @Param("size") int size);

    /** 削除済み社員の総件数 */
    long countDeleted();

    /** 社員を復元（is_deleted = 0） */
    int restoreById(@Param("employeeId") String employeeId);
}
