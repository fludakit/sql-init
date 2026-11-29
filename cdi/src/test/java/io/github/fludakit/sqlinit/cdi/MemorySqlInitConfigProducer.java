package io.github.fludakit.sqlinit.cdi;

import io.github.fludakit.sqlinit.SqlInitConfig;

import java.util.List;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

/**
 * Points the migrator at the {@code memory:} protocol so custom resolver registration can be
 * observed.
 */
@ApplicationScoped
public class MemorySqlInitConfigProducer {

    @Produces
    @ApplicationScoped
    public SqlInitConfig config() {
        return SqlInitConfig.builder()
                .scriptLocations(List.of("memory:migrations"))
                .build();
    }
}
