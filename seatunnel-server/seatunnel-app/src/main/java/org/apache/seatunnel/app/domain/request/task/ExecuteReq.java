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

package org.apache.seatunnel.app.domain.request.task;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.Date;
import java.util.Map;

@Data
public class ExecuteReq {
    @Schema(
            description = "script id",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = Integer.class,
            hidden = true)
    private Long objectId;

    @Schema(
            description = "object type",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = Integer.class)
    private Integer objectType;

    @Schema(
            description = "execute content",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = String.class)
    private String content;

    @Schema(
            description = "operator id",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = Integer.class,
            hidden = true)
    private Integer operatorId;

    @Schema(
            description = "script params",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = Map.class)
    @NotEmpty
    private Map<String, Object> params;

    @Schema(
            description = "execute type",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = Integer.class,
            allowableValues = {"0", "1", "2", "3"})
    private Integer executeType;

    @Schema(description = "start time", implementation = Date.class, hidden = true)
    private Date startTime = new Date();

    @Schema(description = "end time", implementation = Date.class, hidden = true)
    private Date endTime = new Date();

    @Schema(description = "parallelism number", implementation = Integer.class, hidden = true)
    private Integer parallelismNum = 1;
}
