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

package org.apache.seatunnel.datasource.plugin.sftp;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.connectors.seatunnel.file.config.FileBaseOptions;
import org.apache.seatunnel.connectors.seatunnel.file.config.FileBaseSinkOptions;
import org.apache.seatunnel.connectors.seatunnel.file.config.FileBaseSourceOptions;

import java.util.Map;

public final class SftpOptionRule {

    public static final Option<String> HOST =
            Options.key("host")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("SFTP server host");
    public static final Option<Integer> PORT =
            Options.key("port")
                    .intType()
                    .defaultValue(22)
                    .withDescription("SFTP server port");
    public static final Option<String> USER =
            Options.key("user")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("SFTP server user");
    public static final Option<String> PASSWORD =
            Options.key("password")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("SFTP server password");
    public static final Option<String> PATH =
            Options.key("path")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("SFTP file path");
    public static final Option<FileFormat> FILE_FORMAT_TYPE =
            Options.key("file_format_type")
                    .enumType(FileFormat.class)
                    .noDefaultValue()
                    .withDescription("SFTP file format");
    public static final Option<String> FIELD_DELIMITER =
            Options.key("field_delimiter")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("Text field delimiter");
    public static final Option<Map<String, String>> SCHEMA =
            Options.key("schema")
                    .mapType()
                    .noDefaultValue()
                    .withDescription("SeaTunnel schema");
    public static final Option<Boolean> PARSE_PARTITION_FROM_PATH =
            Options.key("parse_partition_from_path")
                    .booleanType()
                    .noDefaultValue()
                    .withDescription("Parse partitions from the file path");
    public static final Option<String> DATE_FORMAT =
            Options.key("date_format")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("Date format");
    public static final Option<String> TIME_FORMAT =
            Options.key("time_format")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("Time format");
    public static final Option<String> DATETIME_FORMAT =
            Options.key("datetime_format")
                    .stringType()
                    .noDefaultValue()
                    .withDescription("Datetime format");

    private SftpOptionRule() {}

    public static OptionRule connectionRule() {
        return OptionRule.builder().required(HOST, PORT, USER, PASSWORD).build();
    }

    public static OptionRule metadataRule() {
        return OptionRule.builder()
                .required(PATH, FILE_FORMAT_TYPE)
                .conditional(
                        FILE_FORMAT_TYPE,
                        FileFormat.TEXT,
                        FIELD_DELIMITER,
                        FileBaseSourceOptions.SKIP_HEADER_ROW_NUMBER,
                        FileBaseSinkOptions.ROW_DELIMITER,
                        FileBaseSinkOptions.TXT_COMPRESS,
                        FileBaseSinkOptions.ENABLE_HEADER_WRITE,
                        SCHEMA,
                        FileBaseOptions.ENCODING)
                .conditional(
                        FILE_FORMAT_TYPE,
                        FileFormat.CSV,
                        FileBaseSourceOptions.SKIP_HEADER_ROW_NUMBER,
                        FileBaseSinkOptions.ROW_DELIMITER,
                        FileBaseSinkOptions.TXT_COMPRESS,
                        FileBaseSinkOptions.ENABLE_HEADER_WRITE,
                        SCHEMA,
                        FileBaseOptions.ENCODING)
                .conditional(
                        FILE_FORMAT_TYPE,
                        FileFormat.JSON,
                        FileBaseSinkOptions.ROW_DELIMITER,
                        FileBaseSinkOptions.TXT_COMPRESS,
                        SCHEMA,
                        FileBaseOptions.ENCODING)
                .conditional(FILE_FORMAT_TYPE, FileFormat.EXCEL, SCHEMA)
                .conditional(
                        FILE_FORMAT_TYPE,
                        FileFormat.XML,
                        FileBaseSourceOptions.XML_ROW_TAG,
                        FileBaseOptions.XML_USE_ATTR_FORMAT,
                        FileBaseSinkOptions.XML_ROOT_TAG,
                        SCHEMA,
                        FileBaseOptions.ENCODING)
                .conditional(FILE_FORMAT_TYPE, FileFormat.ORC, FileBaseSinkOptions.ORC_COMPRESS)
                .conditional(
                        FILE_FORMAT_TYPE,
                        FileFormat.PARQUET,
                        FileBaseSinkOptions.PARQUET_COMPRESS,
                        FileBaseSinkOptions.PARQUET_AVRO_WRITE_FIXED_AS_INT96,
                        FileBaseSinkOptions.PARQUET_AVRO_WRITE_TIMESTAMP_AS_INT96)
                .optional(PARSE_PARTITION_FROM_PATH, DATE_FORMAT, TIME_FORMAT, DATETIME_FORMAT)
                .build();
    }

    public enum FileFormat {
        TEXT("text"),
        CSV("csv"),
        PARQUET("parquet"),
        ORC("orc"),
        JSON("json"),
        EXCEL("excel"),
        XML("xml"),
        BINARY("binary");

        private final String value;

        FileFormat(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        } 
    }
}
