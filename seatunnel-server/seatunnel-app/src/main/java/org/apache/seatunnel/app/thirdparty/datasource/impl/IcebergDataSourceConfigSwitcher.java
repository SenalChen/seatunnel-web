/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.seatunnel.app.thirdparty.datasource.impl;

import org.apache.seatunnel.shade.com.typesafe.config.Config;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigValueFactory;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.api.configuration.util.RequiredOption;
import org.apache.seatunnel.app.domain.request.connector.BusinessMode;
import org.apache.seatunnel.app.domain.request.job.DataSourceOption;
import org.apache.seatunnel.app.domain.request.job.SelectTableFields;
import org.apache.seatunnel.app.domain.response.datasource.VirtualTableDetailRes;
import org.apache.seatunnel.app.dynamicforms.FormStructure;
import org.apache.seatunnel.app.thirdparty.datasource.AbstractDataSourceConfigSwitcher;
import org.apache.seatunnel.app.thirdparty.datasource.DataSourceConfigSwitcher;
import org.apache.seatunnel.common.constants.PluginType;

import org.apache.commons.lang3.StringUtils;

import com.google.auto.service.AutoService;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@AutoService(DataSourceConfigSwitcher.class)
public class IcebergDataSourceConfigSwitcher extends AbstractDataSourceConfigSwitcher {
    private static final String CATALOG_NAME = "catalog_name";
    private static final String CATALOG_TYPE = "catalog_type";
    private static final String URI = "uri";
    private static final String WAREHOUSE = "warehouse";
    private static final String USER = "user";
    private static final String PASSWORD = "password";
    private static final String NAMESPACE = "namespace";
    private static final String TABLE = "table";
    private static final String ICEBERG_CATALOG_CONFIG = "iceberg.catalog.config";
    private static final String DATA_SAVE_MODE = "data_save_mode";
    private static final String CASE_SENSITIVE = "case_sensitive";
    private static final String ICEBERG_TABLE_UPSERT_MODE_ENABLED =
            "iceberg.table.upsert-mode-enabled";
    private static final String ICEBERG_TABLE_SCHEMA_EVOLUTION_ENABLED =
            "iceberg.table.schema-evolution-enabled";
    private static final String AWS_REGION = "aws.region";
    private static final String CLIENT_REGION = "client.region";
    private static final String S3_ACCESS_KEY_ID = "s3.access-key-id";
    // REST + S3 后端参数，由 datasource 侧填写，不在 connector 表单中重复展示
    private static final String S3_SECRET_ACCESS_KEY = "s3.secret-access-key";
    private static final String S3_ENDPOINT = "s3.endpoint";
    private static final String IO_IMPL = "io-impl";
    private static final String REGION = "region";
    private static final String S3_PATH_STYLE_ACCESS = "s3.path-style-access";
    private static final String S3_REMOTE_SIGNING_ENABLED = "s3.remote-signing-enabled";
    private static final String CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS =
            "client.pool.cache-eviction-interval-ms";
    private static final List<String> CATALOG_CONNECTION_OPTIONS =
            Arrays.asList(
                    CATALOG_NAME,
                    CATALOG_TYPE,
                    WAREHOUSE,
                    URI,
                    USER,
                    PASSWORD,
                    IO_IMPL,
                    S3_ACCESS_KEY_ID,
                    S3_SECRET_ACCESS_KEY,
                    S3_ENDPOINT,
                    S3_PATH_STYLE_ACCESS,
                    S3_REMOTE_SIGNING_ENABLED,
                    CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS);
    private static final List<String> SOURCE_ONLY_OPTIONS =
            Arrays.asList(
                    "format",
                    "snapshot.split.size",
                    "snapshot.fetch.size",
                    "incremental.parallelism",
                    "connect.timeout.ms",
                    "connect.max-retries",
                    "connection.pool.size",
                    "chunk-key.even-distribution.factor.lower-bound",
                    "chunk-key.even-distribution.factor.upper-bound",
                    "sample-sharding.threshold",
                    "inverse-sampling.rate",
                    "schema-changes.enabled",
                    "startup.mode",
                    "stop.mode",
                    "exactly_once");

    @Override
    public String getDataSourceName() {
        return "ICEBERG";
    }

