package io.github.fludakit.sqlinit.cdi;

import io.github.fludakit.sqlinit.DbMigrator;
import io.github.fludakit.sqlinit.SqlInitConfig;
import io.github.fludakit.sqlinit.resource.ResourceResolver;
import io.github.fludakit.sqlinit.resource.ResourceResolverRegistry;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sql.DataSource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.spi.BeanManager;
import jakarta.enterprise.inject.spi.Extension;

/**
 * Portable CDI extension that applies the configured SQL migrations during deployment.
 *
 * <p>The migrator runs from {@link Initialized(ApplicationScoped.class)}, i.e. after the application
 * scope has been initialized and all {@code @ApplicationScoped} beans (including DataSource producers)
 * are ready. This ensures the {@link DataSource} is available, avoiding the container-specific timing
 * of the {@code Startup} CDI event and the {@code AfterDeploymentValidation} event (on GlassFish,
 * {@code @Resource} injection into DataSource producers is not yet complete at that point).</p>
 *
 * <p>The {@link DataSource} is resolved by preferring one qualified with {@link SqlInit} and falling
 * back to the default unqualified bean. Any user-provided {@link ResourceResolver} bean whose
 * {@link ResourceResolver#protocol()} is set is registered so migrations can be loaded from
 * additional protocols. A user-provided {@link SqlInitConfig} bean is used when resolvable; otherwise
 * the defaults are applied.</p>
 */
public class SqlInitExtension implements Extension {

    private static final Logger LOGGER = Logger.getLogger(SqlInitExtension.class.getName());

    /**
     * Runs the migrations once the application scope has been initialized and all beans are ready.
     *
     * @param event       the container lifecycle event
     * @param beanManager the bean manager, injected by the container into this observer
     */
    public void onApplicationInitialized(@Observes @Initialized(ApplicationScoped.class) Object event, BeanManager beanManager) {
        try {
            Instance<Object> beans = beanManager.createInstance();
            DataSource dataSource = resolveDataSource(beans);
            if (dataSource == null) {
                LOGGER.warning("No DataSource bean found, skipping SQL script initialization");
                return;
            }
            SqlInitConfig config = resolveConfig(beans);
            new DbMigrator(dataSource, config, resourceResolver(beans)).migrate();
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "SQL script initialization failed", e);
            throw e;
        }
    }

    private DataSource resolveDataSource(Instance<Object> beans) {
        Instance<DataSource> qualified = beans.select(DataSource.class, SqlInit.Literal.INSTANCE);
        if (!qualified.isUnsatisfied()) {
            LOGGER.fine("Initializing the @SqlInit qualified DataSource");
            return qualified.get();
        }
        Instance<DataSource> unqualified = beans.select(DataSource.class);
        return unqualified.isUnsatisfied() ? null : unqualified.get();
    }

    private SqlInitConfig resolveConfig(Instance<Object> beans) {
        Instance<SqlInitConfig> configs = beans.select(SqlInitConfig.class);
        if (!configs.isResolvable()) {
            return SqlInitConfig.defaults();
        }
        try {
            return configs.get();
        } catch (RuntimeException e) {
            LOGGER.warning("Unable to instantiate SqlInitConfig bean, falling back to defaults: "
                    + e.getMessage());
            return SqlInitConfig.defaults();
        }
    }

    private ResourceResolver resourceResolver(Instance<Object> beans) {
        ResourceResolverRegistry registry = new ResourceResolverRegistry();
        for (ResourceResolver resolver : beans.select(ResourceResolver.class)) {
            if (resolver.protocol() != null) {
                registry.register(resolver.protocol(), resolver);
            }
        }
        return registry;
    }
}
