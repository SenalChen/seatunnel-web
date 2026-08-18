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

package org.apache.seatunnel.app.domain.response.job;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Schema(name = "jobDefinitionResponse", description = "job definition response")
@Data
public class JobDefinitionRes {
    @Schema(description = "job definition id", implementation = Long.class)
    private long id;

    @Schema(description = "job name", implementation = String.class)
    private String name;

    @Schema(description = "job description", implementation = String.class)
    private String description;

    @Schema(description = "job type", implementation = String.class)
    private String jobType;

    @Schema(description = "create user id", implementation = Integer.class)
    private int createUserId;

    @Schema(description = "update user id", implementation = Integer.class)
    private int updateUserId;

    @Schema(description = "create user name", implementation = String.class)
    private String createUserName;

    @Schema(description = "update user name", implementation = String.class)
    private String updateUserName;

    @Schema(description = "job create time", implementation = String.class)
    private Date createTime;

    @Schema(description = "job update time", implementation = String.class)
    private Date updateTime;

    @Schema(description = "project code", implementation = Long.class)
    private long projectCode;

    @Schema(description = "project name", implementation = String.class)
    private String projectName;
}
