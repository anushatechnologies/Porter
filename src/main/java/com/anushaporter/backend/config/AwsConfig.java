package com.anushaporter.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

@Configuration
public class AwsConfig {

    private static final Logger log = LoggerFactory.getLogger(AwsConfig.class);

    @Value("${aws.s3.region:ap-south-2}")
    private String configuredRegion;

    @Value("${aws.s3.endpoint:}")
    private String configuredEndpoint;

    @Value("${aws.s3.access-key:}")
    private String configuredAccessKey;

    @Value("${aws.s3.secret-key:}")
    private String configuredSecretKey;

    @Value("${aws.s3.path-style-access:true}")
    private boolean pathStyleAccess;

    private Region resolveRegion() {
        String regionStr = configuredRegion;
        if (regionStr == null || regionStr.isBlank()) {
            regionStr = System.getenv("S3_REGION");
        }
        if (regionStr == null || regionStr.isBlank()) {
            regionStr = System.getenv("AWS_REGION");
        }
        if (regionStr == null || regionStr.isBlank()) {
            regionStr = System.getProperty("aws.region", "ap-south-2");
        }
        return Region.of(regionStr.trim());
    }

    private AwsCredentialsProvider resolveCredentialsProvider() {
        if (configuredAccessKey != null && !configuredAccessKey.isBlank()
                && configuredSecretKey != null && !configuredSecretKey.isBlank()) {
            return StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(configuredAccessKey.trim(), configuredSecretKey.trim())
            );
        }
        return DefaultCredentialsProvider.create();
    }

    private String resolveEndpoint() {
        if (configuredEndpoint != null && !configuredEndpoint.isBlank()) {
            return configuredEndpoint.trim();
        }
        String envEndpoint = System.getenv("S3_ENDPOINT");
        return (envEndpoint != null && !envEndpoint.isBlank()) ? envEndpoint.trim() : null;
    }

    @Bean
    public S3Client s3Client() {
        Region region = resolveRegion();
        AwsCredentialsProvider credentialsProvider = resolveCredentialsProvider();
        String endpoint = resolveEndpoint();

        S3ClientBuilder builder = S3Client.builder()
                .region(region)
                .credentialsProvider(credentialsProvider);

        if (endpoint != null) {
            builder.endpointOverride(URI.create(endpoint))
                    .forcePathStyle(pathStyleAccess);
            log.info("Configured S3Client with custom S3 endpoint (region={}, pathStyle={}): {}",
                    region.id(), pathStyleAccess, endpoint);
        } else {
            log.info("Configured S3Client for default AWS S3 (region={})", region.id());
        }

        return builder.build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        Region region = resolveRegion();
        AwsCredentialsProvider credentialsProvider = resolveCredentialsProvider();
        String endpoint = resolveEndpoint();

        try {
            S3Presigner.Builder builder = S3Presigner.builder()
                    .region(region)
                    .credentialsProvider(credentialsProvider);

            if (endpoint != null) {
                builder.endpointOverride(URI.create(endpoint))
                        .serviceConfiguration(S3Configuration.builder()
                                .pathStyleAccessEnabled(pathStyleAccess)
                                .build());
            }

            return builder.build();
        } catch (Exception e) {
            log.warn("Could not initialize S3Presigner: {}", e.getMessage());
            return null;
        }
    }
}
