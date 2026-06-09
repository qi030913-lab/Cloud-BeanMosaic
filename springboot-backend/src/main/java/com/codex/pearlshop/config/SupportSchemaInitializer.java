package com.codex.pearlshop.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

@Configuration
public class SupportSchemaInitializer {

    @Bean
    public ApplicationRunner supportSchemaRunner(DataSource dataSource) {
        return args -> {
            try (Connection connection = dataSource.getConnection()) {
                if (!supportTablesReady(connection)) {
                    ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/migration-20260607-support-chat.sql"));
                }
            }
        };
    }

    private boolean supportTablesReady(Connection connection) throws Exception {
        DatabaseMetaData metaData = connection.getMetaData();
        String catalog = connection.getCatalog();
        return tableExists(metaData, catalog, "cs_conversation")
                && tableExists(metaData, catalog, "cs_message");
    }

    private boolean tableExists(DatabaseMetaData metaData, String catalog, String tableName) throws Exception {
        try (ResultSet resultSet = metaData.getTables(catalog, null, tableName, new String[]{"TABLE"})) {
            return resultSet.next();
        }
    }
}