    @Override
    public FormStructure filterOptionRule(
            String connectorName,
            OptionRule dataSourceOptionRule,
            OptionRule virtualTableOptionRule,
            BusinessMode businessMode,
            PluginType pluginType,
            OptionRule connectorOptionRule,
            List<RequiredOption> addRequiredOptions,
            List<Option<?>> addOptionalOptions,
            List<String> excludedKeys) {
        // datasource 与 iceberg connector 共享关键字段，统一由 datasource/virtual table 侧提供
        Collections.addAll(
                excludedKeys,
                CATALOG_NAME,
                ICEBERG_CATALOG_CONFIG,
                CATALOG_TYPE,
                URI,
                WAREHOUSE,
                USER,
                PASSWORD,
                NAMESPACE,
                TABLE,
                S3_ACCESS_KEY_ID,
                S3_SECRET_ACCESS_KEY,
                S3_ENDPOINT,
                IO_IMPL,
                REGION,
                S3_PATH_STYLE_ACCESS,
                S3_REMOTE_SIGNING_ENABLED,
                CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS);
        List<String> conditionalRequiredConditionKeys = new java.util.ArrayList<>();
        for (RequiredOption requiredOption : connectorOptionRule.getRequiredOptions()) {
            if (requiredOption instanceof RequiredOption.ConditionalRequiredOptions) {
                conditionalRequiredConditionKeys.add(
                        ((RequiredOption.ConditionalRequiredOptions) requiredOption)
                                .getExpression()
                                .getCondition()
                                .getOption()
                                .key());
            }
        }
        connectorOptionRule.getOptionalOptions().stream()
                .map(Option::key)
                .filter(key -> !conditionalRequiredConditionKeys.contains(key))
                .forEach(excludedKeys::add);
        return super.filterOptionRule(
                connectorName,
                dataSourceOptionRule,
                virtualTableOptionRule,
                businessMode,
                pluginType,
                connectorOptionRule,
                addRequiredOptions,
                addOptionalOptions,
                excludedKeys);
    }

    @Override
    public Config mergeDatasourceConfig(
            Config dataSourceInstanceConfig,
            VirtualTableDetailRes virtualTableDetail,
            DataSourceOption dataSourceOption,
            SelectTableFields selectTableFields,
            BusinessMode businessMode,
            PluginType pluginType,
            Config connectorConfig) {
        if (PluginType.SINK.equals(pluginType) || PluginType.SOURCE.equals(pluginType)) {
            connectorConfig = mergeCatalogConfig(dataSourceInstanceConfig, connectorConfig);
            dataSourceInstanceConfig =
                    removeOptions(dataSourceInstanceConfig, CATALOG_CONNECTION_OPTIONS);
        }

        String namespace = resolveNamespace(dataSourceOption, virtualTableDetail);
        String table = resolveTable(dataSourceOption, virtualTableDetail);

        if (PluginType.SINK.equals(pluginType)) {
            connectorConfig = removeOptions(connectorConfig, SOURCE_ONLY_OPTIONS);
            connectorConfig = connectorConfig.withoutPath(DATA_SAVE_MODE);
            if (businessMode.equals(BusinessMode.DATA_REPLICA)) {
                connectorConfig =
                        connectorConfig
                                .withValue(
                                        ICEBERG_TABLE_UPSERT_MODE_ENABLED,
                                        ConfigValueFactory.fromAnyRef("true"))
                                .withValue(
                                        ICEBERG_TABLE_SCHEMA_EVOLUTION_ENABLED,
                                        ConfigValueFactory.fromAnyRef("true"))
                                .withValue(CASE_SENSITIVE, ConfigValueFactory.fromAnyRef("true"));
                // 显式输出table_name，不需要指定table
                if (StringUtils.isBlank(table)) {
                    connectorConfig =
                            connectorConfig.withValue(
                                    TABLE, ConfigValueFactory.fromAnyRef("\\${table_name}"));
                }
            }
        }

        if (PluginType.SOURCE.equals(pluginType) || PluginType.SINK.equals(pluginType)) {
            if (StringUtils.isNotBlank(namespace)
                    && (!hasPath(connectorConfig, NAMESPACE)
                            || "default".equals(getString(connectorConfig, NAMESPACE)))) {
                connectorConfig =
                        connectorConfig.withValue(
                                NAMESPACE, ConfigValueFactory.fromAnyRef(namespace));
            }
            if (StringUtils.isNotBlank(table) && !hasPath(connectorConfig, TABLE)) {
                connectorConfig =
                        connectorConfig.withValue(TABLE, ConfigValueFactory.fromAnyRef(table));
            }
        } else {
            throw new UnsupportedOperationException("Unsupported plugin type: " + pluginType);
        }
        return super.mergeDatasourceConfig(
                dataSourceInstanceConfig,
                virtualTableDetail,
                dataSourceOption,
                selectTableFields,
                businessMode,
                pluginType,
                connectorConfig);
    }

