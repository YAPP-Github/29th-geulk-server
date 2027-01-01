package com.yapp.geulk;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

@TestConfiguration(proxyBeanMethods = false)
public class S3MockConfiguration {

    private static final int PORT = 9090;

    @Bean
    GenericContainer<?> s3MockContainer(@Value("${s3.bucket}") String bucket) {
        return new GenericContainer<>("adobe/s3mock:5.2.3")
                .withEnv("COM_ADOBE_TESTING_S3MOCK_STORE_INITIAL_BUCKETS", bucket)
                .withExposedPorts(PORT)
                .waitingFor(Wait.forHttp("/favicon.ico").forPort(PORT));
    }

    @Bean
    DynamicPropertyRegistrar s3EndpointRegistrar(GenericContainer<?> s3MockContainer) {
        return registry -> registry.add(
                "s3.endpoint",
                () -> "http://%s:%d".formatted(s3MockContainer.getHost(), s3MockContainer.getMappedPort(PORT))
        );
    }
}
