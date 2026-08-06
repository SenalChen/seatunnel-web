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
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginInfo;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HttpDataSourceTest {

    @Test
    public void factoryExposesHttpRemoteConnection() {
        HttpDataSourceFactory factory = new HttpDataSourceFactory();

        Assertions.assertEquals("Http", factory.factoryIdentifier());
        DataSourcePluginInfo pluginInfo = factory.supportedDataSources().iterator().next();
        Assertions.assertEquals("Http", pluginInfo.getName());
        Assertions.assertTrue(pluginInfo.getSupportVirtualTables());
    }

    @Test
    public void optionsUseOfficialHttpNames() {
        OptionRule optionRule = new HttpDataSourceChannel().getDataSourceOptions("Http");

        Assertions.assertEquals(
                "url", optionRule.getRequiredOptions().get(0).getOptions().get(0).key());
        Assertions.assertTrue(
                optionRule.getOptionalOptions().stream()
                        .anyMatch(option -> "pageing".equals(option.key())));
        Assertions.assertTrue(
                optionRule.getOptionalOptions().stream()
                        .anyMatch(option -> "content_field".equals(option.key())));
    }

    @Test
    public void connectivityAcceptsOnlySuccessfulHttpResponses() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext(
                "/ok",
                exchange -> {
                    byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(200, body.length);
                    exchange.getResponseBody().write(body);
                    exchange.close();
                });
        server.createContext(
                "/bad",
                exchange -> {
                    exchange.sendResponseHeaders(500, -1);
                    exchange.close();
                });
        server.start();
        try {
            HttpDataSourceChannel channel = new HttpDataSourceChannel();
            Map<String, String> requestParams = new HashMap<>();
            requestParams.put("url", "http://localhost:" + server.getAddress().getPort() + "/ok");
            requestParams.put("method", "GET");
            Assertions.assertTrue(channel.checkDataSourceConnectivity("Http", requestParams));

            requestParams.put("url", "http://localhost:" + server.getAddress().getPort() + "/bad");
            Assertions.assertThrows(
                    DataSourcePluginException.class,
                    () -> channel.checkDataSourceConnectivity("Http", requestParams));
        } finally {
            server.stop(0);
        }
    }

    @Test
    public void postConnectivitySendsHeadersParamsAndBody() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext(
                "/post",
                exchange -> {
                    Assertions.assertEquals("token", exchange.getRequestHeaders().getFirst("X-Token"));
                    Assertions.assertEquals("a=1", exchange.getRequestURI().getQuery());
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    InputStream input = exchange.getRequestBody();
                    byte[] buffer = new byte[128];
                    int length;
                    while ((length = input.read(buffer)) != -1) {
                        output.write(buffer, 0, length);
                    }
                    Assertions.assertEquals(
                            "{\"name\":\"test\"}",
                            new String(output.toByteArray(), StandardCharsets.UTF_8));
                    exchange.sendResponseHeaders(204, -1);
                    exchange.close();
                });
        server.start();
        try {
            Map<String, String> requestParams = new HashMap<>();
            requestParams.put("url", "http://localhost:" + server.getAddress().getPort() + "/post");
            requestParams.put("method", "POST");
            requestParams.put("headers", "{\"X-Token\":\"token\"}");
            requestParams.put("params", "{\"a\":\"1\"}");
            requestParams.put("body", "{\"name\":\"test\"}");

            Assertions.assertTrue(
                    new HttpDataSourceChannel().checkDataSourceConnectivity("Http", requestParams));
        } finally {
            server.stop(0);
        }
    }
}
