package com.happytesting.spring.jpa;

import java.util.Map;

import javax.sql.DataSource;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.AbstractJpaVendorAdapter;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public abstract class AbstractDatabaseConfig {

    protected abstract LocalContainerEntityManagerFactoryBean entityManager(DataSource dataSource);

    protected abstract TransactionManager transactionManager(EntityManagerFactory entityManagerFactory);

    protected abstract String getEntitiesPackage();

    protected JpaTransactionManager createJpaTransactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    protected LocalContainerEntityManagerFactoryBean createEntityManagerFactory(DataSource dataSource, AbstractJpaVendorAdapter adapter) {
        return new LocalContainerEntityManagerFactoryBean() {{
            setDataSource(dataSource);
            setJpaVendorAdapter(adapter);
            setPackagesToScan(getEntitiesPackage());
            setJpaPropertyMap(Map.of("hibernate.enable_lazy_load_no_trans", true));
        }};
    }
}
