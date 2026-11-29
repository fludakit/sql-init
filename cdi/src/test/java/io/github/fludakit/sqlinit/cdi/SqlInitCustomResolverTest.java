package io.github.fludakit.sqlinit.cdi;

import org.jboss.weld.junit5.WeldInitiator;
import org.jboss.weld.junit5.WeldJunit5Extension;
import org.jboss.weld.junit5.WeldSetup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(WeldJunit5Extension.class)
class SqlInitCustomResolverTest {

    @WeldSetup
    WeldInitiator setup = WeldInitiator
            .from(SqlInitExtension.class, FallbackDataSourceProducer.class,
                    MemoryResourceResolver.class, MemorySqlInitConfigProducer.class)
            .build();

    @Test
    void registersCustomResolvers() {
        // The memory: protocol is only reachable through the extension's registry, so a dispatch
        // to it proves the resolver bean was registered before the migration ran.
        assertTrue(MemoryResourceResolver.invocations() > 0);
    }
}
