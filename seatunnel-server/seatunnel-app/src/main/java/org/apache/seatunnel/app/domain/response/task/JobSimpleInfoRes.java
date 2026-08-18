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

package org.apache.seatunnel.app.domain.response.task;

import org.apache.seatunnel.engine.common.job.JobStatus;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Schema(name = "jobSimpleInfoRes", description = "job simple information")
@Data
@Builder
public class JobSimpleInfoRes {
    @Schema(description = "job id", implementation = Long.class)
    private Long jobId;

    @Schema(description = "script id", implementation = Long.class)
    private Integer scriptId;

    @Schema(description = "job name", implementation = String.class)
    @JsonProperty("datapipeName")
    private String jobName;

    @Schema(description = "job status", implementation = String.class)
    private JobStatus jobStatus;

    @Schema(description = "job plan", implementation = String.class)
    private String jobPlan;

    @Schema(description = "job is publish", implementation = Boolean.class)
    private Boolean publish;

    @Schema(description = "job creator", implementation = String.class)
    private String creatorName;

    @Schema(description = "job mender", implementation = String.class)
    private String menderName;

    @Schema(description = "job create time", implementation = String.class)
    private Date createTime;

    @Schema(description = "job update time", implementation = String.class)
    private Date updateTime;
}
