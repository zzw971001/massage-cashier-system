package com.example.massage.common;

import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusiness(BusinessException ex) {
        return R.fail(ex.getMessage());
    }

    @ExceptionHandler({BindException.class, MethodArgumentNotValidException.class})
    public R<Void> handleValid(Exception ex) {
        return R.fail("参数校验失败");
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception ex) {
        return R.fail(ex.getMessage());
    }
}
