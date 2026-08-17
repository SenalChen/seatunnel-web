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

package org.apache.seatunnel.app.controller;

import org.apache.seatunnel.app.common.Result;
import org.apache.seatunnel.app.dal.entity.JobMetricsHistory;
import org.apache.seatunnel.app.domain.response.metrics.JobDAG;
import org.apache.seatunnel.app.domain.response.metrics.JobPipelineDetailMetricsRes;
import org.apache.seatunnel.app.domain.response.metrics.JobPipelineSummaryMetricsRes;
import org.apache.seatunnel.app.service.IJobMetricsService;
import org.apache.seatunnel.server.common.SeatunnelErrorEnum;
import org.apache.seatunnel.server.common.SeatunnelException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.annotation.Resource;

import java.io.IOException;
import java.util.List;

/**
 * @Description @ClassName JobMetricsController @Author zhang @Date 2023/7/6 18:30
 */
@RequestMapping("/seatunnel/api/v1/job/metrics")
@RestController
public class JobMetricsController {

    @Resource private IJobMetricsService jobMetricsService;

    @GetMapping("/detail")
    @Operation(summary = "get the job pipeline detail metrics")
    public Result<List<JobPipelineDetailMetricsRes>> detail(
            @Parameter(description = "jobInstanceId", required = true) @RequestParam
                    Long jobInstanceId)
            throws IOException {

        return Result.success(jobMetricsService.getJobPipelineDetailMetricsRes(jobInstanceId));
    }

    @GetMapping("/dag")
    @Operation(summary = "get the job pipeline dag")
    public Result<JobDAG> getJobDAG(
            @Parameter(description = "jobInstanceId", required = true) @RequestParam
                    Long jobInstanceId)
            throws JsonProcessingException {
        return Result.success(jobMetricsService.getJobDAG(jobInstanceId));
    }

    @GetMapping("/summary")
    @Operation(summary = "get the job pipeline summary metrics")
    public Result<List<JobPipelineSummaryMetricsRes>> summary(
            @Parameter(description = "jobInstanceId", required = true) @RequestParam
                    Long jobInstanceId)
            throws IOException {
        return Result.success(jobMetricsService.getJobPipelineSummaryMetrics(jobInstanceId));
    }

    @GetMapping("/history")
    public Result<List<JobMetricsHistory>> getJobMetricsHistory(
            @RequestParam("jobInstanceId") Long jobInstanceId,
            @RequestParam(value = "startTime", required = false) String startTime,
            @RequestParam(value = "endTime", required = false) String endTime) {
        if (jobInstanceId == null) {
            throw new SeatunnelException(
                    SeatunnelErrorEnum.UNKNOWN, "jobInstanceId cannot be null");
        }
        return Result.success(
                jobMetricsService.getJobMetricsHistory(jobInstanceId, startTime, endTime));
    }
}
