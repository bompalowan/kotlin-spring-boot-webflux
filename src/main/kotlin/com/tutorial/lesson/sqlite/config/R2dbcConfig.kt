package com.tutorial.lesson.sqlite.config

import io.r2dbc.pool.ConnectionPool
import io.r2dbc.pool.ConnectionPoolConfiguration
import io.r2dbc.spi.ConnectionFactories
import io.r2dbc.spi.ConnectionFactory
import io.r2dbc.spi.ConnectionFactoryOptions
import org.springframework.boot.autoconfigure.r2dbc.R2dbcProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.r2dbc.config.AbstractR2dbcConfiguration
import org.springframework.r2dbc.core.DatabaseClient
import java.time.Duration

/**
 * R2DBC configuration for H2 database in file mode (SQLite-like behavior).
 * Lesson 3: Demonstrates connection pooling and configuration for R2DBC.
 *
 * Note: Using H2 in file mode provides SQLite-like persistence behavior
 * while avoiding dependency resolution issues with r2dbc-sqlite driver.
 */
@Configuration
class R2dbcConfig(
    private val r2dbcProperties: R2dbcProperties
) : AbstractR2dbcConfiguration() {

    /**
     * Create the connection factory for H2 in file mode.
     * R2DBC uses a connection URL format similar to JDBC.
     *
     * H2 file mode URL: r2dbc:h2:file:///path/to/database
     */
    @Bean
    override fun connectionFactory(): ConnectionFactory {
        // Create the base connection factory from Spring's R2DBC properties
        val connectionFactory = ConnectionFactories.get(
            ConnectionFactoryOptions.builder()
                .option(ConnectionFactoryOptions.DRIVER, "h2")
                .option(ConnectionFactoryOptions.PROTOCOL, "file")
                .option(ConnectionFactoryOptions.DATABASE, r2dbcProperties.name ?: "./data/products")
                .build()
        )

        // Wrap in a connection pool for better performance
        val poolConfig = ConnectionPoolConfiguration.builder(connectionFactory)
            .maxSize(10) // Maximum connections in the pool
            .initialSize(2) // Initial connections to create
            .maxIdleTime(Duration.ofMinutes(30)) // How long idle connections stay open
            .maxLifeTime(Duration.ofMinutes(60)) // Maximum lifetime of a connection
            .acquireRetry(3) // Retry acquiring connection if it fails
            .build()

        return ConnectionPool(poolConfig)
    }
}
