package com.yapp.geulk.global.config;

import com.yapp.geulk.global.properties.S3Properties;
import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
@EnableConfigurationProperties(S3Properties.class)
public class S3Config {

    private static final Duration CALL_TIMEOUT = Duration.ofSeconds(5);

    @Bean
    public S3Client s3Client(S3Properties s3Properties) {
        return S3Client.builder()
                .region(Region.of(s3Properties.region()))
                .endpointOverride(s3Properties.endpoint())
                .forcePathStyle(hasCustomEndpoint(s3Properties))
                .credentialsProvider(createCredentialsProvider(s3Properties))
                .overrideConfiguration(configuration -> configuration.apiCallTimeout(CALL_TIMEOUT))
                .build();
    }

    @Bean
    public S3Presigner s3Presigner(S3Properties s3Properties) {
        S3Configuration pathStyleConfiguration = S3Configuration.builder()
                .pathStyleAccessEnabled(hasCustomEndpoint(s3Properties))
                .build();

        return S3Presigner.builder()
                .region(Region.of(s3Properties.region()))
                .endpointOverride(s3Properties.endpoint())
                .serviceConfiguration(pathStyleConfiguration)
                .credentialsProvider(createCredentialsProvider(s3Properties))
                .build();
    }

    private AwsCredentialsProvider createCredentialsProvider(S3Properties s3Properties) {
        if (hasCustomEndpoint(s3Properties)) {
            return StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local"));
        }
        return DefaultCredentialsProvider.builder().build();
    }

    private boolean hasCustomEndpoint(S3Properties s3Properties) {
        return s3Properties.endpoint() != null;
    }
}
