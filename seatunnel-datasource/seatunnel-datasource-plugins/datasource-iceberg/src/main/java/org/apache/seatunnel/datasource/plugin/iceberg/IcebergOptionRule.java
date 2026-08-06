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

package org.apache.seatunnel.datasource.plugin.iceberg;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;

public class IcebergOptionRule {

    public static final Option<String> CATALOG_NAME =
            Options.key("catalog_name")
                    .stringType()
                    .defaultValue("default_catalog")
                    .withDescription("iceberg catalog name");

    public static final Option<CatalogType> CATALOG_TYPE =
            Options.key("catalog_type")
                    .enumType(CatalogType.class)
                    .defaultValue(CatalogType.HIVE)
                    .withDescription("iceberg catalog type");

    public static final Option<String> URI =
            Options.key("uri").stringType().noDefaultValue().withDescription("catalog uri 必填");

    public static final Option<String> WAREHOUSE =
            Options.key("warehouse")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("catalog warehouse path");

    public static final Option<String> NAMESPACE =
            Options.key("namespace")
                    .stringType()
                    .defaultValue("default")
                    .withDescription("table namespace");

    public static final Option<String> TABLE =
            Options.key("table").stringType().noDefaultValue().withDescription("table name");

    public static final Option<String> USER =
            Options.key("user").stringType().noDefaultValue().withDescription("catalog user");

    public static final Option<String> PASSWORD =
            Options.key("password")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("catalog password");

    /** REST Catalog + S3 后端认证：访问密钥 ID。 */
    public static final Option<String> S3_ACCESS_KEY_ID =
            Options.key("s3.access-key-id")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("S3 访问密钥 ID，catalog_type=REST 且使用 S3 后端时必填。");

    /** REST Catalog + S3 后端认证：秘密访问密钥。 */
    public static final Option<String> S3_SECRET_ACCESS_KEY =
            Options.key("s3.secret-access-key")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("S3 秘密访问密钥，catalog_type=REST 且使用 S3 后端时必填。");

    /** REST Catalog + 自建 S3（MinIO / RustFS 等）服务端点地址。 */
    public static final Option<String> S3_ENDPOINT =
            Options.key("s3.endpoint")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("S3 服务端点，自建 S3 时必填，如 http://10.170.138.21:9000。");

    /** S3 区域，AWS SDK 需要，自建 S3 可填任意值。 */
    public static final Option<String> REGION =
            Options.key("region")
                    .stringType()
                    .defaultValue("us-east-1")
                    .withDescription("S3 区域，默认 us-east-1。");

    /** 是否启用路径风格访问，自建 S3 必须设置为 true。 */
    public static final Option<String> S3_PATH_STYLE_ACCESS =
            Options.key("s3.path-style-access")
                    .stringType()
                    .defaultValue("true")
                    .withDescription("是否使用路径风格访问 S3，自建 S3（MinIO / RustFS）须为 true，默认 true。");

    /** 是否启用远程签名，自建 S3 须设置为 false。 */
    public static final Option<String> S3_REMOTE_SIGNING_ENABLED =
            Options.key("s3.remote-signing-enabled")
                    .stringType()
                    .defaultValue("false")
                    .withDescription("是否启用远程签名，自建 S3 须为 false，默认 false。");

    /** Iceberg FileIO 实现类，REST + S3 场景固定使用 S3FileIO。 */
    public static final Option<String> IO_IMPL =
            Options.key("io-impl")
                    .stringType()
                    .defaultValue("org.apache.iceberg.aws.s3.S3FileIO")
                    .withDescription("Iceberg FileIO 实现类，REST + S3 场景使用 org.apache.iceberg.aws.s3.S3FileIO。");

    /** 客户端连接池缓存清理间隔（毫秒），0 表示禁用定期清理。 */
    public static final Option<Integer> CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS =
            Options.key("client.pool.cache-eviction-interval-ms")
                    .intType()
                    .defaultValue(0)
                    .withDescription("客户端连接池缓存清理间隔（毫秒），0 表示禁用定期清理，默认 0。");

    public enum CatalogType {
        HIVE,
        REST,
        HADOOP
    }
}
