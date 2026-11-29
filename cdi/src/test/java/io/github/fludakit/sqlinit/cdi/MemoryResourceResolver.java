package io.github.fludakit.sqlinit.cdi;

import io.github.fludakit.sqlinit.resource.Resource;
import io.github.fludakit.sqlinit.resource.ResourceResolver;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * A test {@link ResourceResolver} that claims the {@code memory:} protocol and records when the
 * migrator dispatches to it.
 */
@ApplicationScoped
public class MemoryResourceResolver implements ResourceResolver {

    private static final AtomicInteger INVOCATIONS = new AtomicInteger();

    /**
     * @return the number of times the migrator has asked this resolver for resources
     */
    public static int invocations() {
        return INVOCATIONS.get();
    }

    @Override
    public String protocol() {
        return "memory";
    }

    @Override
    public Resource getResource(String location) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Resource> getResources(String pattern) {
        INVOCATIONS.incrementAndGet();
        return List.of();
    }
}