    private String resolveNamespace(
            DataSourceOption dataSourceOption, VirtualTableDetailRes virtualTableDetail) {
        if (dataSourceOption != null
                && dataSourceOption.getDatabases() != null
                && !dataSourceOption.getDatabases().isEmpty()
                && StringUtils.isNotBlank(dataSourceOption.getDatabases().get(0))) {
            return dataSourceOption.getDatabases().get(0);
        }
        if (virtualTableDetail != null
                && StringUtils.isNotBlank(virtualTableDetail.getDatabaseName())) {
            return virtualTableDetail.getDatabaseName();
        }
        Map<String, String> datasourceProperties =
                virtualTableDetail == null ? null : virtualTableDetail.getDatasourceProperties();
        return datasourceProperties == null ? null : datasourceProperties.get(NAMESPACE);
    }

    private String resolveTable(
            DataSourceOption dataSourceOption, VirtualTableDetailRes virtualTableDetail) {
        if (dataSourceOption != null
                && dataSourceOption.getTables() != null
                && !dataSourceOption.getTables().isEmpty()
                && StringUtils.isNotBlank(dataSourceOption.getTables().get(0))) {
            return dataSourceOption.getTables().get(0);
        }
        if (virtualTableDetail != null
                && StringUtils.isNotBlank(virtualTableDetail.getTableName())) {
            return virtualTableDetail.getTableName();
        }
        Map<String, String> datasourceProperties =
                virtualTableDetail == null ? null : virtualTableDetail.getDatasourceProperties();
        return datasourceProperties == null ? null : datasourceProperties.get(TABLE);
    }

    private Config mergeCatalogConfig(Config dataSourceInstanceConfig, Config connectorConfig) {
        Map<String, Object> catalogConfig = new LinkedHashMap<>();
        if (hasPath(dataSourceInstanceConfig, CATALOG_TYPE)) {
            catalogConfig.put(
                    "type",
                    getString(dataSourceInstanceConfig, CATALOG_TYPE).toLowerCase(Locale.ROOT));
        }
        putIfExists(dataSourceInstanceConfig, catalogConfig, WAREHOUSE);
        putIfExists(dataSourceInstanceConfig, catalogConfig, URI);
        putIfExists(dataSourceInstanceConfig, catalogConfig, USER);
        putIfExists(dataSourceInstanceConfig, catalogConfig, PASSWORD);
        putIfExists(dataSourceInstanceConfig, catalogConfig, IO_IMPL);
        if (hasPath(dataSourceInstanceConfig, REGION)) {
            String region = getString(dataSourceInstanceConfig, REGION);
            catalogConfig.put(AWS_REGION, region);
            catalogConfig.put(CLIENT_REGION, region);
        }
        putIfExists(dataSourceInstanceConfig, catalogConfig, S3_ACCESS_KEY_ID);
        putIfExists(dataSourceInstanceConfig, catalogConfig, S3_SECRET_ACCESS_KEY);
        putIfExists(dataSourceInstanceConfig, catalogConfig, S3_ENDPOINT);
        putIfExists(dataSourceInstanceConfig, catalogConfig, S3_PATH_STYLE_ACCESS);
        putIfExists(dataSourceInstanceConfig, catalogConfig, S3_REMOTE_SIGNING_ENABLED);
        putIfExists(
                dataSourceInstanceConfig, catalogConfig, CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS);

        if (!catalogConfig.isEmpty()) {
            connectorConfig =
                    connectorConfig.withValue(
                            ICEBERG_CATALOG_CONFIG, ConfigValueFactory.fromMap(catalogConfig));
        }
        if (hasPath(dataSourceInstanceConfig, CATALOG_NAME)) {
            connectorConfig =
                    connectorConfig.withValue(
                            CATALOG_NAME,
                            ConfigValueFactory.fromAnyRef(
                                    getString(dataSourceInstanceConfig, CATALOG_NAME)));
        }
        return connectorConfig;
    }

    private void putIfExists(Config config, Map<String, Object> target, String key) {
        if (config.hasPath(key)) {
            target.put(key, config.getValue(key).unwrapped());
        } else if (hasLiteralPath(config, key)) {
            target.put(key, config.getValue(quotePath(key)).unwrapped());
        }
    }

    private Config removeOptions(Config config, List<String> keys) {
        for (String key : keys) {
            if (config.hasPath(key)) {
                config = config.withoutPath(key);
            }
            if (hasLiteralPath(config, key)) {
                config = config.withoutPath(quotePath(key));
            }
        }
        return config;
    }

    private boolean hasPath(Config config, String key) {
        return config.hasPath(key) || hasLiteralPath(config, key);
    }

    private boolean hasLiteralPath(Config config, String key) {
        return key.contains(".") && config.hasPath(quotePath(key));
    }

    private String getString(Config config, String key) {
        return config.hasPath(key) ? config.getString(key) : config.getString(quotePath(key));
    }

    private String quotePath(String key) {
        return "\"" + key + "\"";
    }
}
