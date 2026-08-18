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

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.util.OptionRule;

/** RabbitMQ datasource 参数定义。 */
public final class RabbitMQOptionRule {

    public static final Option<String> HOST =
            Options.key("host").stringType().noDefaultValue().withDescription("RabbitMQ 主机地址。");

    public static final Option<Integer> PORT =
            Options.key("port").intType().defaultValue(5672).withDescription("RabbitMQ 连接端口。");

    public static final Option<String> USERNAME =
            Options.key("username").stringType().noDefaultValue().withDescription("认证用户名。");

    public static final Option<String> PASSWORD =
            Options.key("password").stringType().noDefaultValue().withDescription("认证密码。");

    public static final Option<String> VIRTUAL_HOST =
            Options.key("virtual_host")
                    .stringType()
                    .defaultValue("/")
                    .withDescription("RabbitMQ 虚拟主机。");

    public static final Option<String> QUEUE_NAME =
            Options.key("queue_name").stringType().noDefaultValue().withDescription("队列名称。");

    public static final Option<String> EXCHANGE =
            Options.key("exchange").stringType().noDefaultValue().withDescription("交换机名称。");

    public static final Option<String> ROUTING_KEY =
            Options.key("routing_key").stringType().noDefaultValue().withDescription("路由键。");

    private RabbitMQOptionRule() {}

    public static OptionRule optionRule() {
        return OptionRule.builder()
                .required(HOST)
                .optional(PORT, USERNAME, PASSWORD, VIRTUAL_HOST)
                .build();
    }

    public static OptionRule metadataRule() {
        return OptionRule.builder().required(QUEUE_NAME).optional(EXCHANGE, ROUTING_KEY).build();
    }
}
