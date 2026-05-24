package org.beaconfire.application.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    /**
     * @LoadBalanced  — 让 RestTemplate 通过 Eureka 服务名解析地址（如 "http://Employee/..."）
     * HttpComponentsClientHttpRequestFactory — 使用 Apache HttpClient，
     *   避免 Java 原生 HttpURLConnection 不支持 PATCH 方法的问题
     *   （httpclient 已由 AWS SDK 传递依赖引入，无需额外添加）
     */
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate(new HttpComponentsClientHttpRequestFactory());
    }
}
