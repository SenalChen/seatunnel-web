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

package org.apache.seatunnel.datasource.plugin.rocketmq;

import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.datasource.plugin.api.DataSourceChannel;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;
import org.apache.seatunnel.datasource.plugin.api.model.TableField;

import org.apache.commons.lang3.StringUtils;

import lombok.NonNull;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** RocketMQ 元数据查询通道实现。 */
public class RocketmqDataSourceChannel implements DataSourceChannel {

    private static final String DATABASE = "default";
    private static final int DEFAULT_NAMESRV_PORT = 9876;
    private static final int CONNECT_TIMEOUT_MILLIS = 5000;

    @Override
    public OptionRule getDataSourceOptions(@NonNull String pluginName) {
        return RocketmqDataSourceConfig.OPTION_RULE;
    }

    @Override
    public OptionRule getDatasourceMetadataFieldsByDataSourceName(@NonNull String pluginName) {
        return RocketmqDataSourceConfig.METADATA_RULE;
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
        return resolveTopicList(requestParams, options);
    }

    @Override
    public List<String> getDatabases(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        return DEFAULT_DATABASES;
    }

    @Override
    public boolean checkDataSourceConnectivity(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        String namesrvAddress = requestParams.get(RocketmqOptionRule.NAMESRV_ADDR.key());
        if (StringUtils.isBlank(namesrvAddress)) {
            throw new DataSourcePluginException("namesrvAddr cannot be empty");
        }
        try {
            HostPort hostPort = parseNameServerAddress(namesrvAddress);
            connect(hostPort.host, hostPort.port);
            return true;
        } catch (IOException ex) {
            throw new DataSourcePluginException(
                    "check rocketmq connectivity failed, " + ex.getMessage(), ex);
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

    private List<String> resolveTopicList(
            Map<String, String> requestParams, Map<String, String> options) {
        String topics = null;
        if (options != null) {
            topics = options.get(RocketmqOptionRule.TOPIC.key());
        }
        if (StringUtils.isBlank(topics) && requestParams != null) {
            topics = requestParams.get(RocketmqOptionRule.TOPIC.key());
        }
        if (StringUtils.isBlank(topics)) {
            return Collections.emptyList();
        }
        Set<String> topicSet = new LinkedHashSet<String>();
        for (String topic : StringUtils.split(topics, ',')) {
            String trimmedTopic = StringUtils.trim(topic);
            if (StringUtils.isNotBlank(trimmedTopic)) {
                topicSet.add(trimmedTopic);
            }
        }
        return new ArrayList<String>(topicSet);
    }

    private HostPort parseNameServerAddress(String namesrvAddress) {
        String firstAddress = StringUtils.trim(StringUtils.split(namesrvAddress, ',')[0]);
        String[] hostPortParts = StringUtils.split(firstAddress, ':');
        if (hostPortParts == null || hostPortParts.length == 0 || StringUtils.isBlank(hostPortParts[0])) {
            throw new DataSourcePluginException("invalid namesrvAddr: " + namesrvAddress);
        }
        if (hostPortParts.length == 1) {
            return new HostPort(hostPortParts[0], DEFAULT_NAMESRV_PORT);
        }
        try {
            return new HostPort(hostPortParts[0], Integer.parseInt(hostPortParts[1]));
        } catch (NumberFormatException ex) {
            throw new DataSourcePluginException("invalid namesrvAddr: " + namesrvAddress, ex);
        }
    }

    private void connect(String host, int port) throws IOException {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MILLIS);
        } finally {
            socket.close();
        }
    }

    /** NameServer 地址解析结果。 */
    private static final class HostPort {
        private final String host;
        private final int port;

        private HostPort(String host, int port) {
            this.host = host;
            this.port = port;
        }
    }
}
