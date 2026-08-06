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

import org.apache.seatunnel.connectors.seatunnel.file.sftp.system.SFTPFileSystem;

import org.apache.hadoop.conf.Configuration;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SftpDataSourceConfigTest {

    @Test
    public void convertsValidatedCredentialsToRuntimeConfiguration() {
        SftpDataSourceConfig config = SftpDataSourceConfig.from(validParams());

        assertEquals("sftp://example.com:22/", config.toUri().toString());
        Configuration hadoop = config.toHadoopConfiguration();
        assertEquals("example.com", hadoop.get(SFTPFileSystem.FS_SFTP_HOST));
        assertEquals(22, hadoop.getInt(SFTPFileSystem.FS_SFTP_HOST_PORT, -1));
        assertEquals(
                "seatunnel",
                hadoop.get(SFTPFileSystem.FS_SFTP_USER_PREFIX + "example.com"));
        assertEquals(
                "secret-value",
                hadoop.get(
                        SFTPFileSystem.FS_SFTP_PASSWORD_PREFIX
                                + "example.com.seatunnel"));
        assertEquals(SFTPFileSystem.class.getName(), hadoop.get("fs.sftp.impl"));
        assertTrue(hadoop.getBoolean("fs.sftp.impl.disable.cache", false));
        assertFalse(config.safeContext().contains("secret-value"));
        assertEquals("host=example.com, port=22, user=seatunnel", config.safeContext());
    }

    @Test
    public void rejectsMissingOrBlankCredentials() {
        Map<String, String> withoutHost = validParams();
        withoutHost.remove("host");
        assertThrows(
                IllegalArgumentException.class, () -> SftpDataSourceConfig.from(withoutHost));

        Map<String, String> blankPassword = validParams();
        blankPassword.put("password", "   ");
        assertThrows(
                IllegalArgumentException.class, () -> SftpDataSourceConfig.from(blankPassword));
    }

    @Test
    public void rejectsInvalidPorts() {
        assertThrows(
                IllegalArgumentException.class,
                () -> SftpDataSourceConfig.from(paramsWithPort("not-a-number")));
        assertThrows(
                IllegalArgumentException.class,
                () -> SftpDataSourceConfig.from(paramsWithPort("0")));
        assertThrows(
                IllegalArgumentException.class,
                () -> SftpDataSourceConfig.from(paramsWithPort("65536")));
    }

    private static Map<String, String> paramsWithPort(String port) {
        Map<String, String> params = validParams();
        params.put("port", port);
        return params;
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
