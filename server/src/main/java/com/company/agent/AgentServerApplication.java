package com.company.agent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 智能 Agent 平台后端服务启动类
 */
@SpringBootApplication
@MapperScan("com.company.agent.**.mapper")
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
@EnableAspectJAutoProxy
public class AgentServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentServerApplication.class, args);
        System.out.println("\n"
            + "============================================\n"
            + "  智能 Agent 平台后端服务启动成功\n"
            + "  API 文档: http://localhost:8080/doc.html\n"
            + "  H2 控制台: http://localhost:8080/h2-console\n"
            + "============================================\n");
    }
}
