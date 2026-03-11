package com.smartlearning.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for file storage.
 * Supports both local and cloud storage options.
 */
@Configuration
@ConfigurationProperties(prefix = "app.storage")
public class StorageConfig {

    private String type = "local"; // local or cloud
    private CloudConfig cloud = new CloudConfig();

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public CloudConfig getCloud() {
        return cloud;
    }

    public void setCloud(CloudConfig cloud) {
        this.cloud = cloud;
    }

    public static class CloudConfig {
        private String provider = "aws"; // aws, gcp, azure
        private String bucket;
        private String region;
        private String accessKey;
        private String secretKey;

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public String getBucket() {
            return bucket;
        }

        public void setBucket(String bucket) {
            this.bucket = bucket;
        }

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public String getAccessKey() {
            return accessKey;
        }

        public void setAccessKey(String accessKey) {
            this.accessKey = accessKey;
        }

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }
    }
}
