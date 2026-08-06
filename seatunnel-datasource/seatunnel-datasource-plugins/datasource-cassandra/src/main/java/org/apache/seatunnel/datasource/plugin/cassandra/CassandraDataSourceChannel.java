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

package org.apache.seatunnel.datasource.plugin.cassandra;

import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.datasource.plugin.api.DataSourceChannel;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;
import org.apache.seatunnel.datasource.plugin.api.model.TableField;

import org.apache.commons.lang3.StringUtils;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.CqlSessionBuilder;
import com.datastax.oss.driver.api.core.cql.Row;
import com.datastax.oss.driver.api.core.cql.SimpleStatement;
import lombok.NonNull;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Cassandra 元数据查询通道实现。 */
public class CassandraDataSourceChannel implements DataSourceChannel {

    private static final String KEYSPACE_NAME = "keyspace_name";
    private static final String TABLE_NAME = "table_name";
    private static final String COLUMN_NAME = "column_name";
    private static final String TYPE = "type";
    private static final String KIND = "kind";
    private static final String COMMENT = "comment";

    private static final String SYSTEM_SCHEMA_KEYSPACES =
            "SELECT keyspace_name FROM system_schema.keyspaces";
    private static final String SYSTEM_SCHEMA_TABLES =
            "SELECT table_name FROM system_schema.tables WHERE keyspace_name = ?";
    private static final String SYSTEM_SCHEMA_COLUMNS =
            "SELECT column_name, type, kind FROM system_schema.columns "
                    + "WHERE keyspace_name = ? AND table_name = ? ORDER BY position ASC";

    @Override
    public OptionRule getDataSourceOptions(@NonNull String pluginName) {
        return CassandraDataSourceConfig.OPTION_RULE;
    }

    @Override
    public OptionRule getDatasourceMetadataFieldsByDataSourceName(@NonNull String pluginName) {
        return CassandraDataSourceConfig.METADATA_RULE;
    }

    @Override
    public List<String> getTables(
            @NonNull String pluginName,
            Map<String, String> requestParams,
            String database,
            Map<String, String> options) {
        String keyspace = resolveKeyspace(database, requestParams);
        try (CqlSession session = createSession(requestParams)) {
            SimpleStatement statement = SimpleStatement.newInstance(SYSTEM_SCHEMA_TABLES, keyspace);
            List<String> tables = new ArrayList<>();
            for (Row row : session.execute(statement)) {
                tables.add(row.getString(TABLE_NAME));
            }
            return tables;
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "get cassandra tables failed, " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<String> getDatabases(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        try (CqlSession session = createSession(requestParams)) {
            List<String> keyspaces = new ArrayList<>();
            for (Row row : session.execute(SYSTEM_SCHEMA_KEYSPACES)) {
                String keyspaceName = row.getString(KEYSPACE_NAME);
                if (StringUtils.isBlank(keyspaceName) || keyspaceName.startsWith("system")) {
                    continue;
                }
                keyspaces.add(keyspaceName);
            }
            if (keyspaces.isEmpty()) {
                String fallbackKeyspace = requestParams.get(CassandraOptionRule.KEYSPACE.key());
                if (StringUtils.isNotBlank(fallbackKeyspace)) {
                    keyspaces.add(fallbackKeyspace);
                }
            }
            return keyspaces;
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "get cassandra keyspaces failed, " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean checkDataSourceConnectivity(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        try (CqlSession session = createSession(requestParams)) {
            session.execute("SELECT release_version FROM system.local");
            return true;
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "check cassandra connectivity failed, " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<TableField> getTableFields(
            @NonNull String pluginName,
            @NonNull Map<String, String> requestParams,
            @NonNull String database,
            @NonNull String table) {
        String keyspace = resolveKeyspace(database, requestParams);
        try (CqlSession session = createSession(requestParams)) {
            SimpleStatement statement =
                    SimpleStatement.newInstance(SYSTEM_SCHEMA_COLUMNS, keyspace, table);
            List<TableField> fields = new ArrayList<>();
            for (Row row : session.execute(statement)) {
                TableField field = new TableField();
                String kind = row.getString(KIND);
                field.setName(row.getString(COLUMN_NAME));
                field.setType(row.getString(TYPE));
                field.setComment(StringUtils.defaultString(row.getString(COMMENT)));
                field.setPrimaryKey(
                        "partition_key".equalsIgnoreCase(kind)
                                || "clustering".equalsIgnoreCase(kind));
                field.setNullable(!field.getPrimaryKey());
                fields.add(field);
            }
            return fields;
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "get cassandra table fields failed, " + ex.getMessage(), ex);
        }
    }

    /** 创建 Cassandra Session。 */
    private CqlSession createSession(Map<String, String> requestParams) {
        String hosts = requestParams.get(CassandraOptionRule.HOSTS.key());
        String datacenter = requestParams.get(CassandraOptionRule.DATACENTER.key());
        if (StringUtils.isBlank(hosts)) {
            throw new DataSourcePluginException("hosts cannot be empty");
        }
        if (StringUtils.isBlank(datacenter)) {
            throw new DataSourcePluginException("datacenter cannot be empty");
        }

        CqlSessionBuilder builder = CqlSession.builder();
        int port = parsePort(requestParams.get(CassandraOptionRule.PORT.key()));
        for (String host : StringUtils.split(hosts, ',')) {
            String trimmedHost = StringUtils.trim(host);
            if (StringUtils.isBlank(trimmedHost)) {
                continue;
            }
            builder.addContactPoint(new InetSocketAddress(trimmedHost, port));
        }

        String username = requestParams.get(CassandraOptionRule.USERNAME.key());
        String password = requestParams.get(CassandraOptionRule.PASSWORD.key());
        if (StringUtils.isNotBlank(username)) {
            builder.withAuthCredentials(username, StringUtils.defaultString(password));
        }

        return builder.withLocalDatacenter(datacenter).build();
    }

    private String resolveKeyspace(String database, Map<String, String> requestParams) {
        String keyspace = StringUtils.defaultIfBlank(database, requestParams.get(CassandraOptionRule.KEYSPACE.key()));
        if (StringUtils.isBlank(keyspace)) {
            throw new DataSourcePluginException("keyspace cannot be empty");
        }
        return keyspace;
    }

    private int parsePort(String portValue) {
        if (StringUtils.isBlank(portValue)) {
            return CassandraOptionRule.PORT.defaultValue();
        }
        try {
            return Integer.parseInt(portValue);
        } catch (NumberFormatException ex) {
            throw new DataSourcePluginException("invalid port: " + portValue, ex);
        }
    }
}
