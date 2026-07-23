package com.bugflow.bugflowserver.exception;//全局异常捕获

import com.bugflow.bugflowserver.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(
            BusinessException e){

        return Result.error(
                e.getMessage()
        );

    }

    @ExceptionHandler(NotFoundException.class)
    public Result<String> handleNotFoundException(
            NotFoundException e){

        return Result.error(
                e.getMessage()
        );

    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidationException(
            MethodArgumentNotValidException e){

        String message =
                e.getBindingResult()
                        .getFieldErrors()
                        .get(0)
                        .getDefaultMessage();

        return Result.error(message);

    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Result<String> handleNoResourceFound(NoResourceFoundException e){

        log.debug("No static resource: {}", e.getMessage());

        return Result.error(
                e.getMessage()
        );

    }

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e){

        log.error("Unexpected error", e);

        return Result.error(
                e.getMessage()
        );

    }

}