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

package org.apache.seatunnel.app.domain.request.datasource;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Schema(name = "VirtualTable Request", description = "virtual table info")
public class VirtualTableReq {

    @Schema(
            description = "datasource id",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = String.class)
    private String datasourceId;

    @Schema(
            description = "database name",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = String.class)
    private String databaseName;

    @Schema(
            description = "table name",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = String.class)
    private String tableName;

    @Schema(description = "table description", implementation = String.class)
    private String description;

    @Schema(description = "table properties", implementation = Map.class)
    private Map<String, String> databaseProperties;

    @Schema(description = "table fields", implementation = List.class)
    private List<VirtualTableFieldReq> tableFields;
}
