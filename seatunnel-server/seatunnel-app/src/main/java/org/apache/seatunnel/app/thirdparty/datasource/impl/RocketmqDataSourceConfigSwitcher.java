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
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** RocketMQ datasource 与 connector 配置合并适配。 */
@AutoService(DataSourceConfigSwitcher.class)
public class RocketmqDataSourceConfigSwitcher extends AbstractDataSourceConfigSwitcher {

    private static final String NAMESRV_ADDR = "namesrvAddr";
    private static final String ACCESS_CHANNEL = "accessChannel";
    private static final String TOPIC = "topic";
    private static final String TAG = "tag";
    private static final String CONSUMER_GROUP = "consumerGroup";
    private static final String PRODUCER_GROUP = "producerGroup";

    @Override
    public String getDataSourceName() {
        return "ROCKETMQ";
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
                Arrays.asList(
                        NAMESRV_ADDR,
                        ACCESS_CHANNEL,
                        TOPIC,
                        TAG,
                        CONSUMER_GROUP,
                        PRODUCER_GROUP));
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
        if (!(PluginType.SOURCE.equals(pluginType) || PluginType.SINK.equals(pluginType))) {
            throw new UnsupportedOperationException("Unsupported plugin type: " + pluginType);
        }
        String topic = resolveTopic(dataSourceOption, virtualTableDetail);
        if (StringUtils.isNotBlank(topic)) {
            connectorConfig = connectorConfig.withValue(TOPIC, ConfigValueFactory.fromAnyRef(topic));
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

    private String resolveTopic(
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
        return datasourceProperties == null ? null : datasourceProperties.get(TOPIC);
    }
}
