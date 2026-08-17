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

@Data
@Schema(name = "Virtual Table Field Request", description = "create ")
public class VirtualTableFieldReq {

    @Schema(
            description = "field name",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = String.class)
    private String fieldName;

    @Schema(
            description = "field type",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = String.class,
            example = "varchar")
    private String fieldType;

    @Schema(
            description = "field length; default false",
            implementation = Boolean.class,
            example = "true")
    private Boolean nullable;

    @Schema(description = "field default value", implementation = String.class, example = "10")
    private String defaultValue;

    @Schema(
            description = "primary key; default false, only one field can be primary key",
            implementation = Boolean.class,
            example = "true")
    private Boolean primaryKey;

    @Schema(
            description = "field comment",
            implementation = String.class,
            example = "this is a comment")
    private String fieldComment;

    @Schema(description = "field extra", implementation = String.class, example = "this is a extra")
    private String fieldExtra;
}
