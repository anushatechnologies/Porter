package com.anushaporter.backend.config;

import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;

@Configuration
public class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);

    @Value("${spring.datasource.url:}")
    private String configuredUrl;

    @Value("${spring.datasource.driver-class-name:}")
    private String configuredDriver;

    @Value("${spring.datasource.username:${POSTGRES_USERNAME:postgres}}")
    private String configuredUsername;

    @Value("${spring.datasource.password:${POSTGRES_PASSWORD:}}")
    private String configuredPassword;

    @Bean
    @Primary
    public DataSource dataSource() {

        String rawUrl = configuredUrl != null
                ? configuredUrl.trim()
                : "";

        String url;
        boolean usingH2Fallback = false;

        /*
         * Database URL
         */
        if (!StringUtils.hasText(rawUrl)) {

            usingH2Fallback = true;
            url = "jdbc:h2:file:./data/anushadb;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE;MODE=PostgreSQL";

            log.warn(
                    "No database URL found. Using H2 (PostgreSQL mode) fallback: {}",
                    url);

        } else {

            url = rawUrl;

            /*
             * Add jdbc prefix if required (defaults to PostgreSQL)
             */
            if (!url.startsWith("jdbc:")) {

                if (url.contains("3306")
                        || url.toLowerCase().contains("mysql")) {

                    url = "jdbc:mysql://" + url;

                } else {

                    url = "jdbc:postgresql://" + url;
                }
            }

            /*
             * Add database name if missing
             */
            if (url.startsWith("jdbc:postgresql://")) {

                String pgPart = url.substring("jdbc:postgresql://".length());
                String hostAndPath = pgPart.contains("?")
                        ? pgPart.substring(0, pgPart.indexOf("?"))
                        : pgPart;

                if (!hostAndPath.contains("/")) {
                    if (url.contains("?")) {
                        int qIdx = url.indexOf("?");
                        url = url.substring(0, qIdx) + "/anushadb" + url.substring(qIdx);
                    } else {
                        url = url + "/anushadb";
                    }
                }

                /*
                 * PostgreSQL SSL parameter for remote hosts (e.g., Supabase / cloud Postgres)
                 */
                boolean isLocalHost = hostAndPath.startsWith("localhost")
                        || hostAndPath.startsWith("127.0.0.1");
                if (!isLocalHost && !url.contains("sslmode=")) {
                    url = url + (url.contains("?") ? "&" : "?") + "sslmode=require";
                }
            }

            log.info(
                    "Configuring primary DataSource with URL: {}",
                    url);
        }

        /*
         * Create Hikari DataSource
         */
        HikariDataSource dataSource = new HikariDataSource();

        dataSource.setJdbcUrl(url);

        /*
         * IMPORTANT:
         * Select driver based on JDBC URL.
         *
         * Never allow H2 driver to be used with PostgreSQL URL.
         */
        if (url.startsWith("jdbc:postgresql:")) {

            dataSource.setDriverClassName(
                    "org.postgresql.Driver");

            log.info(
                    "Using PostgreSQL JDBC driver: org.postgresql.Driver");

        } else if (url.startsWith("jdbc:h2:")) {

            dataSource.setDriverClassName(
                    "org.h2.Driver");

            log.info(
                    "Using H2 JDBC driver");

        } else if (url.startsWith("jdbc:mysql:")) {

            throw new IllegalStateException(
                    "MySQL JDBC URL detected, but this application is configured for PostgreSQL. Update POSTGRES_URL to jdbc:postgresql://...: " + url);

        } else {

            throw new IllegalStateException(
                    "Unsupported database URL: " + url);
        }

        /*
         * Username / password
         */
        if (usingH2Fallback) {
            dataSource.setUsername("sa");
            dataSource.setPassword("");
        } else {
            dataSource.setUsername(
                    StringUtils.hasText(configuredUsername)
                            ? configuredUsername.trim()
                            : "postgres");

            dataSource.setPassword(
                    configuredPassword != null
                            ? configuredPassword
                            : "");
        }

        /*
         * Hikari settings
         */
        dataSource.setMaximumPoolSize(10);
        dataSource.setMinimumIdle(2);
        dataSource.setConnectionTimeout(20000);
        dataSource.setIdleTimeout(300000);
        dataSource.setMaxLifetime(600000);

        return dataSource;
    }
}