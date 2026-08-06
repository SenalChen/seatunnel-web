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

package org.apache.seatunnel.datasource.plugin.rabbitmq;

import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.datasource.plugin.api.DataSourceChannel;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;
import org.apache.seatunnel.datasource.plugin.api.model.TableField;

import org.apache.commons.lang3.StringUtils;

import lombok.NonNull;

import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** RabbitMQ 元数据查询通道实现。 */
public class RabbitMQDataSourceChannel implements DataSourceChannel {

    private static final String DATABASE = "default";
    private static final int CONNECT_TIMEOUT_MILLIS = 5000;

    @Override
    public OptionRule getDataSourceOptions(@NonNull String pluginName) {
        return RabbitMQDataSourceConfig.OPTION_RULE;
    }

    @Override
    public OptionRule getDatasourceMetadataFieldsByDataSourceName(@NonNull String pluginName) {
        return RabbitMQDataSourceConfig.METADATA_RULE;
    }

    @Override
    public List<String> getTables(
            @NonNull String pluginName,
            Map<String, String> requestParams,
            String database,
            Map<String, String> options) {
        if (!StringUtils.equalsIgnoreCase(database, DATABASE)) {
            throw new DataSourcePluginException("database must be default");
        }
        return resolveQueueNames(requestParams, options);
    }

    @Override
    public List<String> getDatabases(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        return DEFAULT_DATABASES;
    }

    @Override
    public boolean checkDataSourceConnectivity(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        try (Connection ignored = createConnection(requestParams)) {
            return true;
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "check rabbitmq connectivity failed, " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<TableField> getTableFields(
            @NonNull String pluginName,
            @NonNull Map<String, String> requestParams,
            @NonNull String database,
            @NonNull String table) {
        if (!StringUtils.equalsIgnoreCase(database, DATABASE)) {
            throw new DataSourcePluginException("database must be default");
        }
        return Collections.emptyList();
    }

    private List<String> resolveQueueNames(
            Map<String, String> requestParams, Map<String, String> options) {
        String queueName = null;
        if (options != null) {
            queueName = options.get(RabbitMQOptionRule.QUEUE_NAME.key());
        }
        if (StringUtils.isBlank(queueName) && requestParams != null) {
            queueName = requestParams.get(RabbitMQOptionRule.QUEUE_NAME.key());
        }
        if (StringUtils.isBlank(queueName)) {
            return Collections.emptyList();
        }
        Set<String> queueSet = new LinkedHashSet<String>();
        for (String queue : StringUtils.split(queueName, ',')) {
            String trimmedQueue = StringUtils.trim(queue);
            if (StringUtils.isNotBlank(trimmedQueue)) {
                queueSet.add(trimmedQueue);
            }
        }
        return new ArrayList<String>(queueSet);
    }

    private int parsePort(String portText) {
        if (StringUtils.isBlank(portText)) {
            return RabbitMQOptionRule.PORT.defaultValue();
        }
        try {
            return Integer.parseInt(portText);
        } catch (NumberFormatException ex) {
            throw new DataSourcePluginException("invalid rabbitmq port: " + portText, ex);
        }
    }

    private Connection createConnection(Map<String, String> requestParams) throws Exception {
        String host = requestParams.get(RabbitMQOptionRule.HOST.key());
        if (StringUtils.isBlank(host)) {
            throw new DataSourcePluginException("host cannot be empty");
        }
        String username = requestParams.get(RabbitMQOptionRule.USERNAME.key());
        String password = requestParams.get(RabbitMQOptionRule.PASSWORD.key());
        validateCredentials(username, password);

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setPort(parsePort(requestParams.get(RabbitMQOptionRule.PORT.key())));
        factory.setConnectionTimeout(CONNECT_TIMEOUT_MILLIS);
        factory.setHandshakeTimeout(CONNECT_TIMEOUT_MILLIS);
        factory.setRequestedHeartbeat(0);

        if (StringUtils.isNotBlank(username)) {
            factory.setUsername(username);
            factory.setPassword(password);
        }

        String virtualHost = requestParams.get(RabbitMQOptionRule.VIRTUAL_HOST.key());
        if (StringUtils.isNotBlank(virtualHost)) {
            factory.setVirtualHost(virtualHost);
        }
        return factory.newConnection("seatunnel-rabbitmq-connectivity-check");
    }

    private void validateCredentials(String username, String password) {
        if (StringUtils.isBlank(username) && StringUtils.isBlank(password)) {
            return;
        }
        if (StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
            throw new DataSourcePluginException(
                    "rabbitmq username and password must be provided together");
        }
    }
}
