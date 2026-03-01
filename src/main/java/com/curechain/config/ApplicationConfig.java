package com.curechain.config;

import com.curechain.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.client.RestTemplate;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {

    private final UserRepository userRepository;

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    /** RestTemplate used by IpfsServiceImpl to call Pinata cloud API. */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    /** ObjectMapper for parsing Pinata JSON responses. */
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
