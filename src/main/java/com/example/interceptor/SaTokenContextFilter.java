package com.example.interceptor;

import com.example.config.SaTokenConfiguration;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.http.HttpServerResponse;
import jakarta.annotation.Priority;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.Provider;

/**
 * Sa-Token上下文过滤器
 * 在每个HTTP请求开始时设置Sa-Token上下文，请求结束时清理
 */
@Provider
@Priority(1000) // 高优先级，确保在其他过滤器之前执行
public class SaTokenContextFilter implements ContainerRequestFilter, ContainerResponseFilter {

    @Context
    HttpServerRequest request;

    @Context
    HttpServerResponse response;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        // 在请求开始时设置Sa-Token上下文
        if (request != null && response != null) {
            SaTokenConfiguration.QuarkusSaTokenContext.setContext(request, response);
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        // 在请求结束时清理Sa-Token上下文
        SaTokenConfiguration.QuarkusSaTokenContext.clearContext();
    }
}