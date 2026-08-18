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

import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;

import java.io.IOException;

final class SftpFileSystemClient implements SftpDataSourceChannel.SftpClient {

    private final FileSystem fileSystem;

    private SftpFileSystemClient(FileSystem fileSystem) {
        this.fileSystem = fileSystem;
    }

    static SftpFileSystemClient connect(SftpDataSourceConfig config) throws IOException {
        return new SftpFileSystemClient(
                FileSystem.newInstance(config.toUri(), config.toHadoopConfiguration()));
    }

    @Override
    public void verifyCurrentDirectory() throws IOException {
        fileSystem.listStatus(new Path("."));
    }

    @Override
    public void close() throws IOException {
        fileSystem.close();
    }
}
