package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.common.Result.PageResult;
import com.dorm.service.FeeService;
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
 * 寮費管理コントローラー — /api/fees
 */
@RestController
@RequestMapping("/api/fees")
public class FeeController {

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    /** 寮費一覧 */
    @GetMapping
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String targetYm,
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) String status) {
        return Result.success(feeService.list(page, size, targetYm, employeeId, status));
    }

    /** 寮費詳細 */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable String id) {
        return Result.success(feeService.getById(id));
    }

    /** 寮費生成 */
    @PostMapping("/generate")
    public Result<Void> generate(@RequestBody Map<String, String> data) {
        feeService.generate(data.get("targetYearMonth"));
        return Result.success("寮費を生成しました");
    }

    /** 確定 */
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable String id) {
        feeService.confirm(id);
        return Result.success("確定しました");
    }

    /** 確定取消 */
    @PutMapping("/{id}/unconfirm")
    public Result<Void> unconfirm(@PathVariable String id) {
        feeService.unconfirm(id);
        return Result.success("確定取消しました");
    }

    /** 社員別寮費履歴 */
    @GetMapping("/employee/{employeeId}")
    public Result<List<Map<String, Object>>> getEmployeeHistory(@PathVariable String employeeId) {
        return Result.success(feeService.getEmployeeHistory(employeeId));
    }

    /** エクスポート */
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String targetYm,
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) String status) throws Exception {
        List<Map<String, Object>> data = feeService.export(targetYm, employeeId, status);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("寮費データ");
        Row header = sheet.createRow(0);
        String[] headers = {"寮費ID", "社員名", "対象年月", "寮", "部屋", "面積(㎡)", "日数", "算出金額", "状態"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }

        int rowIdx = 1;
        for (Map<String, Object> row : data) {
            Row r = sheet.createRow(rowIdx++);
            r.createCell(0).setCellValue(String.valueOf(row.getOrDefault("feeId", "")));
            r.createCell(1).setCellValue(String.valueOf(row.getOrDefault("employeeName", "")));
            r.createCell(2).setCellValue(String.valueOf(row.getOrDefault("targetYearMonth", "")));
            r.createCell(3).setCellValue(String.valueOf(row.getOrDefault("dormitoryName", "")));
            r.createCell(4).setCellValue(String.valueOf(row.getOrDefault("roomName", "")));
            r.createCell(5).setCellValue(String.valueOf(row.getOrDefault("areaSqm", "")));
            r.createCell(6).setCellValue(String.valueOf(row.getOrDefault("stayDays", "")));
            r.createCell(7).setCellValue(String.valueOf(row.getOrDefault("calculatedAmount", "")));
            r.createCell(8).setCellValue(String.valueOf(row.getOrDefault("statusLabel", "")));
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        wb.close();

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        httpHeaders.setContentDispositionFormData("attachment", "寮費データ.xlsx");

        return ResponseEntity.ok().headers(httpHeaders).body(bos.toByteArray());
    }
}
