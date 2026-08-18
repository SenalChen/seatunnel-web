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

import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginInfo;
import org.apache.seatunnel.datasource.plugin.api.DatasourcePluginTypeEnum;

public class IcebergDataSourceConfig {

    public static final String PLUGIN_NAME = "Iceberg";

    public static final DataSourcePluginInfo ICEBERG_DATASOURCE_PLUGIN_INFO =
            DataSourcePluginInfo.builder()
                    .name(PLUGIN_NAME)
                    .icon(PLUGIN_NAME)
                    .version("1.0.0")
                    .type(DatasourcePluginTypeEnum.STORAGE.getCode())
                    .build();

    public static final OptionRule OPTION_RULE =
            OptionRule.builder()
                    .required(
                            IcebergOptionRule.CATALOG_NAME,
                            IcebergOptionRule.CATALOG_TYPE,
                            IcebergOptionRule.URI,
                            IcebergOptionRule.WAREHOUSE)
                    .optional(
//                            IcebergOptionRule.USER,
//                            IcebergOptionRule.PASSWORD,
//                            IcebergOptionRule.NAMESPACE,
//                            IcebergOptionRule.TABLE,
                            IcebergOptionRule.IO_IMPL,
                            IcebergOptionRule.REGION,
                            IcebergOptionRule.S3_PATH_STYLE_ACCESS,
                            IcebergOptionRule.S3_REMOTE_SIGNING_ENABLED,
                            IcebergOptionRule.CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS)
                    .conditional(
                            IcebergOptionRule.CATALOG_TYPE,
                            IcebergOptionRule.CatalogType.REST,
                            IcebergOptionRule.S3_ACCESS_KEY_ID,
                            IcebergOptionRule.S3_SECRET_ACCESS_KEY,
                            IcebergOptionRule.S3_ENDPOINT)
                    .build();

    public static final OptionRule METADATA_RULE =
            OptionRule.builder()
                    .required(IcebergOptionRule.NAMESPACE)
                    .build();
}
