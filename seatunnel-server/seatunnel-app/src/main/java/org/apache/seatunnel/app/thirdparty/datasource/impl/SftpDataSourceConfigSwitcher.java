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

package org.apache.seatunnel.app.thirdparty.datasource.impl;

import org.apache.seatunnel.shade.com.typesafe.config.Config;
import org.apache.seatunnel.shade.com.typesafe.config.ConfigValueFactory;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.api.configuration.util.RequiredOption;
import org.apache.seatunnel.app.domain.request.connector.BusinessMode;
import org.apache.seatunnel.app.domain.request.job.DataSourceOption;
import org.apache.seatunnel.app.domain.request.job.SelectTableFields;
import org.apache.seatunnel.app.domain.response.datasource.VirtualTableDetailRes;
import org.apache.seatunnel.app.dynamicforms.FormStructure;
import org.apache.seatunnel.app.thirdparty.datasource.AbstractDataSourceConfigSwitcher;
import org.apache.seatunnel.app.thirdparty.datasource.DataSourceConfigSwitcher;
import org.apache.seatunnel.common.constants.PluginType;

import org.apache.commons.lang3.StringUtils;

import com.google.auto.service.AutoService;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

@AutoService(DataSourceConfigSwitcher.class)
public class SftpDataSourceConfigSwitcher extends AbstractDataSourceConfigSwitcher {
    private static final String K_PATH = "path";
    private static final String K_FILE_FORMAT_TYPE = "file_format_type";
    private static final String K_FIELD_DELIMITER = "field_delimiter";
    private static final String K_SCHEMA = "schema";
    private static final String K_PARSE_PARTITION_FROM_PATH = "parse_partition_from_path";
    private static final String K_DATE_FORMAT = "date_format";
    private static final String K_TIME_FORMAT = "time_format";
    private static final String K_DATETIME_FORMAT = "datetime_format";
    private static final String K_SKIP_HEADER_ROW_NUMBER = "skip_header_row_number";
    private static final String K_XML_ROW_TAG = "xml_row_tag";
    private static final String K_XML_USE_ATTR_FORMAT = "xml_use_attr_format";
    private static final String K_ENCODING = "encoding";
    private static final String K_ROW_DELIMITER = "row_delimiter";
    private static final String K_COMPRESS_CODEC = "compress_codec";
    private static final String K_ENABLE_HEADER_WRITE = "enable_header_write";
    private static final String K_PARQUET_AVRO_WRITE_FIXED_AS_INT96 =
            "parquet_avro_write_fixed_as_int96";
    private static final String K_PARQUET_AVRO_WRITE_TIMESTAMP_AS_INT96 =
            "parquet_avro_write_timestamp_as_int96";
    private static final String K_XML_ROOT_TAG = "xml_root_tag";
    private static final String NULL_FORMAT = "null_format";
    private static final String FILENAME_EXTENSION = "filename_extension";
    private static final String READ_COLUMNS = "read_columns";
    private static final String PARALLELISM = "parallelism";
    private static final String FILE_FILTER = "file_filter_pattern";

    private static final String HOST = "host";
    private static final String PORT = "port";
    private static final String USER = "user";
    private static final String PASSWORD = "password";


    private static final String MULTI_TABLE_SINK_REPLICA = "multi_table_sink_replica";
    private static final String CUSTOM_FILENAME = "custom_filename";
    private static final String FILE_NAME_EXPRESSION = "file_name_expression";
    private static final String FILENAME_TIME_FORMAT = "filename_time_format";
    private static final String HAVE_PARTITION = "have_partition";
    private static final String PARTITION_BY = "partition_by";
    private static final String PARTITION_DIR_EXPRESSION = "partition_dir_expression";
    private static final String IS_PARTITION_FIELD_WRITE_IN_FILE = "is_partition_field_write_in_file";
    private static final String SINK_COLUMNS = "sink_columns";
    private static final String IS_ENABLE_TRANSACTION = "is_enable_transaction";
    private static final String SINGLE_FILE_MODE = "single_file_mode";
    private static final String BATCH_SIZE = "batch_size";
    private static final String CREATE_EMPTY_FILE = "create_empty_file_when_no_data";
    private static final String TMP_PATH = "tmp_path";


    private static final List<String> SOURCE_VIRTUAL_TABLE_CONFIG_KEYS =
            Arrays.asList(
                    K_FIELD_DELIMITER,
                    K_PARSE_PARTITION_FROM_PATH,
                    K_DATE_FORMAT,
                    K_TIME_FORMAT,
                    K_DATETIME_FORMAT,
                    K_SKIP_HEADER_ROW_NUMBER,
                    K_XML_ROW_TAG,
                    K_XML_USE_ATTR_FORMAT,
                    K_ENCODING);

    private static final List<String> SINK_VIRTUAL_TABLE_CONFIG_KEYS =
            Arrays.asList(
                    K_FIELD_DELIMITER,
                    K_DATE_FORMAT,
                    K_TIME_FORMAT,
                    K_DATETIME_FORMAT,
                    K_ROW_DELIMITER,
                    K_COMPRESS_CODEC,
                    K_ENABLE_HEADER_WRITE,
                    K_PARQUET_AVRO_WRITE_FIXED_AS_INT96,
                    K_PARQUET_AVRO_WRITE_TIMESTAMP_AS_INT96,
                    K_XML_ROOT_TAG,
                    K_XML_ROW_TAG,
                    K_XML_USE_ATTR_FORMAT,
                    K_ENCODING,
                    MULTI_TABLE_SINK_REPLICA,
                    HAVE_PARTITION,
                    PARTITION_BY,
                    PARTITION_DIR_EXPRESSION,
                    IS_PARTITION_FIELD_WRITE_IN_FILE,
                    SINK_COLUMNS,
                    IS_ENABLE_TRANSACTION,
                    SINGLE_FILE_MODE,
                    BATCH_SIZE,
                    CREATE_EMPTY_FILE,
                    TMP_PATH);

