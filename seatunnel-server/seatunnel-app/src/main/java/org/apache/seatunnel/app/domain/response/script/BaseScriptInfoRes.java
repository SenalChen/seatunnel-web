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

package org.apache.seatunnel.app.domain.response.script;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
public class BaseScriptInfoRes {
    @Schema(description = "script id", implementation = int.class)
    private int id;

    @Schema(description = "script name", implementation = String.class)
    private String name;

    @Schema(description = "script status", implementation = String.class)
    private String status;

    @Schema(description = "script type")
    private byte type;

    @Schema(
            description = "script creator id",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = Integer.class)
    private Integer creatorId;

    @Schema(
            description = "script mender id",
            requiredMode = Schema.RequiredMode.REQUIRED,
            implementation = Integer.class)
    private Integer menderId;

    @Schema(description = "script create time", implementation = Date.class)
    private Date createTime;

    @Schema(description = "script update time", implementation = Date.class)
    private Date updateTime;
}
