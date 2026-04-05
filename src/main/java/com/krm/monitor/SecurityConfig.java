package com.krm.monitor;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/**/*.html", "/**/*.css", "/**/*.js", "/**/*.png", "/**/*.jpg", "/**/*.jpeg", "/**/*.gif", "/**/*.svg", "/**/*.ico").permitAll()
                .antMatchers("/static/**", "/css/**", "/js/**", "/images/**", "/webfonts/**").permitAll()
                .antMatchers("/login", "/framework").permitAll()
                .antMatchers("/dbmanager/**").permitAll()
                .anyRequest().authenticated()
                .and()
            .formLogin()
                .loginPage("/login")
                .defaultSuccessUrl("/framework", true)
                .permitAll()
                .and()
            .csrf()
                .disable()
            .headers()
                .frameOptions()
                .disable()
                .and()
            .logout()
                .permitAll();
    }
}
