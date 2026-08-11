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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DotenvIntegrationTest {

    private static final String TEST_KEY = "SEATUNNEL_DOTENV_TEST_VALUE";

    @TempDir Path dotenvDirectory;

    @Test
    public void testLoadsDotenvIntoSpringEnvironmentAndSystemProperties() throws Exception {
        Files.writeString(dotenvDirectory.resolve(".env"), TEST_KEY + "=local-test-value\n");
        String previousDirectory = System.getProperty("springdotenv.directory");
        String previousExport = System.getProperty("springdotenv.exportToSystemProperties");
        String previousValue = System.getProperty(TEST_KEY);
        System.setProperty("springdotenv.directory", dotenvDirectory.toString());
        System.setProperty("springdotenv.exportToSystemProperties", "true");

        try (ConfigurableApplicationContext context =
                new SpringApplicationBuilder(TestApplication.class)
                        .web(WebApplicationType.NONE)
                        .run()) {
            assertEquals("local-test-value", context.getEnvironment().getProperty(TEST_KEY));
            assertEquals("local-test-value", System.getProperty(TEST_KEY));
        } finally {
            restore("springdotenv.directory", previousDirectory);
            restore("springdotenv.exportToSystemProperties", previousExport);
            restore(TEST_KEY, previousValue);
            Files.deleteIfExists(dotenvDirectory.resolve(".env"));
            Files.deleteIfExists(dotenvDirectory);
        }
    }

    private static void restore(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    @SpringBootConfiguration
    static class TestApplication {}
}
