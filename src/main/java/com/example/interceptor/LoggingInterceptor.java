package com.example.interceptor;

import jakarta.annotation.Priority;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.UUID;

/**
 * API请求响应日志拦截器
 */
@Provider
@Priority(1000)
public class LoggingInterceptor implements ContainerRequestFilter, ContainerResponseFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(LoggingInterceptor.class);
    private static final String REQUEST_START_TIME = "REQUEST_START_TIME";
    private static final String TRACE_ID = "TRACE_ID";
    
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        // 生成追踪ID
        String traceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        MDC.put(TRACE_ID, traceId);
        
        // 记录请求开始时间
        long startTime = System.currentTimeMillis();
        requestContext.setProperty(REQUEST_START_TIME, startTime);
        
        // 记录请求信息
        String method = requestContext.getMethod();
        String uri = requestContext.getUriInfo().getRequestUri().toString();
        String userAgent = requestContext.getHeaderString("User-Agent");
        String clientIp = getClientIp(requestContext);
        
        logger.info("API请求开始 - TraceId: {}, Method: {}, URI: {}, ClientIP: {}, UserAgent: {}", 
                   traceId, method, uri, clientIp, userAgent);
        
        // 记录请求参数
        if (requestContext.getUriInfo().getQueryParameters() != null && 
            !requestContext.getUriInfo().getQueryParameters().isEmpty()) {
            logger.info("请求参数 - TraceId: {}, QueryParams: {}", 
                       traceId, requestContext.getUriInfo().getQueryParameters());
        }
    }
    
    @Override
    public void filter(ContainerRequestContext requestContext, 
                      ContainerResponseContext responseContext) throws IOException {
        try {
            String traceId = MDC.get(TRACE_ID);
            Long startTime = (Long) requestContext.getProperty(REQUEST_START_TIME);
            
            if (startTime != null) {
                long processingTime = System.currentTimeMillis() - startTime;
                int statusCode = responseContext.getStatus();
                
                // 记录响应信息
                logger.info("API请求完成 - TraceId: {}, StatusCode: {}, ProcessingTime: {}ms", 
                           traceId, statusCode, processingTime);
                
                // 记录响应数据（仅在调试模式下）
                if (logger.isDebugEnabled() && responseContext.getEntity() != null) {
                    logger.debug("响应数据 - TraceId: {}, Response: {}", 
                               traceId, responseContext.getEntity().toString());
                }
                
                // 如果处理时间过长，记录警告
                if (processingTime > 3000) {
                    logger.warn("API响应时间过长 - TraceId: {}, ProcessingTime: {}ms, URI: {}", 
                               traceId, processingTime, requestContext.getUriInfo().getRequestUri());
                }
            }
        } finally {
            // 清理MDC
            MDC.clear();
        }
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIp(ContainerRequestContext requestContext) {
        String xForwardedFor = requestContext.getHeaderString("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = requestContext.getHeaderString("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        // 从UriInfo获取（可能不准确）
        return requestContext.getUriInfo().getRequestUri().getHost();
    }
}