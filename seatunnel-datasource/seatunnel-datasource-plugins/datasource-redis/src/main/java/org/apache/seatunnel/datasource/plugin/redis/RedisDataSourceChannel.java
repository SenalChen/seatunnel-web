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

package org.apache.seatunnel.datasource.plugin.redis;

import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.datasource.plugin.api.DataSourceChannel;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;
import org.apache.seatunnel.datasource.plugin.api.model.TableField;

import org.apache.commons.lang3.StringUtils;

import lombok.NonNull;
import redis.clients.jedis.ConnectionPool;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisClientConfig;
import redis.clients.jedis.JedisCluster;
import redis.clients.jedis.JedisPooled;
import redis.clients.jedis.UnifiedJedis;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RedisDataSourceChannel implements DataSourceChannel {

    private static final String DATABASE = "default";
    private static final String REDIS_MODE_CLUSTER = "CLUSTER";
    private static final String REDIS_MODE_SINGLE = "SINGLE";
    private static final int DEFAULT_MAX_SCAN_KEYS = 200;

    @Override
    public OptionRule getDataSourceOptions(@NonNull String pluginName) {
        return RedisDataSourceConfig.OPTION_RULE;
    }

    @Override
    public OptionRule getDatasourceMetadataFieldsByDataSourceName(@NonNull String pluginName) {
        return RedisDataSourceConfig.METADATA_RULE;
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

        String explicitKey = options == null ? null : options.get(RedisOptionRule.KEY.key());
        if (StringUtils.isNotBlank(explicitKey)) {
            return Collections.singletonList(explicitKey);
        }

        String scanPattern = resolveScanPattern(options);
        String mode = resolveMode(requestParams);
        try {
            if (StringUtils.equalsIgnoreCase(mode, REDIS_MODE_CLUSTER)) {
                try (JedisCluster jedisCluster = createClusterClient(requestParams)) {
                    return scanClusterKeys(jedisCluster, scanPattern, DEFAULT_MAX_SCAN_KEYS);
                }
            }

            try (JedisPooled jedis = createSingleClient(requestParams)) {
                return scanSingleKeys(jedis, scanPattern, DEFAULT_MAX_SCAN_KEYS);
            }
        } catch (Exception ex) {
            throw new DataSourcePluginException("get redis keys failed, " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<String> getDatabases(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        return DEFAULT_DATABASES;
    }

    @Override
    public boolean checkDataSourceConnectivity(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        String mode = resolveMode(requestParams);
        try {
            if (StringUtils.equalsIgnoreCase(mode, REDIS_MODE_CLUSTER)) {
                try (JedisCluster jedisCluster = createClusterClient(requestParams)) {
                    for (ConnectionPool connectionPool : jedisCluster.getClusterNodes().values()) {
                        try (Jedis nodeClient = new Jedis(connectionPool.getResource())) {
                            return StringUtils.equalsIgnoreCase("PONG", nodeClient.ping());
                        }
                    }
                    return false;
                }
            }

            try (JedisPooled jedis = createSingleClient(requestParams)) {
                try (Jedis nodeClient = new Jedis(jedis.getPool().getResource())) {
                    return StringUtils.equalsIgnoreCase("PONG", nodeClient.ping());
                }
            }
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "check redis connectivity failed, " + ex.getMessage(), ex);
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

    private String resolveMode(Map<String, String> requestParams) {
        String mode = requestParams.get(RedisOptionRule.MODE.key());
        return StringUtils.defaultIfBlank(mode, REDIS_MODE_SINGLE);
    }

    private String resolveScanPattern(Map<String, String> options) {
        if (options == null) {
            return RedisOptionRule.KEYS.defaultValue();
        }
        return StringUtils.defaultIfBlank(
                options.get(RedisOptionRule.KEYS.key()), RedisOptionRule.KEYS.defaultValue());
    }

    private JedisPooled createSingleClient(Map<String, String> requestParams) {
        String host = requestParams.get(RedisOptionRule.HOST.key());
        if (StringUtils.isBlank(host)) {
            throw new DataSourcePluginException("host can not be empty when mode is SINGLE");
        }
        int port = parseInt(requestParams.get(RedisOptionRule.PORT.key()), RedisOptionRule.PORT.defaultValue());
        return new JedisPooled(new HostAndPort(host, port), createClientConfig(requestParams, true));
    }

    private JedisCluster createClusterClient(Map<String, String> requestParams) {
        String nodesConfig = requestParams.get(RedisOptionRule.NODES.key());
        if (StringUtils.isBlank(nodesConfig)) {
            throw new DataSourcePluginException("nodes can not be empty when mode is CLUSTER");
        }
        Set<HostAndPort> hostAndPorts = parseClusterNodes(nodesConfig);
        if (hostAndPorts.isEmpty()) {
            throw new DataSourcePluginException("invalid redis cluster nodes: " + nodesConfig);
        }
        return new JedisCluster(hostAndPorts, createClientConfig(requestParams, false));
    }

    private JedisClientConfig createClientConfig(Map<String, String> requestParams, boolean includeDatabase) {
        DefaultJedisClientConfig.Builder builder = DefaultJedisClientConfig.builder();
        String user = requestParams.get(RedisOptionRule.USER.key());
        if (StringUtils.isNotBlank(user)) {
            builder.user(user);
        }
        String auth = requestParams.get(RedisOptionRule.AUTH.key());
        if (StringUtils.isNotBlank(auth)) {
            builder.password(auth);
        }
        if (includeDatabase) {
            int dbNum = parseInt(requestParams.get(RedisOptionRule.DB_NUM.key()), RedisOptionRule.DB_NUM.defaultValue());
            builder.database(dbNum);
        }
        return builder.build();
    }

    private Set<HostAndPort> parseClusterNodes(String nodesConfig) {
        Set<HostAndPort> hostAndPorts = new LinkedHashSet<>();
        String[] nodeEntries = StringUtils.split(nodesConfig, ',');
        if (nodeEntries == null || nodeEntries.length == 0) {
            return hostAndPorts;
        }
        for (String nodeEntry : nodeEntries) {
            String[] hostPort = StringUtils.split(StringUtils.trim(nodeEntry), ':');
            if (hostPort == null || hostPort.length != 2) {
                continue;
            }
            String host = StringUtils.trim(hostPort[0]);
            if (StringUtils.isBlank(host)) {
                continue;
            }
            int port = parseInt(hostPort[1], RedisOptionRule.PORT.defaultValue());
            hostAndPorts.add(new HostAndPort(host, port));
        }
        return hostAndPorts;
    }

    private List<String> scanSingleKeys(UnifiedJedis jedis, String pattern, int maxKeys) {
        Set<String> keys = new LinkedHashSet<>();
        String cursor = ScanParams.SCAN_POINTER_START;
        ScanParams scanParams = new ScanParams().match(pattern).count(100);
        do {
            ScanResult<String> scanResult = jedis.scan(cursor, scanParams);
            keys.addAll(scanResult.getResult());
            cursor = scanResult.getCursor();
        } while (!ScanParams.SCAN_POINTER_START.equals(cursor) && keys.size() < maxKeys);
        return takeFirst(keys, maxKeys);
    }

    private List<String> scanClusterKeys(JedisCluster jedisCluster, String pattern, int maxKeys) {
        Set<String> keys = new LinkedHashSet<>();
        ScanParams scanParams = new ScanParams().match(pattern).count(100);
        for (ConnectionPool connectionPool : jedisCluster.getClusterNodes().values()) {
            try (Jedis nodeClient = new Jedis(connectionPool.getResource())) {
                String cursor = ScanParams.SCAN_POINTER_START;
                do {
                    ScanResult<String> scanResult = nodeClient.scan(cursor, scanParams);
                    keys.addAll(scanResult.getResult());
                    cursor = scanResult.getCursor();
                } while (!ScanParams.SCAN_POINTER_START.equals(cursor) && keys.size() < maxKeys);
            }
            if (keys.size() >= maxKeys) {
                break;
            }
        }
        return takeFirst(keys, maxKeys);
    }

    private List<String> takeFirst(Set<String> keys, int maxKeys) {
        if (keys.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> keyList = new ArrayList<>(keys);
        if (keyList.size() <= maxKeys) {
            return keyList;
        }
        return keyList.subList(0, maxKeys);
    }

    private int parseInt(String value, int defaultValue) {
        if (StringUtils.isBlank(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }
}
