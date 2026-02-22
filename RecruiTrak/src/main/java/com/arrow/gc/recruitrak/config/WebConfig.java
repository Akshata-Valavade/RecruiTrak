
package com.arrow.gc.recruitrak.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration

public class WebConfig implements WebMvcConfigurer {
	
    @Value("${allowed.origins}")
    private String[] allowedOrigins;


	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**")
				.allowedOrigins(allowedOrigins)
				.allowedMethods("OPTIONS","GET","POST","PUT","PATCH","DELETE")
				.allowedHeaders("*")
                .allowCredentials(true)
                .exposedHeaders("Content-Disposition");;
				
				
			}
		};
	}
	
	
	
}
