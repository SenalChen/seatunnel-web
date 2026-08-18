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
import org.apache.seatunnel.shade.com.typesafe.config.ConfigFactory;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigValueFactory;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.api.configuration.util.RequiredOption;
import org.apache.seatunnel.app.domain.request.connector.BusinessMode;
import org.apache.seatunnel.app.domain.request.job.DataSourceOption;
import org.apache.seatunnel.app.domain.request.job.SelectTableFields;
import org.apache.seatunnel.app.domain.response.datasource.VirtualTableDetailRes;
import org.apache.seatunnel.app.domain.response.datasource.VirtualTableFieldRes;
import org.apache.seatunnel.app.dynamicforms.FormStructure;
import org.apache.seatunnel.app.thirdparty.datasource.AbstractDataSourceConfigSwitcher;
import org.apache.seatunnel.app.thirdparty.datasource.DataSourceConfigSwitcher;
import org.apache.seatunnel.common.constants.PluginType;

import org.apache.commons.collections4.CollectionUtils;

import com.google.auto.service.AutoService;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

@AutoService(DataSourceConfigSwitcher.class)
public class HttpDataSourceConfigSwitcher extends AbstractDataSourceConfigSwitcher {

    private static final String SCHEMA = "schema";

    @Override
    public String getDataSourceName() {
        return "HTTP";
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
        if (pluginType != PluginType.SOURCE) {
            throw new UnsupportedOperationException("Unsupported plugin type: " + pluginType);
        }
        excludedKeys.add(SCHEMA);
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
        if (pluginType != PluginType.SOURCE) {
            throw new UnsupportedOperationException("Unsupported plugin type: " + pluginType);
        }
        connectorConfig =
                connectorConfig.withValue(
                        SCHEMA,
                        SchemaGenerator.generate(virtualTableDetail, selectTableFields).root());
        return super.mergeDatasourceConfig(
                dataSourceInstanceConfig,
                virtualTableDetail,
                dataSourceOption,
                selectTableFields,
                businessMode,
                pluginType,
                connectorConfig);
    }

    public HttpDataSourceConfigSwitcher() {}

    static final class SchemaGenerator {

        private SchemaGenerator() {}

        private static Config generate(
                VirtualTableDetailRes virtualTableDetail, SelectTableFields selectTableFields) {
            checkNotNull(selectTableFields, "selectTableFields cannot be null");
            checkArgument(
                    CollectionUtils.isNotEmpty(selectTableFields.getTableFields()),
                    "selectTableFields.tableFields cannot be empty");
            checkNotNull(virtualTableDetail, "virtualTableDetail cannot be null");
            checkArgument(
                    CollectionUtils.isNotEmpty(virtualTableDetail.getFields()),
                    "virtualTableDetail.fields cannot be empty");

            Map<String, VirtualTableFieldRes> fieldTypeMap =
                    virtualTableDetail.getFields().stream()
                            .collect(
                                    Collectors.toMap(
                                            VirtualTableFieldRes::getFieldName,
                                            Function.identity()));
            Config fields = ConfigFactory.empty();
            for (String fieldName : selectTableFields.getTableFields()) {
                VirtualTableFieldRes field =
                        checkNotNull(
                                fieldTypeMap.get(fieldName),
                                String.format(
                                        "Cannot find the field: %s from virtual table", fieldName));
                fields =
                        fields.withValue(
                                fieldName, ConfigValueFactory.fromAnyRef(field.getFieldType()));
            }
            return fields.atKey("fields");
        }
    }
}
