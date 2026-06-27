package com.dorm.exception;

import com.dorm.common.Result;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 蜈ｨ螻蠑ょｸｸ螟・炊蝎ｨ
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 荳壼苅蠑ょｸｸ */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    /** 蜿よ焚譬｡鬪悟ｼょｸｸ */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("蜿よ焚譬｡鬪悟､ｱ雍･");
        return Result.error(400, msg);
    }

    /** 譛ｪ遏･蠑ょｸｸ */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        return Result.error(500, "譛榊苅蝎ｨ蜀・Κ髞呵ｯｯ: " + e.getMessage());
    }
}
