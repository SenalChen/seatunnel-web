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

import com.google.auto.service.AutoService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@AutoService(DataSourceConfigSwitcher.class)
public class S3DataSourceConfigSwitcher extends AbstractDataSourceConfigSwitcher {

    /** 与 datasource-s3 模块 {@code S3OptionRule} 中 Options.key 保持一致 */
    private static final String K_PATH = "path";

    private static final String K_SCHEMA = "schema";
    private static final String K_FILE_FORMAT_TYPE = "file_format_type";
    private static final String K_PARSE_PARTITION_FROM_PATH = "parse_partition_from_path";
    private static final String K_DATE_FORMAT = "date_format";

    /** S3OptionRule.DATETIME_FORMAT 实际 key */
    private static final String K_TIME_FORMAT = "time_format";

    /** S3OptionRule.TIME_FORMAT 实际 key */
    private static final String K_DATETIME_FORMAT = "datetime_format";

    public S3DataSourceConfigSwitcher() {}

    @Override
    public String getDataSourceName() {
        return "S3";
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
        excludedKeys.add(K_PATH);
        if (PluginType.SOURCE.equals(pluginType)) {
            excludedKeys.add(K_SCHEMA);
        }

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
        if (PluginType.SOURCE.equals(pluginType)) {
            connectorConfig =
                    connectorConfig
                            .withValue(
                                    K_SCHEMA,
                                    KafkaKingbaseDataSourceConfigSwitcher.SchemaGenerator
                                            .generateSchemaBySelectTableFields(
                                                    virtualTableDetail, selectTableFields)
                                            .root())
                            .withValue(
                                    K_PATH,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_PATH)))
                            .withValue(
                                    K_FILE_FORMAT_TYPE,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_FILE_FORMAT_TYPE)))
                            .withValue(
                                    K_PARSE_PARTITION_FROM_PATH,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_PARSE_PARTITION_FROM_PATH)))
                            .withValue(
                                    K_DATE_FORMAT,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_DATE_FORMAT)))
                            .withValue(
                                    K_TIME_FORMAT,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_TIME_FORMAT)))
                            .withValue(
                                    K_DATETIME_FORMAT,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_DATETIME_FORMAT)));
        } else if (PluginType.SINK.equals(pluginType)) {
            if (virtualTableDetail.getDatasourceProperties().get(K_DATETIME_FORMAT) == null) {
                throw new IllegalArgumentException("S3 virtual table path is null");
            }
            connectorConfig =
                    connectorConfig
                            .withValue(
                                    K_PATH,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_PATH)))
                            .withValue(
                                    K_FILE_FORMAT_TYPE,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_FILE_FORMAT_TYPE)))
                            .withValue(
                                    K_PARSE_PARTITION_FROM_PATH,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_PARSE_PARTITION_FROM_PATH)))
                            .withValue(
                                    K_DATE_FORMAT,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_DATE_FORMAT)))
                            .withValue(
                                    K_TIME_FORMAT,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_TIME_FORMAT)))
                            .withValue(
                                    K_DATETIME_FORMAT,
                                    ConfigValueFactory.fromAnyRef(
                                            virtualTableDetail
                                                    .getDatasourceProperties()
                                                    .get(K_DATETIME_FORMAT)));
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
}
