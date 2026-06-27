package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.common.Result.PageResult;
import com.dorm.service.FirstUseService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

/**
 * 初回利用日管理コントローラー — /api/first-use
 */
@RestController
@RequestMapping("/api/first-use")
public class FirstUseController {

    private final FirstUseService firstUseService;

    public FirstUseController(FirstUseService firstUseService) {
        this.firstUseService = firstUseService;
    }

    /** 初回利用日一覧 */
    @GetMapping
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean warningFlag) {
        return Result.success(firstUseService.list(page, size, keyword, warningFlag));
    }

    /** 社員初回利用日詳細 */
    @GetMapping("/{employeeId}")
    public Result<Map<String, Object>> getByEmployeeId(@PathVariable String employeeId) {
        return Result.success(firstUseService.getByEmployeeId(employeeId));
    }

    /** 長期利用者一覧 */
    @GetMapping("/long-term")
    public Result<PageResult<Map<String, Object>>> listLongTerm(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "1095") int minDays) {
        return Result.success(firstUseService.listLongTerm(page, size, minDays));
    }

    /** 長期利用者エクスポート */
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(defaultValue = "1095") int minDays) throws Exception {
        List<Map<String, Object>> data = firstUseService.exportLongTerm(minDays);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("長期利用者一覧");
        Row header = sheet.createRow(0);
        String[] headers = {"社員ID", "氏名", "区分", "初回利用日", "通算日数", "状態", "現在の寮", "現在の部屋"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }

        int rowIdx = 1;
        for (Map<String, Object> row : data) {
            Row r = sheet.createRow(rowIdx++);
            r.createCell(0).setCellValue(String.valueOf(row.getOrDefault("employeeId", "")));
            r.createCell(1).setCellValue(String.valueOf(row.getOrDefault("employeeName", "")));
            r.createCell(2).setCellValue(String.valueOf(row.getOrDefault("employeeTypeLabel", "")));
            r.createCell(3).setCellValue(String.valueOf(row.getOrDefault("firstUseDate", "")));
            r.createCell(4).setCellValue(String.valueOf(row.getOrDefault("totalUseDays", "")));
            r.createCell(5).setCellValue(String.valueOf(row.getOrDefault("currentStatus", "")));
            r.createCell(6).setCellValue(String.valueOf(row.getOrDefault("currentDormitory", "")));
            r.createCell(7).setCellValue(String.valueOf(row.getOrDefault("currentRoom", "")));
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        wb.close();

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        httpHeaders.setContentDispositionFormData("attachment", "長期利用者一覧.xlsx");

        return ResponseEntity.ok().headers(httpHeaders).body(bos.toByteArray());
    }
}
