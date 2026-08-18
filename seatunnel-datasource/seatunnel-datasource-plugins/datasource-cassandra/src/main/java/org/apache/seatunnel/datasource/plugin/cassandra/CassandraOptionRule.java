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

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;

/** Cassandra datasource 参数定义。 */
public final class CassandraOptionRule {

    public static final Option<String> HOSTS =
            Options.key("hosts")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("Cassandra 联系点地址，多个节点使用逗号分隔。");

    public static final Option<Integer> PORT =
            Options.key("port").intType().defaultValue(9042).withDescription("Cassandra 连接端口。");

    public static final Option<String> DATACENTER =
            Options.key("datacenter")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("Cassandra 本地数据中心名称。");

    public static final Option<String> USERNAME =
            Options.key("username").stringType().noDefaultValue().withDescription("认证用户名。");

    public static final Option<String> PASSWORD =
            Options.key("password").stringType().noDefaultValue().withDescription("认证密码。");

    public static final Option<String> KEYSPACE =
            Options.key("keyspace").stringType().noDefaultValue().withDescription("目标 keyspace。");

    public static final Option<String> TABLE =
            Options.key("table").stringType().noDefaultValue().withDescription("目标表名。");

    private CassandraOptionRule() {}
}
