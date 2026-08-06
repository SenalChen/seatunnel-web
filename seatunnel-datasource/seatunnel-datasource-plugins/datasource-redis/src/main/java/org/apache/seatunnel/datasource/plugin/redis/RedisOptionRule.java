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

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.util.OptionRule;

public class RedisOptionRule {

    public static final Option<String> MODE =
            Options.key("mode")
                    .stringType()
                    .defaultValue("SINGLE")
                    .withDescription("redis mode, support SINGLE or CLUSTER");

    public static final Option<String> HOST =
            Options.key("host")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("redis hostname or ip");

    public static final Option<Integer> PORT =
            Options.key("port").intType().defaultValue(6379).withDescription("redis port");

    public static final Option<String> AUTH =
            Options.key("auth")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("redis authentication password");

    public static final Option<String> USER =
            Options.key("user")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("redis authentication user");

    public static final Option<Integer> DB_NUM =
            Options.key("db_num")
                    .intType()
                    .defaultValue(0)
                    .withDescription("redis database index, default 0");

    public static final Option<String> NODES =
            Options.key("nodes")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("redis cluster nodes, e.g. host1:6379,host2:6379");

    public static final Option<String> KEYS =
            Options.key("keys")
                    .stringType()
                    .defaultValue("*")
                    .withDescription("redis key pattern for source");

    public static final Option<String> KEY =
            Options.key("key")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("redis key for sink");

    public static final Option<String> DATA_TYPE =
            Options.key("data_type")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("redis data type");

    private RedisOptionRule() {}

    public static OptionRule optionRule() {
        return OptionRule.builder()
                .required(MODE)
                .optional(HOST, PORT, AUTH, USER, DB_NUM, NODES, DATA_TYPE)
                .build();
    }

    public static OptionRule metadataRule() {
        return OptionRule.builder().optional(KEYS, KEY).build();
    }
}
