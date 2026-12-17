package com.portfolio.master.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AppConfig {

    /** 現在日時の取得元。テストで時刻を固定できるようにBean化している。 */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
