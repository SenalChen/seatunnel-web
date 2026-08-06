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

import org.apache.seatunnel.datasource.plugin.api.DataSourceFactory;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginInfo;
import org.apache.seatunnel.datasource.plugin.api.DatasourcePluginTypeEnum;

import org.junit.jupiter.api.Test;

import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SftpDataSourceFactoryTest {

    @Test
    public void exposesSftpFileDatasourceMetadataAndChannel() {
        SftpDataSourceFactory factory = new SftpDataSourceFactory();

        assertEquals("SFTP", factory.factoryIdentifier());
        assertEquals(1, factory.supportedDataSources().size());
        DataSourcePluginInfo info = factory.supportedDataSources().iterator().next();
        assertEquals("SFTP", info.getName());
        assertEquals(DatasourcePluginTypeEnum.FILE.getCode(), info.getType());
        assertEquals("1.0.0", info.getVersion());
        assertEquals("SftpFile", info.getIcon());
        assertTrue(info.getSupportVirtualTables());
        assertTrue(factory.createChannel() instanceof SftpDataSourceChannel);
    }

    @Test
    public void registersFactoryWithServiceLoader() {
        boolean serviceRegistered = false;
        for (DataSourceFactory candidate : ServiceLoader.load(DataSourceFactory.class)) {
            serviceRegistered |= "SFTP".equals(candidate.factoryIdentifier());
        }

        assertTrue(serviceRegistered);
    }
}
