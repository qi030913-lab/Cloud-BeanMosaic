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
                if (!wechatPaySchemaReady(connection)) {
                    ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/migration-20260607-wechat-pay.sql"));
                }
                if (!supportTablesReady(connection)) {
                    ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/migration-20260607-support-chat.sql"));
                }
                if (!productDetailColumnsReady(connection)) {
                    ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/migration-20260610-product-detail.sql"));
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

    private boolean wechatPaySchemaReady(Connection connection) throws Exception {
        DatabaseMetaData metaData = connection.getMetaData();
        String catalog = connection.getCatalog();
        return columnExists(metaData, catalog, "ums_user", "openid")
                && columnExists(metaData, catalog, "ums_user", "unionid")
                && indexExists(metaData, catalog, "ums_user", "uk_ums_user_openid")
                && columnExists(metaData, catalog, "pay_transaction", "openid")
                && columnExists(metaData, catalog, "pay_transaction", "trade_state")
                && columnExists(metaData, catalog, "pay_transaction", "success_time")
                && columnExists(metaData, catalog, "pay_transaction", "notify_time")
                && columnExists(metaData, catalog, "pay_transaction", "notify_raw")
                && columnIsNullable(metaData, catalog, "pay_transaction", "prepay_id")
                && indexExists(metaData, catalog, "pay_transaction", "uk_pay_transaction_transaction_no")
                && indexExists(metaData, catalog, "pay_transaction", "idx_pay_transaction_openid");
    }

    private boolean productDetailColumnsReady(Connection connection) throws Exception {
        DatabaseMetaData metaData = connection.getMetaData();
        String catalog = connection.getCatalog();
        return columnExists(metaData, catalog, "pms_product", "detail_image_url")
                && columnExists(metaData, catalog, "pms_product", "detail_content");
    }

    private boolean tableExists(DatabaseMetaData metaData, String catalog, String tableName) throws Exception {
        try (ResultSet resultSet = metaData.getTables(catalog, null, tableName, new String[]{"TABLE"})) {
            return resultSet.next();
        }
    }

    private boolean columnExists(DatabaseMetaData metaData, String catalog, String tableName, String columnName) throws Exception {
        try (ResultSet resultSet = metaData.getColumns(catalog, null, tableName, columnName)) {
            return resultSet.next();
        }
    }

    private boolean columnIsNullable(DatabaseMetaData metaData, String catalog, String tableName, String columnName) throws Exception {
        try (ResultSet resultSet = metaData.getColumns(catalog, null, tableName, columnName)) {
            return resultSet.next() && "YES".equalsIgnoreCase(resultSet.getString("IS_NULLABLE"));
        }
    }

    private boolean indexExists(DatabaseMetaData metaData, String catalog, String tableName, String indexName) throws Exception {
        try (ResultSet resultSet = metaData.getIndexInfo(catalog, null, tableName, false, false)) {
            while (resultSet.next()) {
                if (indexName.equalsIgnoreCase(resultSet.getString("INDEX_NAME"))) {
                    return true;
                }
            }
        }
        return false;
    }
}
