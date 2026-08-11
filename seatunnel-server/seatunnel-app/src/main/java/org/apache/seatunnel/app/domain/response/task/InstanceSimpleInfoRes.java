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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
@Schema(name = "instanceSimpleInfoRes", description = "instance simple information")
public class InstanceSimpleInfoRes {
    @Schema(description = "instance id", implementation = Long.class)
    private long instanceId;

    @Schema(description = "job id", implementation = Long.class)
    private long jobId;

    @Schema(description = "instance name", implementation = String.class)
    private String instanceName;

    @Schema(description = "submit time", implementation = Date.class)
    private Date submitTime;

    @Schema(description = "start time", implementation = Date.class)
    private Date startTime;

    @Schema(description = "end time", implementation = Date.class)
    private Date endTime;

    @Schema(description = "next execution time", implementation = Date.class)
    private Date nextExecutionTime;

    @Schema(description = "task status", implementation = String.class)
    private String status;

    @Schema(description = "execution duration", implementation = String.class)
    private String executionDuration;

    @Schema(description = "retry times", implementation = Long.class)
    private long retryTimes;

    @Schema(description = "run frequency", implementation = String.class)
    private String runFrequency;
}
