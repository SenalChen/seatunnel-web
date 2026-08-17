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

import org.apache.seatunnel.app.domain.request.task.ExecuteReq;

import org.junit.jupiter.api.Test;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OpenApiConfigTest {

    @Test
    public void testSeatunnelOpenApiMetadata() {
        OpenAPI openAPI = new OpenApiConfig().seatunnelOpenApi();

        assertEquals("seatunnel api docs", openAPI.getInfo().getTitle());
        assertEquals("1.0.0", openAPI.getInfo().getVersion());
        assertEquals("API description of Seatunnel", openAPI.getInfo().getDescription());
        assertEquals("https://seatunnel.apache.org/", openAPI.getInfo().getTermsOfService());
    }

    @Test
    public void testExecuteTypeAllowsFourValues() {
        Map<String, Schema> schemas = ModelConverters.getInstance().read(ExecuteReq.class);
        Schema<?> executeReqSchema = schemas.get("ExecuteReq");
        Schema<?> executeTypeSchema = executeReqSchema.getProperties().get("executeType");

        assertEquals(Arrays.asList(0, 1, 2, 3), executeTypeSchema.getEnum());
    }
}
