package com.midterm.uno.persistence;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.jdbc.ScriptRunner;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.File;
import java.io.InputStream;
import java.io.Reader;
import java.sql.Connection;
import java.util.Properties;

// Builds and caches the MyBatis SqlSessionFactory and creates the schema
// on first use.
// Connection settings are resolved at runtime - never hard-coded in game logic
// in this priority order:
// explicit overrides passed to #create(Properties) (used by tests),
// JVM system properties uno.db.url|user|password|driver,
// environment variables UNO_DB_URL|USER|PASSWORD|DRIVER,
// the non-secret defaults in db/database.properties.
public final class MyBatisSessionFactory {

    private static final String CONFIG_RESOURCE = "mybatis-config.xml";
    private static final String DEFAULTS_RESOURCE = "db/database.properties";
    private static final String SCHEMA_RESOURCE = "db/schema.sql";

    private static volatile SqlSessionFactory defaultFactory;

    private MyBatisSessionFactory() {
    }

// Lazily builds the shared factory backed by the configured database
    public static SqlSessionFactory getDefault() {
        SqlSessionFactory result = defaultFactory;
        if (result == null) {
            synchronized (MyBatisSessionFactory.class) {
                result = defaultFactory;
                if (result == null) {
                    result = create(new Properties());
                    defaultFactory = result;
                }
            }
        }
        return result;
    }


// Builds a fresh factory, applying overrides on top of the resolved
// connection settings, and ensures the schema exists. Tests use this with an
// isolated in-memory URL.
    public static SqlSessionFactory create(Properties overrides) {
        Properties props = resolveProperties(overrides);
        ensureParentDirectoryForFileUrl(props.getProperty("db.url"));

        SqlSessionFactory factory;
        try (InputStream config = Resources.getResourceAsStream(CONFIG_RESOURCE)) {
            factory = new SqlSessionFactoryBuilder().build(config, props);
        } catch (Exception e) {
            throw new PersistenceException("Failed to build MyBatis session factory", e);
        }

        initSchema(factory);
        return factory;
    }

// Runs schema.sql against the factory's datasource (idempotent: IF NOT EXISTS).
    private static void initSchema(SqlSessionFactory factory) {
        try (SqlSession session = factory.openSession();
             Reader schema = Resources.getResourceAsReader(SCHEMA_RESOURCE)) {
            Connection connection = session.getConnection();
            ScriptRunner runner = new ScriptRunner(connection);
            runner.setLogWriter(null);
            runner.setErrorLogWriter(null);
            runner.setStopOnError(true);
            runner.runScript(schema);
            session.commit();
        } catch (Exception e) {
            throw new PersistenceException("Failed to initialize database schema", e);
        }
    }

    private static Properties resolveProperties(Properties overrides) {
        Properties defaults = new Properties();
        try (InputStream in = Resources.getResourceAsStream(DEFAULTS_RESOURCE)) {
            defaults.load(in);
        } catch (Exception e) {
            throw new PersistenceException("Failed to load " + DEFAULTS_RESOURCE, e);
        }

        Properties props = new Properties();
        props.setProperty("db.driver",
                resolve(overrides, "db.driver", "uno.db.driver", "UNO_DB_DRIVER", defaults));
        props.setProperty("db.url",
                resolve(overrides, "db.url", "uno.db.url", "UNO_DB_URL", defaults));
        props.setProperty("db.username",
                resolve(overrides, "db.username", "uno.db.user", "UNO_DB_USER", defaults));
        props.setProperty("db.password",
                resolve(overrides, "db.password", "uno.db.password", "UNO_DB_PASSWORD", defaults));
        return props;
    }

    private static String resolve(Properties overrides, String key,
                                  String sysProp, String envVar, Properties defaults) {
        if (overrides.getProperty(key) != null) {
            return overrides.getProperty(key);
        }
        String sys = System.getProperty(sysProp);
        if (sys != null && !sys.isBlank()) {
            return sys;
        }
        String env = System.getenv(envVar);
        if (env != null && !env.isBlank()) {
            return env;
        }
        return defaults.getProperty(key, "");
    }

// H2 will not create missing parent directories for a file database
    private static void ensureParentDirectoryForFileUrl(String url) {
        if (url == null) {
            return;
        }
        int idx = url.indexOf("jdbc:h2:file:");
        if (idx < 0) {
            return;
        }
        String path = url.substring(idx + "jdbc:h2:file:".length());
        int semi = path.indexOf(';');
        if (semi >= 0) {
            path = path.substring(0, semi);
        }
        File parent = new File(path).getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

// Explicitly shuts down the database. For H2, this sends the SHUTDOWN
// command to ensure background threads (like AUTO_SERVER) are stopped.
    public static void shutdown() {
        if (defaultFactory == null) {
            return;
        }
        try (SqlSession session = defaultFactory.openSession();
             Connection conn = session.getConnection()) {
            conn.createStatement().execute("SHUTDOWN");
        } catch (Exception e) {

        }
    }
}