    private static final List<String> VIRTUAL_TABLE_KEYS =
            Arrays.asList(
                    K_PATH,
                    K_FILE_FORMAT_TYPE,
                    K_FIELD_DELIMITER,
                    K_PARSE_PARTITION_FROM_PATH,
                    K_DATE_FORMAT,
                    K_TIME_FORMAT,
                    K_DATETIME_FORMAT,
                    K_SKIP_HEADER_ROW_NUMBER,
                    K_XML_ROW_TAG,
                    K_XML_USE_ATTR_FORMAT,
                    K_ENCODING,
                    K_ROW_DELIMITER,
                    K_COMPRESS_CODEC,
                    K_ENABLE_HEADER_WRITE,
                    K_PARQUET_AVRO_WRITE_FIXED_AS_INT96,
                    K_PARQUET_AVRO_WRITE_TIMESTAMP_AS_INT96,
                    K_XML_ROOT_TAG,
                    FILENAME_EXTENSION,
                    FILE_FILTER,
                    READ_COLUMNS,
                    PARALLELISM,
                    HOST,
                    PORT,
                    USER,
                    PASSWORD,
                    NULL_FORMAT);

    @Override
    public String getDataSourceName() {
        return "SFTP";
    }

    @Override
    public FormStructure filterOptionRule(
            String connectorName,
            OptionRule dataSourceOptionRule,
            OptionRule virtualTableOptionRule,
            BusinessMode businessMode,
            PluginType pluginType,
            OptionRule connectorOptionRule,
            List<RequiredOption> addRequiredOptions,
            List<Option<?>> addOptionalOptions,
            List<String> excludedKeys) {
        if (PluginType.SOURCE.equals(pluginType)) {
            excludedKeys.addAll(VIRTUAL_TABLE_KEYS);
        } else if (PluginType.SINK.equals(pluginType)) {
            excludedKeys.addAll(SINK_VIRTUAL_TABLE_CONFIG_KEYS);
        } else {
            throw new UnsupportedOperationException("Unsupported plugin type: " + pluginType);
        }
        if (PluginType.SOURCE.equals(pluginType)) {
            excludedKeys.add(K_SCHEMA);
        }
        return super.filterOptionRule(
                connectorName,
                dataSourceOptionRule,
                virtualTableOptionRule,
                businessMode,
                pluginType,
                connectorOptionRule,
                addRequiredOptions,
                addOptionalOptions,
                excludedKeys);
    }

    @Override
    public Config mergeDatasourceConfig(
            Config dataSourceInstanceConfig,
            VirtualTableDetailRes virtualTableDetail,
            DataSourceOption dataSourceOption,
            SelectTableFields selectTableFields,
            BusinessMode businessMode,
            PluginType pluginType,
            Config connectorConfig) {
        checkNotNull(virtualTableDetail, "SFTP virtual table cannot be null");
        Map<String, String> properties =
                checkNotNull(
                        virtualTableDetail.getDatasourceProperties(),
                        "SFTP virtual table properties cannot be null");
        String path = properties.get(K_PATH);
        String fileFormatType = properties.get(K_FILE_FORMAT_TYPE);
        checkArgument(StringUtils.isNotBlank(path), "SFTP virtual table path cannot be blank");
        checkArgument(
                StringUtils.isNotBlank(fileFormatType),
                "SFTP virtual table file_format_type cannot be blank");

        connectorConfig =
                connectorConfig
                        .withValue(K_PATH, ConfigValueFactory.fromAnyRef(path))
                        .withValue(
                                K_FILE_FORMAT_TYPE,
                                ConfigValueFactory.fromAnyRef(fileFormatType));
        List<String> virtualTableConfigKeys =
                PluginType.SOURCE.equals(pluginType)
                        ? SOURCE_VIRTUAL_TABLE_CONFIG_KEYS
                        : SINK_VIRTUAL_TABLE_CONFIG_KEYS;
        for (String key : virtualTableConfigKeys) {
            connectorConfig = withOptionalValue(connectorConfig, properties, key);
        }

        if (PluginType.SOURCE.equals(pluginType)) {
            connectorConfig =
                    connectorConfig.withValue(
                            K_SCHEMA,
                            KafkaKingbaseDataSourceConfigSwitcher.SchemaGenerator
                                    .generateSchemaBySelectTableFields(
                                            virtualTableDetail, selectTableFields)
                                    .root());
        }
        return super.mergeDatasourceConfig(
                dataSourceInstanceConfig,
                virtualTableDetail,
                dataSourceOption,
                selectTableFields,
                businessMode,
                pluginType,
                connectorConfig);
    }

    private Config withOptionalValue(
            Config config, Map<String, String> properties, String key) {
        String value = properties.get(key);
        if (StringUtils.isBlank(value)) {
            return config;
        }
        return config.withValue(key, ConfigValueFactory.fromAnyRef(value));
    }
}
