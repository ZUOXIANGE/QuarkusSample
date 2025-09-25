package com.example.config;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.context.SaTokenContext;
import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.context.model.SaResponse;
import cn.dev33.satoken.context.model.SaStorage;
import cn.dev33.satoken.dao.SaTokenDaoDefaultImpl;
import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.http.HttpServerResponse;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.*;

/**
 * Sa-Token配置
 */
@ApplicationScoped
public class SaTokenConfiguration {
    
    @ConfigProperty(name = "sa-token.token-name", defaultValue = "Authorization")
    String tokenName;
    
    @ConfigProperty(name = "sa-token.timeout", defaultValue = "2592000")
    long timeout;
    
    @ConfigProperty(name = "sa-token.activity-timeout", defaultValue = "-1")
    long activityTimeout;
    
    @ConfigProperty(name = "sa-token.is-concurrent", defaultValue = "true")
    boolean isConcurrent;
    
    @ConfigProperty(name = "sa-token.is-share", defaultValue = "true")
    boolean isShare;
    
    @ConfigProperty(name = "sa-token.token-style", defaultValue = "uuid")
    String tokenStyle;
    
    @ConfigProperty(name = "sa-token.is-log", defaultValue = "false")
    boolean isLog;
    
    @PostConstruct
    public void init() {
        // 初始化Sa-Token配置
        SaTokenConfig config = new SaTokenConfig();
        config.setTokenName(tokenName);
        config.setTimeout(timeout);
        config.setActivityTimeout(activityTimeout);
        config.setIsConcurrent(isConcurrent);
        config.setIsShare(isShare);
        config.setTokenStyle(tokenStyle);
        config.setIsLog(isLog);
        
        // 设置Sa-Token上下文
        SaTokenContext context = new QuarkusSaTokenContext();
        
        // 初始化Sa-Token管理器
        SaManager.setConfig(config);
        SaManager.setSaTokenDao(new SaTokenDaoDefaultImpl());
        SaManager.setSaTokenContext(context);
    }
    
    /**
     * Quarkus适配的Sa-Token上下文实现
     */
    public static class QuarkusSaTokenContext implements SaTokenContext {
        
        // 使用ThreadLocal存储当前请求的上下文信息
        private static final ThreadLocal<Map<String, Object>> contextHolder = new ThreadLocal<>();
        
        public static void setContext(HttpServerRequest request, HttpServerResponse response) {
            Map<String, Object> context = new HashMap<>();
            context.put("request", request);
            context.put("response", response);
            context.put("storage", new HashMap<String, Object>());
            contextHolder.set(context);
        }
        
        public static void clearContext() {
            contextHolder.remove();
        }
        
        @Override
        public SaRequest getRequest() {
            return new SaRequest() {
                @Override
                public Object getSource() {
                    Map<String, Object> context = contextHolder.get();
                    return context != null ? context.get("request") : null;
                }

                @Override
                public String getParam(String name) {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerRequest request = (HttpServerRequest) context.get("request");
                        if (request != null) {
                            return request.getParam(name);
                        }
                    }
                    return null;
                }

                @Override
                public List<String> getParamNames() {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerRequest request = (HttpServerRequest) context.get("request");
                        if (request != null) {
                            return new ArrayList<>(request.params().names());
                        }
                    }
                    return new ArrayList<>();
                }

                @Override
                public Map<String, String> getParamMap() {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerRequest request = (HttpServerRequest) context.get("request");
                        if (request != null) {
                            Map<String, String> paramMap = new HashMap<>();
                            request.params().forEach(entry -> paramMap.put(entry.getKey(), entry.getValue()));
                            return paramMap;
                        }
                    }
                    return new HashMap<>();
                }

                @Override
                public String getHeader(String name) {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerRequest request = (HttpServerRequest) context.get("request");
                        if (request != null) {
                            return request.getHeader(name);
                        }
                    }
                    return null;
                }

                @Override
                public String getCookieValue(String name) {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerRequest request = (HttpServerRequest) context.get("request");
                        if (request != null && request.getCookie(name) != null) {
                            return request.getCookie(name).getValue();
                        }
                    }
                    return null;
                }

                @Override
                public String getRequestPath() {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerRequest request = (HttpServerRequest) context.get("request");
                        if (request != null) {
                            return request.path();
                        }
                    }
                    return "";
                }

                @Override
                public String getUrl() {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerRequest request = (HttpServerRequest) context.get("request");
                        if (request != null) {
                            return request.absoluteURI();
                        }
                    }
                    return "";
                }

                @Override
                public String getMethod() {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerRequest request = (HttpServerRequest) context.get("request");
                        if (request != null) {
                            return request.method().name();
                        }
                    }
                    return "GET";
                }

                @Override
                public Object forward(String path) {
                    return null;
                }
            };
        }

        @Override
        public SaResponse getResponse() {
            return new SaResponse() {
                @Override
                public Object getSource() {
                    Map<String, Object> context = contextHolder.get();
                    return context != null ? context.get("response") : null;
                }

                @Override
                public SaResponse setStatus(int status) {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerResponse response = (HttpServerResponse) context.get("response");
                        if (response != null) {
                            response.setStatusCode(status);
                        }
                    }
                    return this;
                }

                @Override
                public SaResponse setHeader(String name, String value) {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerResponse response = (HttpServerResponse) context.get("response");
                        if (response != null) {
                            response.putHeader(name, value);
                        }
                    }
                    return this;
                }

                @Override
                public SaResponse addHeader(String name, String value) {
                    return setHeader(name, value);
                }

                @Override
                public Object redirect(String url) {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        HttpServerResponse response = (HttpServerResponse) context.get("response");
                        if (response != null) {
                            response.setStatusCode(302);
                            response.putHeader("Location", url);
                        }
                    }
                    return null;
                }
            };
        }

        @Override
        public SaStorage getStorage() {
            return new SaStorage() {
                @SuppressWarnings("unchecked")
                private Map<String, Object> getStorageMap() {
                    Map<String, Object> context = contextHolder.get();
                    if (context != null) {
                        return (Map<String, Object>) context.get("storage");
                    }
                    return new HashMap<>();
                }

                @Override
                public Object getSource() {
                    return getStorageMap();
                }

                @Override
                public SaStorage set(String key, Object value) {
                    getStorageMap().put(key, value);
                    return this;
                }

                @Override
                public Object get(String key) {
                    return getStorageMap().get(key);
                }

                @Override
                public SaStorage delete(String key) {
                    getStorageMap().remove(key);
                    return this;
                }
            };
        }

        @Override
        public boolean matchPath(String pattern, String path) {
            return false;
        }

        @Override
        public boolean isValid() {
            return contextHolder.get() != null;
        }
    }
}