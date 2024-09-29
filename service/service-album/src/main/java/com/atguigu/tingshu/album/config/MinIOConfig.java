package com.atguigu.tingshu.album.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinIOConfig {

    @Autowired
    private MinioConstantProperties props;
    @Bean
    public MinioClient minioClient(){
        return MinioClient.builder()
                .endpoint(props.getEndpointUrl())
                .credentials(props.getAccessKey(), props.getSecreKey())
                .build();
    }
}
