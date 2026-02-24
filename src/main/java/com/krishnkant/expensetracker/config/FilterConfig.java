package com.krishnkant.expensetracker.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krishnkant.expensetracker.filter.BasicAuthFilter;
import com.krishnkant.expensetracker.repository.UserRepository;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration // Tells Spring: This class defines beans.
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<BasicAuthFilter> basicAuthFilter(
            UserRepository userRepository,
            ObjectMapper objectMapper,
            BCryptPasswordEncoder passwordEncoder) {

        FilterRegistrationBean<BasicAuthFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new BasicAuthFilter(userRepository, objectMapper, passwordEncoder));
        registrationBean.addUrlPatterns("/api/*");
        return registrationBean;
    }
}