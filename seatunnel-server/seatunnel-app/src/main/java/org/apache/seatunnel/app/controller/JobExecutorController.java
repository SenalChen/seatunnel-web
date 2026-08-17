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
import org.apache.seatunnel.app.domain.dto.job.SeaTunnelJobInstanceDto;
import org.apache.seatunnel.app.domain.request.job.JobExecParam;
import org.apache.seatunnel.app.domain.response.executor.JobExecutionStatus;
import org.apache.seatunnel.app.domain.response.executor.JobExecutorRes;
import org.apache.seatunnel.app.service.IJobExecutorService;
import org.apache.seatunnel.app.service.IJobInstanceService;
import org.apache.seatunnel.app.service.ITaskInstanceService;
import org.apache.seatunnel.server.common.SeatunnelErrorEnum;
import org.apache.seatunnel.server.common.SeatunnelException;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
@RequestMapping("/seatunnel/api/v1/job/executor")
@RestController
public class JobExecutorController {

    @Resource IJobExecutorService jobExecutorService;
    @Resource private IJobInstanceService jobInstanceService;
    @Resource private ITaskInstanceService<SeaTunnelJobInstanceDto> taskInstanceService;

    @PostMapping("/execute")
    @Operation(summary = "Execute synchronization tasks")
    public Result<Long> jobExecutor(
            @Parameter(description = "jobDefineId", required = true) @RequestParam("jobDefineId")
                    Long jobDefineId,
            @RequestBody(required = false) JobExecParam executeParam) {
        return jobExecutorService.jobExecute(jobDefineId, executeParam);
    }

    @GetMapping("/resource")
    @Operation(summary = "get the resource for job executor")
    public Result<JobExecutorRes> resource(
            @Parameter(description = "Job define id", required = true) @RequestParam
                    Long jobDefineId)
            throws IOException {
        try {
            JobExecutorRes executeResource =
                    jobInstanceService.createExecuteResource(jobDefineId, null);
            return Result.success(executeResource);
        } catch (Exception e) {
            log.error("Get the resource for job executor error", e);
            throw new SeatunnelException(SeatunnelErrorEnum.ILLEGAL_STATE, e.getMessage());
        }
    }

    @GetMapping("/pause")
    public Result<Void> jobPause(
            @Parameter(description = "jobInstanceId", required = true) @RequestParam
                    Long jobInstanceId) {
        return jobExecutorService.jobPause(jobInstanceId);
    }

    @GetMapping("/restore")
    public Result<Void> jobRestore(
            @Parameter(description = "jobInstanceId", required = true) @RequestParam
                    Long jobInstanceId) {
        return jobExecutorService.jobStore(jobInstanceId);
    }

    @GetMapping("/status")
    @Operation(summary = "get job execution status")
    Result<JobExecutionStatus> getJobExecutionStatus(
            @Parameter(description = "jobInstanceId", required = true) @RequestParam
                    Long jobInstanceId) {
        return taskInstanceService.getJobExecutionStatus(jobInstanceId);
    }

    @GetMapping("/detail")
    @Operation(summary = "get job execution status and some more details")
    Result<SeaTunnelJobInstanceDto> getJobExecutionDetail(
            @Parameter(description = "jobInstanceId", required = true) @RequestParam
                    Long jobInstanceId) {
        return taskInstanceService.getJobExecutionDetail(jobInstanceId);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "Deletes given job instance id")
    Result<Void> deleteJobInstance(
            @Parameter(description = "jobInstanceId", required = true) @RequestParam
                    Long jobInstanceId) {
        return taskInstanceService.deleteJobInstanceById(jobInstanceId);
    }
}
