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

import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.datasource.plugin.api.DataSourceChannel;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;
import org.apache.seatunnel.datasource.plugin.api.model.TableField;

import lombok.NonNull;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class SftpDataSourceChannel implements DataSourceChannel {

    interface SftpClient extends AutoCloseable {

        void verifyCurrentDirectory() throws IOException;

        @Override
        void close() throws IOException;
    }

    @FunctionalInterface
    interface SftpClientFactory {

        SftpClient connect(SftpDataSourceConfig config) throws IOException;
    }

    private final SftpClientFactory clientFactory;

    public SftpDataSourceChannel() {
        this(SftpFileSystemClient::connect);
    }

    SftpDataSourceChannel(SftpClientFactory clientFactory) {
        this.clientFactory = clientFactory;
    }

    @Override
    public OptionRule getDataSourceOptions(@NonNull String pluginName) {
        return SftpOptionRule.connectionRule();
    }

    @Override
    public OptionRule getDatasourceMetadataFieldsByDataSourceName(@NonNull String pluginName) {
        return SftpOptionRule.metadataRule();
    }

    @Override
    public List<String> getTables(
            @NonNull String pluginName,
            Map<String, String> requestParams,
            String database,
            Map<String, String> options) {
        throw new UnsupportedOperationException(
                "getTables is not supported for SFTP datasource");
    }

    @Override
    public List<String> getDatabases(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        throw new UnsupportedOperationException(
                "getDatabases is not supported for SFTP datasource");
    }

    @Override
    public boolean checkDataSourceConnectivity(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        SftpDataSourceConfig config = SftpDataSourceConfig.from(requestParams);
        try (SftpClient client = clientFactory.connect(config)) {
            client.verifyCurrentDirectory();
            return true;
        } catch (IOException e) {
            throw new DataSourcePluginException(
                    "Check SFTP connectivity failed for " + config.safeContext(), e);
        }
    }

    @Override
    public List<TableField> getTableFields(
            @NonNull String pluginName,
            @NonNull Map<String, String> requestParams,
            @NonNull String database,
            @NonNull String table) {
        throw new UnsupportedOperationException(
                "getTableFields is not supported for SFTP datasource");
    }

    @Override
    public Map<String, List<TableField>> getTableFields(
            @NonNull String pluginName,
            @NonNull Map<String, String> requestParams,
            @NonNull String database,
            @NonNull List<String> tables) {
        throw new UnsupportedOperationException(
                "getTableFields is not supported for SFTP datasource");
    }

    @Override
    public Boolean checkMetadataFieldIsRight(Map<String, String> requestParams) {
        if (requestParams == null || isBlank(requestParams.get(SftpOptionRule.PATH.key()))) {
            return false;
        }

        String formatValue = requestParams.get(SftpOptionRule.FILE_FORMAT_TYPE.key());
        SftpOptionRule.FileFormat matchedFormat = null;
        for (SftpOptionRule.FileFormat format : SftpOptionRule.FileFormat.values()) {
            if (format.toString().equalsIgnoreCase(formatValue)) {
                matchedFormat = format;
                break;
            }
        }
        if (matchedFormat == null) {
            return false;
        }
        return matchedFormat != SftpOptionRule.FileFormat.TEXT
                || !isBlank(requestParams.get(SftpOptionRule.FIELD_DELIMITER.key()));
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
