package com.luvletter.gateway.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 * 统一处理Gateway中的异常，返回友好的错误信息
 */
@Component
@Order(-1)
@Slf4j
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        if (response.isCommitted()) {
            return Mono.error(ex);
        }

        // 设置响应头
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> result = new HashMap<>();
        HttpStatus httpStatus;

        if (ex instanceof ResponseStatusException) {
            // 处理ResponseStatusException
            ResponseStatusException rse = (ResponseStatusException) ex;
            httpStatus = (HttpStatus) rse.getStatusCode();
            result.put("code", httpStatus.value());
            result.put("message", rse.getReason() != null ? rse.getReason() : httpStatus.getReasonPhrase());
            log.warn("ResponseStatusException: status={}, message={}", httpStatus, rse.getReason());
        } else if (ex instanceof org.springframework.cloud.gateway.support.NotFoundException) {
            // 处理服务未找到异常
            httpStatus = HttpStatus.SERVICE_UNAVAILABLE;
            result.put("code", 503);
            result.put("message", "服务暂时不可用，请稍后重试");
            log.error("Service not found: {}", ex.getMessage());
        } else if (ex instanceof org.springframework.web.server.ServerWebInputException) {
            // 处理参数异常
            httpStatus = HttpStatus.BAD_REQUEST;
            result.put("code", 400);
            result.put("message", "请求参数错误");
            log.warn("Parameter error: {}", ex.getMessage());
        } else {
            // 处理其他未知异常
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            result.put("code", 500);
            result.put("message", "服务器内部错误");
            log.error("Unexpected error: ", ex);
        }

        response.setStatusCode(httpStatus);

        try {
            String body = objectMapper.writeValueAsString(result);
            DataBuffer buffer = response.bufferFactory().wrap(body.getBytes());
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("Error writing response", e);
            return Mono.error(e);
        }
    }
}
