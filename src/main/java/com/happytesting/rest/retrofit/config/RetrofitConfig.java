package com.happytesting.rest.retrofit.config;

import static com.happytesting.spring.util.qualifiers.JacksonObjectMappers.LOWER_CAMEL_CASE;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.happytesting.rest.retrofit.config.auth.interceptor.AuthSessionInterceptor;
import com.happytesting.rest.retrofit.config.factory.RetrofitFactory;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import retrofit2.Retrofit;

@Configuration
public class RetrofitConfig extends RetrofitFactory {

    @Value("${happytesting.rest.sales-force.base-url}")
    private String salesForceBaseUrl;

    @Value("${happytesting.rest.usage-hub.base-url}")
    private String baseUrl;

    private Retrofit retrofit;

    @Autowired
    public RetrofitConfig(@Qualifier(LOWER_CAMEL_CASE) ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @PostConstruct
    public void buildRetrofit() {
        this.retrofit = new Builder(baseUrl)
                .defaultJsonApplication()
                .withSessionBearer()
                .build();
    }

    @Bean
    public SalesForceController getSalesForceController() {
        return new Builder(salesForceBaseUrl)
                .defaultJsonApplication()
                .addInterceptor(AuthSessionInterceptor.create())
                .build()
                .create(SalesForceController.class);
    }

    @Bean
    public ActuatorController getActuatorController() {
        return retrofit.create(ActuatorController.class);
    }
}
