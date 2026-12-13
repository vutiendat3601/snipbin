package vn.io.vutiendat3601.snipbin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
public class SecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /* #: Local configuration */
  @Profile("local")
  @Bean
  UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
    var user =
        User.builder()
            .username("user")
            .password(passwordEncoder.encode("123456Aa@"))
            .roles("USER")
            .build();

    var admin =
        User.builder()
            .username("admin")
            .password(passwordEncoder.encode("123456Aa@"))
            .roles("ADMIN")
            .build();

    return new InMemoryUserDetailsManager(user, admin);
  }

  @Profile("local")
  @Bean
  SecurityFilterChain securityFilterChain(
      HttpSecurity http, CorsConfigurationSource corsConfigSource) {
    http.authorizeHttpRequests(req -> req.anyRequest().permitAll());
    http.csrf(csrf -> csrf.disable());
    http.httpBasic(Customizer.withDefaults());
    http.cors(cors -> cors.configurationSource(corsConfigSource));
    return http.build();
  }

  @Profile("local")
  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    return request -> {
      var corsConfig = new CorsConfiguration();
      corsConfig.addAllowedOrigin("*");
      corsConfig.addAllowedMethod("*");
      corsConfig.addAllowedHeader("*");
      return corsConfig;
    };
  }
  /* # Local configuration */
}
