
package com.bookmyshow.theatre.config;

import java.time.Duration;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder restClientBuilder() {

        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        return RestClient.builder()
                .requestFactory(requestFactory);
    }
}
/*
Understand the annotations
- @Configuration: Marks this class as a Spring configuration class.
- @Bean: Registers the RestClient builder in the Spring container.
- @LoadBalanced: Enables Eureka-based service discovery and load balancing for requests using service names.

Timeout Value	         Meaning
Connection	3 seconds	Maximum time to establish connection
Read	    5 seconds	Maximum time to wait for response
*/
