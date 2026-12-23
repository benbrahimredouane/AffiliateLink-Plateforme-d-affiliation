package com.affiliatelink.affiliate.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class AffiliatePropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class);

    @Test
    void shouldUseDefaultBusinessValues() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();

            AffiliateProperties properties = context.getBean(AffiliateProperties.class);
            assertThat(properties.getAttributionWindowDays()).isEqualTo(30);
            assertThat(properties.getClickDeduplicationMinutes()).isEqualTo(10);
            assertThat(properties.getPostbackRequestsPerMinute()).isEqualTo(5);
        });
    }

    @Test
    void shouldAllowOverridingBusinessValues() {
        contextRunner
                .withPropertyValues(
                        "app.affiliate.attribution-window-days=45",
                        "app.affiliate.click-deduplication-minutes=15",
                        "app.affiliate.postback-requests-per-minute=8"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();

                    AffiliateProperties properties = context.getBean(AffiliateProperties.class);
                    assertThat(properties.getAttributionWindowDays()).isEqualTo(45);
                    assertThat(properties.getClickDeduplicationMinutes()).isEqualTo(15);
                    assertThat(properties.getPostbackRequestsPerMinute()).isEqualTo(8);
                });
    }

    @Test
    void shouldRejectInvalidAttributionWindowAtStartup() {
        contextRunner.withPropertyValues("app.affiliate.attribution-window-days=0")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasStackTraceContaining(
                            "app.affiliate.attribution-window-days must be at least 1");
                });
    }

    @Test
    void shouldRejectInvalidClickDeduplicationPeriodAtStartup() {
        contextRunner.withPropertyValues("app.affiliate.click-deduplication-minutes=0")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasStackTraceContaining(
                            "app.affiliate.click-deduplication-minutes must be at least 1");
                });
    }

    @Test
    void shouldRejectInvalidPostbackLimitAtStartup() {
        contextRunner.withPropertyValues("app.affiliate.postback-requests-per-minute=0")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasStackTraceContaining(
                            "app.affiliate.postback-requests-per-minute must be at least 1");
                });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(AffiliateProperties.class)
    static class TestConfiguration {
    }
}
