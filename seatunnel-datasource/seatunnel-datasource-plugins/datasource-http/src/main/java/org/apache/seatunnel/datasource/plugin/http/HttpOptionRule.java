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

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.util.OptionRule;

import java.util.Map;

public class HttpOptionRule {

    public static final Option<String> URL =
            Options.key("url").stringType().noDefaultValue().withDescription("HTTP request URL");
    public static final Option<MethodType> METHOD =
            Options.key("method")
                    .enumType(MethodType.class)
                    .defaultValue(MethodType.GET)
                    .withDescription("HTTP request method, GET or POST");
    public static final Option<Map<String, String>> HEADERS =
            Options.key("headers").mapType().noDefaultValue().withDescription("HTTP headers");
    public static final Option<Map<String, String>> PARAMS =
            Options.key("params").mapType().noDefaultValue().withDescription("HTTP parameters");
    public static final Option<String> BODY =
            Options.key("body").stringType().noDefaultValue().withDescription("HTTP request body");
    public static final Option<Map<String, String>> PAGEING =
            Options.key("pageing").mapType().noDefaultValue().withDescription("HTTP pagination");
    public static final Option<Map<String, String>> JSON_FIELD =
            Options.key("json_field").mapType().noDefaultValue().withDescription("JSONPath fields");
    public static final Option<String> CONTENT_FIELD =
            Options.key("content_field")
                    .stringType()
                    .noDefaultValue()  
                    .withDescription("JSONPath content field");
    public static final Option<String> FORMAT =
            Options.key("format").stringType().defaultValue("text").withDescription("Response format");
    public static final Option<Integer> POLL_INTERVAL_MILLIS =
            Options.key("poll_interval_millis")
                    .intType()
                    .noDefaultValue()
                    .withDescription("Stream poll interval");
    public static final Option<Integer> RETRY =
            Options.key("retry").intType().noDefaultValue().withDescription("HTTP retry count");
    public static final Option<Integer> RETRY_BACKOFF_MULTIPLIER_MS =

            Options.key("retry_backoff_multiplier_ms")
                    .intType()
                    .defaultValue(100)
                    .withDescription("HTTP retry backoff multiplier");
    public static final Option<Integer> RETRY_BACKOFF_MAX_MS =
            Options.key("retry_backoff_max_ms")
                    .intType()
                    .defaultValue(10000)
                    .withDescription("HTTP retry backoff maximum");
    public static final Option<Boolean> ENABLE_MULTI_LINES =
            Options.key("enable_multi_lines")
                    .booleanType()
                    .defaultValue(false)
                    .withDescription("Enable multiple lines");
    public static final Option<Integer> CONNECT_TIMEOUT_MS =
            Options.key("connect_timeout_ms")
                    .intType()
                    .defaultValue(12000)
                    .withDescription("Connection timeout");
    public static final Option<Integer> SOCKET_TIMEOUT_MS =
            Options.key("socket_timeout_ms")
                    .intType()
                    .defaultValue(60000)
                    .withDescription("Socket timeout");
    public static final Option<Boolean> KEEP_PARAMS_AS_FORM =
            Options.key("keep_params_as_form")
                    .booleanType()
                    .defaultValue(false)
                    .withDescription("Keep params as form");
    public static final Option<Boolean> KEEP_PAGE_PARAM_AS_HTTP_PARAM =
            Options.key("keep_page_param_as_http_param")
                    .booleanType()
                    .defaultValue(false)
                    .withDescription("Keep page params as HTTP params");

    public static OptionRule optionRule() {
        return OptionRule.builder()
                .required(URL, METHOD)
                .optional(
                        HEADERS,
                        PARAMS,
                        BODY,
                        PAGEING,
                        JSON_FIELD,
                        CONTENT_FIELD,
                        FORMAT,
                        POLL_INTERVAL_MILLIS,
                        RETRY,
                        RETRY_BACKOFF_MULTIPLIER_MS,
                        RETRY_BACKOFF_MAX_MS,
                        ENABLE_MULTI_LINES,
                        CONNECT_TIMEOUT_MS,
                        SOCKET_TIMEOUT_MS,
                        KEEP_PARAMS_AS_FORM,
                        KEEP_PAGE_PARAM_AS_HTTP_PARAM)
                .build();
    }

    public static OptionRule metadataRule() {
        return OptionRule.builder().required().build();
    }

    public enum MethodType {
        GET,
        POST,
        DELETE,
        PUT
    }
}
