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

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.util.OptionRule;

/** RocketMQ datasource 参数定义。 */
public final class RocketmqOptionRule {

    public static final Option<String> NAMESRV_ADDR =
            Options.key("namesrvAddr")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("RocketMQ NameServer 地址，多个地址使用逗号分隔。");

    public static final Option<String> ACCESS_CHANNEL =
            Options.key("accessChannel")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("RocketMQ 访问通道。");

    public static final Option<String> TOPIC =
            Options.key("topic").stringType().noDefaultValue().withDescription("主题名称。");

    public static final Option<String> TAG =
            Options.key("tag").stringType().noDefaultValue().withDescription("消息标签。");

    public static final Option<String> CONSUMER_GROUP =
            Options.key("consumerGroup").stringType().noDefaultValue().withDescription("消费组。");

    public static final Option<String> PRODUCER_GROUP =
            Options.key("producerGroup").stringType().noDefaultValue().withDescription("生产组。");

    private RocketmqOptionRule() {}

    public static OptionRule optionRule() {
        return OptionRule.builder().required(NAMESRV_ADDR).optional(ACCESS_CHANNEL).build();
    }

    public static OptionRule metadataRule() {
        return OptionRule.builder().required(TOPIC).optional(TAG).build();
    }
}
