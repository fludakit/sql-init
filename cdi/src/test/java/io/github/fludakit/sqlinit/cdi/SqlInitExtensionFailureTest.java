package io.github.fludakit.sqlinit.cdi;

import org.h2.jdbcx.JdbcDataSource;
import org.jboss.weld.environment.se.Weld;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that a migration failure is propagated from the extension observer instead of being swallowed.
 */
class SqlInitExtensionFailureTest {

    @Test
    void reportsMigrationFailuresFromObserver() {
        assertThrows(io.github.fludakit.sqlinit.SqlInitException.class, () -> {
            try (var container = new Weld()
                    .disableDiscovery()
                    .addExtension(new SqlInitExtension())
                    .addBeanClass(FailingDataSourceProducer.class)
                    .initialize()) {
                // Initialization must fail before the container is usable.
            }
        });
    }

    @ApplicationScoped
    static class FailingDataSourceProducer {

        @Produces
        @ApplicationScoped
        DataSource dataSource() {
            JdbcDataSource dataSource = new JdbcDataSource();
            dataSource.setURL("jdbc:h2:mem:sqlinit_failure;IFEXISTS=TRUE");
            dataSource.setUser("sa");
            return dataSource;
        }
    }
}
