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

import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SftpDataSourceChannelTest {

    @Test
    public void verifiesAndClosesClientOnSuccessfulConnectivityCheck() {
        AtomicBoolean verified = new AtomicBoolean();
        AtomicBoolean closed = new AtomicBoolean();
        SftpDataSourceChannel channel =
                new SftpDataSourceChannel(
                        config ->
                                new SftpDataSourceChannel.SftpClient() {
                                    @Override
                                    public void verifyCurrentDirectory() {
                                        verified.set(true);
                                    }

                                    @Override
                                    public void close() {
                                        closed.set(true);
                                    }
                                });

        assertTrue(channel.checkDataSourceConnectivity("SFTP", validParams()));
        assertTrue(verified.get());
        assertTrue(closed.get());
    }

    @Test
    public void closesClientAndSanitizesConnectivityFailure() {
        AtomicBoolean closed = new AtomicBoolean();
        SftpDataSourceChannel channel =
                new SftpDataSourceChannel(
                        config ->
                                new SftpDataSourceChannel.SftpClient() {
                                    @Override
                                    public void verifyCurrentDirectory() throws IOException {
                                        throw new IOException("authentication failed");
                                    }

                                    @Override
                                    public void close() {
                                        closed.set(true);
                                    }
                                });

        DataSourcePluginException exception =
                assertThrows(
                        DataSourcePluginException.class,
                        () -> channel.checkDataSourceConnectivity("SFTP", validParams()));
        assertTrue(closed.get());
        assertTrue(exception.getMessage().contains("host=example.com"));
        assertFalse(exception.getMessage().contains("secret-value"));
    }

    @Test
    public void rejectsAllMetadataDiscoveryOperations() {
        SftpDataSourceChannel channel = new SftpDataSourceChannel(config -> null);

        assertThrows(
                UnsupportedOperationException.class,
                () ->
                        channel.getTables(
                                "SFTP", validParams(), "default", Collections.emptyMap()));
        assertThrows(
                UnsupportedOperationException.class,
                () -> channel.getDatabases("SFTP", validParams()));
        assertThrows(
                UnsupportedOperationException.class,
                () -> channel.getTableFields("SFTP", validParams(), "default", "orders"));
        assertThrows(
                UnsupportedOperationException.class,
                () ->
                        channel.getTableFields(
                                "SFTP",
                                validParams(),
                                "default",
                                Arrays.asList("orders")));
    }

    @Test
    public void validatesSupportedMetadataFormatsCaseInsensitively() {
        SftpDataSourceChannel channel = new SftpDataSourceChannel(config -> null);
        for (SftpOptionRule.FileFormat format : SftpOptionRule.FileFormat.values()) {
            Map<String, String> metadata = new HashMap<>();
            metadata.put("path", "/incoming/orders");
            metadata.put("file_format_type", format.toString().toUpperCase(Locale.ROOT));
            if (format == SftpOptionRule.FileFormat.TEXT) {
                metadata.put("field_delimiter", ",");
            }
            assertTrue(channel.checkMetadataFieldIsRight(metadata));
        }

        Map<String, String> blankPath = validMetadata();
        blankPath.put("path", "  ");
        assertFalse(channel.checkMetadataFieldIsRight(blankPath));

        Map<String, String> unknownFormat = validMetadata();
        unknownFormat.put("file_format_type", "avro");
        assertFalse(channel.checkMetadataFieldIsRight(unknownFormat));

        Map<String, String> textWithoutDelimiter = validMetadata();
        textWithoutDelimiter.put("file_format_type", "text");
        assertFalse(channel.checkMetadataFieldIsRight(textWithoutDelimiter));
    }

    private static Map<String, String> validMetadata() {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("path", "/incoming/orders");
        metadata.put("file_format_type", "csv");
        return metadata;
    }

    private static Map<String, String> validParams() {
        Map<String, String> params = new HashMap<>();
        params.put("host", "example.com");
        params.put("port", "22");
        params.put("user", "seatunnel");
        params.put("password", "secret-value");
        return params;
    }
}
