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

package org.apache.seatunnel.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.client.config.YamlClientConfigBuilder;
import com.hazelcast.core.HazelcastInstance;

import java.io.IOException;

@Configuration
public class HazelcastClientConfig {

    private final boolean connectionCheckEnabled;

    public HazelcastClientConfig(
            @Value("${seatunnel-web.engine.cluster-connection-check-enabled:true}")
                    boolean connectionCheckEnabled) {
        this.connectionCheckEnabled = connectionCheckEnabled;
    }

    @Bean(destroyMethod = "shutdown")
    public HazelcastInstance hazelcastInstance() {
        try {
            ClientConfig clientConfig =
                    new YamlClientConfigBuilder(
                                    new ClassPathResource("hazelcast-client.yaml").getInputStream())
                            .build();
            configureConnectionStrategy(clientConfig);
            return HazelcastClient.newHazelcastClient(clientConfig);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load Hazelcast client configuration", e);
        }
    }

    void configureConnectionStrategy(ClientConfig clientConfig) {
        clientConfig.getConnectionStrategyConfig().setAsyncStart(!connectionCheckEnabled);
    }
}
