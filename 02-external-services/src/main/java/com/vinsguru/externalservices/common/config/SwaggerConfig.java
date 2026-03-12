package com.vinsguru.externalservices.common.config;


import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.config.ResourceHandlerRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2
public class SwaggerConfig implements WebFluxConfigurer {
    private static final Logger log = LoggerFactory.getLogger(SwaggerConfig.class);
    @Autowired
    private Environment environment;

    @Bean
    public Docket api() {
        log.info("************************************");
        log.info("Port              : {}", this.environment.getProperty("server.port"));
        log.info("************************************");
        return (new Docket(DocumentationType.SWAGGER_2)).select().apis(RequestHandlerSelectors.withClassAnnotation(RestController.class)).paths(PathSelectors.any()).build().apiInfo(this.apiInfo());
    }

    private ApiInfo apiInfo() {
        return new ApiInfo("Java Virtual Threads Course", "This page contains the API details for the external services to play with Virtual Threads.\nBy default It uses port <b>7070</b>.\nYou can change the port by running the application with parameter <code>java -jar external-services.jar --server.port=7070</code>\nEach API is intentionally setup to delay the response by <b>1000</b> milli-seconds.\n", "1.0", (String)null, new Contact("vinsguru", "https://vinsguru.com", ""), (String)null, (String)null, Collections.emptyList());
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(new String[]{"/swagger-ui.html**"}).addResourceLocations(new String[]{"classpath:/resources/swagger-ui.html"});
    }
}
