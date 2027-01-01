package org.enterprise.expensereimbursement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer){
       configurer
               .usePathSegment(1)
               .addSupportedVersions("1.0")
               .setVersionRequired(true); // .setDefaultVersion is removed. It contradicts with .setVersionRequired
    }
}
