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

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

final class SftpDataSourceConfig {

    private final String host;
    private final int port;
    private final String user;
    private final String password;

    private SftpDataSourceConfig(String host, int port, String user, String password) {
        this.host = host;
        this.port = port;
        this.user = user;
        this.password = password;
    }

    static SftpDataSourceConfig from(Map<String, String> requestParams) {
        String host = required(requestParams, SftpOptionRule.HOST.key());
        String portValue = required(requestParams, SftpOptionRule.PORT.key());
        String user = required(requestParams, SftpOptionRule.USER.key());
        String password = required(requestParams, SftpOptionRule.PASSWORD.key());
        int port;
        try {
            port = Integer.parseInt(portValue);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("SFTP port must be an integer", e);
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("SFTP port must be between 1 and 65535");
        }
        return new SftpDataSourceConfig(host, port, user, password);
    }

    URI toUri() {
        try {
            return new URI("sftp", null, host, port, "/", null, null);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid SFTP host: " + host, e);
        }
    }

    Configuration toHadoopConfiguration() {
        Configuration configuration = new Configuration();
        configuration.set(SFTPFileSystem.FS_SFTP_HOST, host);
        configuration.setInt(SFTPFileSystem.FS_SFTP_HOST_PORT, port);
        configuration.set(SFTPFileSystem.FS_SFTP_USER_PREFIX + host, user);
        configuration.set(
                SFTPFileSystem.FS_SFTP_PASSWORD_PREFIX + host + "." + user, password);
        configuration.set("fs.sftp.impl", SFTPFileSystem.class.getName());
        configuration.setBoolean("fs.sftp.impl.disable.cache", true);
        return configuration;
    }

    String safeContext() {
        return String.format("host=%s, port=%d, user=%s", host, port, user);
    }

    private static String required(Map<String, String> requestParams, String key) {
        if (requestParams == null) {
            throw new IllegalArgumentException("SFTP request parameters are required");
        }
        String value = requestParams.get(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("SFTP parameter " + key + " is required");
        }
        return value;
    }
}
