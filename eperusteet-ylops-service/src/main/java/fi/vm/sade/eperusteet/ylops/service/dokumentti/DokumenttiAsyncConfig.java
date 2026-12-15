package fi.vm.sade.eperusteet.ylops.service.dokumentti;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.Executor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.task.DelegatingSecurityContextAsyncTaskExecutor;

@Configuration
@EnableAsync
@Profile("!docker")
public class DokumenttiAsyncConfig implements AsyncConfigurer {

    private ThreadPoolTaskExecutor docExecutor;

    @PreDestroy
    public void shutdownDocExecutor() {
        if (docExecutor != null) {
            docExecutor.shutdown();
        }
    }
    private final Logger LOG = LoggerFactory.getLogger(DokumenttiAsyncConfig.class);

    @Override
    @Bean(name = "docTaskExecutor")
    public Executor getAsyncExecutor() {
        LOG.debug("Creating async document task executor");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(100);
        executor.initialize();
        docExecutor = executor;

        return new DelegatingSecurityContextAsyncTaskExecutor(executor);
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new DokumenttiExceptionHandler();
    }
}
