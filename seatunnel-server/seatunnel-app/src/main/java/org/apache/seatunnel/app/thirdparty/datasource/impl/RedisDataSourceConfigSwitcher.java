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
import java.util.List;
import java.util.Map;

@AutoService(DataSourceConfigSwitcher.class)
public class RedisDataSourceConfigSwitcher extends AbstractDataSourceConfigSwitcher {

    private static final String KEY = "key";
    private static final String KEYS = "keys";
    private static final String DATA_TYPE = "data_type";
    private static final String MODE = "mode";
    private static final String HOST = "host";
    private static final String PORT = "port";
    private static final String AUTH = "auth";
    private static final String USER = "user";
    private static final String DB_NUM = "db_num";
    private static final String NODES = "nodes";

    @Override
    public String getDataSourceName() {
        return "REDIS";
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
        excludedKeys.addAll(
                Arrays.asList(MODE, HOST, PORT, AUTH, USER, DB_NUM, NODES, KEY, KEYS, DATA_TYPE));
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
        if (!PluginType.SOURCE.equals(pluginType) && !PluginType.SINK.equals(pluginType)) {
            throw new UnsupportedOperationException("Unsupported plugin type: " + pluginType);
        }

        String tableName = resolveTableName(dataSourceOption, virtualTableDetail);
        if (StringUtils.isNotBlank(tableName)) {
            connectorConfig =
                    connectorConfig.withValue(KEY, ConfigValueFactory.fromAnyRef(tableName));
            connectorConfig =
                    connectorConfig.withValue(KEYS, ConfigValueFactory.fromAnyRef(tableName));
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

    private String resolveTableName(
            DataSourceOption dataSourceOption, VirtualTableDetailRes virtualTableDetail) {
        if (dataSourceOption != null
                && dataSourceOption.getTables() != null
                && !dataSourceOption.getTables().isEmpty()
                && StringUtils.isNotBlank(dataSourceOption.getTables().get(0))) {
            return dataSourceOption.getTables().get(0);
        }

        if (StringUtils.isNotBlank(virtualTableDetail.getTableName())) {
            return virtualTableDetail.getTableName();
        }

        Map<String, String> datasourceProperties = virtualTableDetail.getDatasourceProperties();
        if (datasourceProperties == null) {
            return null;
        }
        String key = datasourceProperties.get(KEY);
        if (StringUtils.isNotBlank(key)) {
            return key;
        }
        return datasourceProperties.get(KEYS);
    }
}
