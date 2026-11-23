// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.config.database;


import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Configuration
public class DataSourceConfig {

    private static final String PRIMARY_DATASOURCE_PREFIX = "spring.primary.datasource";
    private static final String REPLICA_DATASOURCE_PREFIX = "spring.replica.datasource";

    @Autowired
    private Environment environment;

    @Bean
    @Primary
    public DataSource dataSource() {
        final RoutingDataSource routingDataSource = new RoutingDataSource();

        final DataSource primaryDataSource = buildDataSource("PrimaryHikariPool",
                PRIMARY_DATASOURCE_PREFIX);
        final DataSource replicaDataSource = buildDataSource("ReplicaHikariPool",
                REPLICA_DATASOURCE_PREFIX);

        final Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put(RoutingDataSource.Route.PRIMARY, primaryDataSource);
        targetDataSources.put(RoutingDataSource.Route.REPLICA, replicaDataSource);

        routingDataSource.setTargetDataSources(targetDataSources);
        routingDataSource.setDefaultTargetDataSource(primaryDataSource);

        return routingDataSource;
    }

    private DataSource buildDataSource(String poolName, String dataSourcePrefix) {
        final HikariConfig hikariConfig = new HikariConfig();

        hikariConfig.setPoolName(poolName);
        hikariConfig.setJdbcUrl(environment.getProperty(String.format("%s.url", dataSourcePrefix)));
        hikariConfig.setUsername(environment.getProperty(String.format("%s.username", dataSourcePrefix)));
        hikariConfig.setPassword(environment.getProperty(String.format("%s.password", dataSourcePrefix)));
        hikariConfig.setDriverClassName(environment.getProperty(String.format("%s.driver", dataSourcePrefix)));
        hikariConfig.setMaximumPoolSize(Integer.parseInt(
                environment.getProperty(String.format("%s.hikari.maximum-pool-size", dataSourcePrefix))));

        final Long maxLifeTime =
                getNullIfEmpty(environment.getProperty(String.format("%s.hikari.maxLifetime", dataSourcePrefix)));
        if (Objects.nonNull(maxLifeTime))
            hikariConfig.setMaxLifetime(maxLifeTime);

        final Long leakDetectionThreshold = getNullIfEmpty(
                environment.getProperty(String.format("%s.hikari.leakDetectionThreshold", dataSourcePrefix)));
        if (Objects.nonNull(leakDetectionThreshold))
            hikariConfig.setLeakDetectionThreshold(leakDetectionThreshold);

        final Long connectionTimeout =
                getNullIfEmpty(environment.getProperty(String.format("%s.hikari.connectionTimeout", dataSourcePrefix)));
        if (Objects.nonNull(connectionTimeout))
            hikariConfig.setConnectionTimeout(connectionTimeout);

        return new HikariDataSource(hikariConfig);
    }

    public static Long getNullIfEmpty(final String value) {
        if (StringUtils.hasText(value)) {
            try {
                return Long.parseLong(value);
            } catch (Exception e) {
                log.warn("Error parsing the value {} ", value);
            }
        }
        return null;
    }
}
