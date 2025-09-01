package com.happytesting.aws.snowflake.config;

import java.io.IOException;
import java.util.Properties;

import javax.sql.DataSource;

import com.happytesting.aws.client.secret.SecretValueProvider;
import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.pkcs.PKCSException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.config.BootstrapMode;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.TransactionManager;

@Slf4j
@Configuration
@EnableJpaRepositories(transactionManagerRef = "snowflakeTransactionManager",
        entityManagerFactoryRef = "snowflakeEntityManagerFactory",
        bootstrapMode = BootstrapMode.LAZY)
public class SnowflakeConfig extends AbstractDatabaseConfig {

    private static final String SNOWFLAKE_ENTITY_PACKAGE = "com.happytesting.aws.snowflake.odp.entity";
    private static final String SNOWFLAKE_JDBC_URL_TEMPLATE = "jdbc:snowflake://%s";

    @Bean
    public DataSource snowflakeDataSource(SecretValueProvider secretValueProvider)
            throws IOException, OperatorCreationException, PKCSException {

        var snowflakeConnection = secretValueProvider.getSnowflakeConnection();
        PrivateKeyReader privateKeyReader = new PrivateKeyReader(snowflakeConnection);

        Properties props = new Properties();
        props.put("user", snowflakeConnection.getUsername());
        props.put("privateKey", privateKeyReader.getPrivetKey());

        String jdbcUrl = SNOWFLAKE_JDBC_URL_TEMPLATE.formatted(snowflakeConnection.getEndpoint());

        DriverManagerDataSource dataSource = new DriverManagerDataSource(jdbcUrl, props);
        dataSource.setDriverClassName("net.snowflake.client.jdbc.SnowflakeDriver");
        return new LazyConnectionDataSourceProxy(dataSource);
    }

    @Override
    @Bean("snowflakeEntityManagerFactory")
    protected LocalContainerEntityManagerFactoryBean entityManager(@Qualifier("snowflakeDataSource") DataSource snowflakeDataSource) {
        final HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter() {{
            setGenerateDdl(false);
            setDatabasePlatform("com.happytesting.aws.snowflake.config.SnowflakeDialect");
            if (log.isDebugEnabled()) {
                setShowSql(true);
            }
        }};

        return createEntityManagerFactory(snowflakeDataSource, adapter);
    }

    @Override
    @Bean("snowflakeTransactionManager")
    protected TransactionManager transactionManager(@Qualifier("snowflakeEntityManagerFactory") EntityManagerFactory snowflakeEntityManagerFactory) {
        return createJpaTransactionManager(snowflakeEntityManagerFactory);
    }

    @Override
    protected String getEntitiesPackage() {
        return SNOWFLAKE_ENTITY_PACKAGE;
    }
}
