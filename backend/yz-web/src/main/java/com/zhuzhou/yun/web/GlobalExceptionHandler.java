package com.zhuzhou.yun.web;

import com.zhuzhou.yun.common.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ResponseEntity<R<Void>> biz(BizException e) {
        if (e.getCode() >= 50000) log.error("biz error trace={}", TraceContext.traceId(), e);
        return ResponseEntity.status(e.getHttpStatus()).body(R.fail(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Void>> valid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(x -> x.getField() + "字段：" + x.getDefaultMessage()).findFirst().orElse("参数校验失败");
        return ResponseEntity.status(400).body(R.fail(ErrorCode.PARAM_INVALID, msg));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<R<Void>> bind(BindException e) {
        return ResponseEntity.status(400).body(R.fail(ErrorCode.PARAM_INVALID, "参数绑定失败"));
    }

    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    public ResponseEntity<R<Void>> typeMismatch(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException e) {
        return ResponseEntity.status(400).body(R.fail(ErrorCode.PARAM_INVALID,
                e.getName() + "字段格式错误，期望 " + e.getRequiredType().getSimpleName() + "，实际值 " + e.getValue()));
    }

    @ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<R<Void>> methodNotSupported(org.springframework.web.HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(400).body(R.fail(ErrorCode.PARAM_INVALID,
                "请求方法 " + e.getMethod() + " 不被该接口支持"));
    }

    @ExceptionHandler(org.springframework.web.bind.MissingServletRequestParameterException.class)
    public ResponseEntity<R<Void>> missingParam(org.springframework.web.bind.MissingServletRequestParameterException e) {
        return ResponseEntity.status(400).body(R.fail(ErrorCode.PARAM_INVALID,
                e.getParameterName() + "字段不能为空"));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<R<Void>> denied(org.springframework.security.access.AccessDeniedException e) {
        return ResponseEntity.status(403).body(R.fail(ErrorCode.NO_PERMISSION));
    }

    @ExceptionHandler(io.jsonwebtoken.security.SecurityException.class)
    public ResponseEntity<R<Void>> jwt(io.jsonwebtoken.security.SecurityException e) {
        return ResponseEntity.status(401).body(R.fail(ErrorCode.TOKEN_INVALID));
    }

    /**
     * 路径不存在（Spring 6.1 起未匹配的静态资源会抛 NoResourceFoundException）。
     * 不属于系统故障，返回 404 且不打印堆栈，避免前端探测接口时刷 500 ERROR 日志。
     */
    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<R<Void>> notFound(org.springframework.web.servlet.resource.NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(R.fail(ErrorCode.PARAM_INVALID, "接口或资源不存在：" + e.getResourcePath()));
    }

    @ExceptionHandler(org.springframework.web.servlet.NoHandlerFoundException.class)
    public ResponseEntity<R<Void>> noHandler(org.springframework.web.servlet.NoHandlerFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(R.fail(ErrorCode.PARAM_INVALID, "接口不存在：" + e.getRequestURL()));
    }

    /**
     * 自由填写测试场景下，空值或超长内容可能违反数据库约束；按参数错误处理，避免 500 打断流程。
     */
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<R<Void>> dataIntegrity(org.springframework.dao.DataIntegrityViolationException e) {
        log.warn("data constraint violated: {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.status(400).body(R.fail(ErrorCode.PARAM_INVALID, "数据不完整或不符合存储要求"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<Void>> other(Exception e, HttpServletRequest req) {
        log.error("unexpected error {} {} trace={}", req.getMethod(), req.getRequestURI(), TraceContext.traceId(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(R.fail(ErrorCode.INTERNAL_ERROR, "系统内部错误，traceId=" + TraceContext.traceId()));
    }
}
