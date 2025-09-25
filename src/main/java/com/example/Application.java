package com.example;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.StartupEvent;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.enterprise.event.Observes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@QuarkusMain
public class Application implements QuarkusApplication {

    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    public static void main(String... args) {
        Quarkus.run(Application.class, args);
    }

    @Override
    public int run(String... args) throws Exception {
        Quarkus.waitForExit();
        return 0;
    }

    /**
     * 应用启动完成后的欢迎信息
     */
    void onStart(@Observes StartupEvent ev) {
        logger.info("🎉 TODO 管理系统启动完成！");
        logger.info("📖 使用指南：");
        logger.info("   • 访问 http://localhost:8080 查看应用首页");
        logger.info("   • 访问 http://localhost:8080/swagger-ui 查看 API 文档");
        logger.info("   • 访问 http://localhost:8080/h2-console 管理数据库");
        logger.info("💻 开发模式已启用，代码修改将自动重载");
    }
}