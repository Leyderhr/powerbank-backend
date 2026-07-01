package com.dudu.powerbank.protocol.common;

import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalException extends RuntimeException {
    //  服务器未知错误
    @ExceptionHandler(value = {Exception.class})
    public R<String> handleException(Exception e)
    {
        log.error(e.toString(), e);
        return R.restResult("", 500, 0, e.toString());
    }


    // 断言错误
    @ExceptionHandler(value = {IllegalArgumentException.class})
    public R<String> handleIllegalArgumentException(IllegalArgumentException e)
    {
        log.error(e.toString(), e);
        return R.restResult("", 600, 0, e.getMessage());
    }

    // JSR303错误
    @ExceptionHandler(value = {BindException.class})
    public R<String> handleBindException(BindException e)
    {
        String _msg = e.getMessage();
        if(e.getAllErrors().size() > 0){
            ObjectError objectError = e.getAllErrors().get(0);
            String fieldName = (String) ReflectUtil.getFieldValue(objectError, "field");
            _msg = StrUtil.format("{}{}", fieldName, objectError.getDefaultMessage());
        }
        log.error(e.toString(), e);
        return R.restResult("", 610, 0, _msg);
    }


}