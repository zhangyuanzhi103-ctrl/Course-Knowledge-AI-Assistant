package com.example.aiqa.common;

import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理普通参数缺失异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<String> handleMissingParam(MissingServletRequestParameterException e) {
        return Result.error("请求参数错误：缺少 " + e.getParameterName() + " 参数");
    }

    /**
     * 处理文件参数缺失异常
     */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public Result<String> handleMissingPart(MissingServletRequestPartException e) {
        return Result.error("请求参数错误：缺少 " + e.getRequestPartName() + " 文件参数");
    }

    /**
     * 处理其他未知异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        e.printStackTrace();
        return Result.error("系统异常：" + e.getMessage());
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        return Result.error(e.getMessage());
    }
}