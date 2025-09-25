package com.example.exception;

import com.example.common.ApiResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Throwable> {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Override
    public Response toResponse(Throwable exception) {
        logger.error("全局异常处理: ", exception);

        ApiResponse<?> apiResponse;
        Response.Status status;

        switch (exception) {
            case BusinessException be -> {
                apiResponse = ApiResponse.error(be.getCode(), be.getMessage());
                status = getHttpStatus(be.getCode());
            }
            case ConstraintViolationException cve -> {
                String message = buildValidationErrorMessage(cve.getConstraintViolations());
                apiResponse = ApiResponse.badRequest(message);
                status = Response.Status.BAD_REQUEST;
            }
            case IllegalArgumentException illegalArgumentException -> {
                apiResponse = ApiResponse.badRequest(illegalArgumentException.getMessage());
                status = Response.Status.BAD_REQUEST;
            }
            case SecurityException securityException -> {
                apiResponse = ApiResponse.unauthorized();
                status = Response.Status.UNAUTHORIZED;
            }
            case null, default -> {
                // 未知异常，不暴露具体错误信息
                apiResponse = ApiResponse.serverError();
                status = Response.Status.INTERNAL_SERVER_ERROR;
            }
        }

        return Response.status(status).entity(apiResponse).build();
    }

    /**
     * 构建验证错误消息
     */
    private String buildValidationErrorMessage(Set<ConstraintViolation<?>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .collect(Collectors.joining(", "));
    }

    /**
     * 根据错误码获取HTTP状态码
     */
    private Response.Status getHttpStatus(Integer code) {
        if (code == null) {
            return Response.Status.INTERNAL_SERVER_ERROR;
        }

        return switch (code) {
            case 400 -> Response.Status.BAD_REQUEST;
            case 401 -> Response.Status.UNAUTHORIZED;
            case 403 -> Response.Status.FORBIDDEN;
            case 404 -> Response.Status.NOT_FOUND;
            case 409 -> Response.Status.CONFLICT;
            case 422 -> Response.Status.fromStatusCode(422); // Unprocessable Entity
            default -> code >= 400 && code < 500 ?
                    Response.Status.BAD_REQUEST : Response.Status.INTERNAL_SERVER_ERROR;
        };
    }
}