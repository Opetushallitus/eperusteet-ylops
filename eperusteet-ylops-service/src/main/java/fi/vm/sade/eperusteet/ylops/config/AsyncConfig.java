package fi.vm.sade.eperusteet.ylops.config;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.task.DelegatingSecurityContextAsyncTaskExecutor;

@Configuration
@EnableAsync
@Profile("!test & !docker")
public class AsyncConfig  {

    private ThreadPoolTaskExecutor julkaisuExecutor;

    @PreDestroy
    public void shutdownJulkaisuExecutor() {
        if (julkaisuExecutor != null) {
            julkaisuExecutor.shutdown();
        }
    }

    @Bean(name = "julkaisuTaskExecutor")
    public Executor julkaisuTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.initialize();
        julkaisuExecutor = executor;

        return new DelegatingSecurityContextAsyncTaskExecutor(executor);
    }

}