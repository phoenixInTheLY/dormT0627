package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.common.Result.PageResult;
import com.dorm.service.AuditLogService;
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
 * 操作ログコントローラー — /api/audit-logs
 */
@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String keyword) {
        return Result.success(auditLogService.list(page, size, operationType, startDate, endDate, operator, keyword));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        return Result.success(auditLogService.getById(id));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String keyword) throws Exception {
        List<Map<String, Object>> data = auditLogService.export(operationType, startDate, endDate, operator, keyword);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("操作ログ");
        Row header = sheet.createRow(0);
        String[] headers = {"ID", "種別", "操作", "対象", "操作者", "日時"};
        for (int i = 0; i < headers.length; i++) {
            header.createCell(i).setCellValue(headers[i]);
        }

        int rowIdx = 1;
        for (Map<String, Object> row : data) {
            Row r = sheet.createRow(rowIdx++);
            r.createCell(0).setCellValue(String.valueOf(row.getOrDefault("logId", "")));
            r.createCell(1).setCellValue(String.valueOf(row.getOrDefault("operationTypeLabel", "")));
            r.createCell(2).setCellValue(String.valueOf(row.getOrDefault("action", "")));
            r.createCell(3).setCellValue(String.valueOf(row.getOrDefault("targetDesc", "")));
            r.createCell(4).setCellValue(String.valueOf(row.getOrDefault("operator", "")));
            r.createCell(5).setCellValue(String.valueOf(row.getOrDefault("createdAt", "")));
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        wb.write(bos);
        wb.close();

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        httpHeaders.setContentDispositionFormData("attachment", "操作ログ.xlsx");

        return ResponseEntity.ok().headers(httpHeaders).body(bos.toByteArray());
    }
}
