package com.example.dataquality.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.config.MeterFilter;
import io.micrometer.core.instrument.distribution.DistributionStatisticConfig;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfiguration {

    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config()
                .commonTags("application", "data-quality-platform")
                .commonTags("version", "1.0.0")
                .commonTags("environment", "development")
                .meterFilter(MeterFilter.deny(id -> {
                    String uri = id.getTag("uri");
                    return uri != null && uri.startsWith("/actuator");
                }))
                .meterFilter(new MeterFilter() {
                    @Override
                    public DistributionStatisticConfig configure(io.micrometer.core.instrument.Meter.Id id,
                                                                 DistributionStatisticConfig config) {
                        String name = id.getName();
                        if (name.contains("data_quality") ||
                                name.contains("profiling") ||
                                name.contains("cleaning") ||
                                name.contains("validation")) {
                            return DistributionStatisticConfig.builder()
                                    .percentiles(0.5, 0.75, 0.9, 0.95, 0.99)
                                    .serviceLevelObjectives(0.1, 0.5, 1.0, 2.0, 5.0)
                                    .build();
                        }
                        return config;
                    }
                });
    }
}
