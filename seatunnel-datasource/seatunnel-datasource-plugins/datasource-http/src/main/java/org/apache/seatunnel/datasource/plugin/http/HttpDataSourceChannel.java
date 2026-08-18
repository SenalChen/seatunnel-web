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

package org.apache.seatunnel.datasource.plugin.http;

import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.common.utils.JsonUtils;
import org.apache.seatunnel.datasource.plugin.api.DataSourceChannel;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;
import org.apache.seatunnel.datasource.plugin.api.model.TableField;

import lombok.NonNull;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

public class HttpDataSourceChannel implements DataSourceChannel {

    @Override
    public OptionRule getDataSourceOptions(@NonNull String pluginName) {
        return HttpDataSourceConfig.OPTION_RULE;
    }

    @Override
    public OptionRule getDatasourceMetadataFieldsByDataSourceName(@NonNull String pluginName) {
        return HttpDataSourceConfig.METADATA_RULE;
    }

    @Override
    public List<String> getTables(
            @NonNull String pluginName,
            Map<String, String> requestParams,
            String database,
            Map<String, String> options) {
        return Collections.emptyList();
    }

    @Override
    public List<String> getDatabases(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        return DEFAULT_DATABASES;
    }

    @Override
    public boolean checkDataSourceConnectivity(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        try {
            HttpURLConnection connection = openConnection(requestParams);
            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 300) {
                throw new IOException("HTTP response status: " + responseCode);
            }
            connection.disconnect();
            return true;
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "check HTTP connectivity failed, " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<TableField> getTableFields(
            @NonNull String pluginName,
            @NonNull Map<String, String> requestParams,
            @NonNull String database,
            @NonNull String table) {
        return Collections.emptyList();
    }

    private HttpURLConnection openConnection(Map<String, String> requestParams) throws IOException {
        String method = requestParams.get(HttpOptionRule.METHOD.key());
        if (!"GET".equalsIgnoreCase(method) && !"POST".equalsIgnoreCase(method)) {
            throw new IllegalArgumentException("method must be GET or POST");
        }

        String url = appendParams(requestParams.get(HttpOptionRule.URL.key()), requestParams.get(HttpOptionRule.PARAMS.key()));
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod(method.toUpperCase());
        connection.setConnectTimeout(parseInt(requestParams, HttpOptionRule.CONNECT_TIMEOUT_MS.key(), 12000));
        connection.setReadTimeout(parseInt(requestParams, HttpOptionRule.SOCKET_TIMEOUT_MS.key(), 60000));

        for (Map.Entry<String, String> header : parseMap(requestParams.get(HttpOptionRule.HEADERS.key())).entrySet()) {
            connection.setRequestProperty(header.getKey(), header.getValue());
        }

        if ("POST".equalsIgnoreCase(method)) {
            connection.setDoOutput(true);
            byte[] body = requestParams.getOrDefault(HttpOptionRule.BODY.key(), "")
                    .getBytes(StandardCharsets.UTF_8);
            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(body);
            }
        }
        return connection;
    }

    private static String appendParams(String url, String paramsJson) throws IOException {
        Map<String, String> params = parseMap(paramsJson);
        if (params.isEmpty()) {
            return url;
        }
        StringJoiner query = new StringJoiner("&");
        params.forEach(
                (key, value) -> {
                    try {
                        query.add(
                                URLEncoder.encode(key, StandardCharsets.UTF_8.name())
                                        + "="
                                        + URLEncoder.encode(value, StandardCharsets.UTF_8.name()));
                    } catch (Exception ex) {
                        throw new IllegalArgumentException(ex);
                    }
                });
        return url + (url.contains("?") ? "&" : "?") + query;
    }

    private static Map<String, String> parseMap(String value) throws IOException {
        if (value == null || value.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            return JsonUtils.toMap(value);
        } catch (RuntimeException ex) {
            throw new IOException("invalid JSON map", ex);
        }
    }

    private static int parseInt(Map<String, String> requestParams, String key, int defaultValue) {
        String value = requestParams.get(key);
        return value == null ? defaultValue : Integer.parseInt(value);
    }
}
