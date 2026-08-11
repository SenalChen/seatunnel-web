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
import org.apache.seatunnel.app.dal.entity.JobDefinition;
import org.apache.seatunnel.app.domain.request.job.JobReq;
import org.apache.seatunnel.app.domain.response.PageInfo;
import org.apache.seatunnel.app.domain.response.job.JobDefinitionRes;
import org.apache.seatunnel.app.service.IJobDefinitionService;
import org.apache.seatunnel.app.service.IJobTaskService;
import org.apache.seatunnel.server.common.CodeGenerateUtils;
import org.apache.seatunnel.server.common.SeatunnelErrorEnum;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/seatunnel/api/v1/job/definition")
public class JobDefinitionController {

    @Resource private IJobDefinitionService jobService;

    @Resource private IJobTaskService jobTask;

    /**
     * create job definition
     *
     * @return created job id
     */
    @PostMapping
    @Operation(summary = "create job definition")
    Result<Long> createJobDefinition(@RequestBody JobReq jobReq)
            throws CodeGenerateUtils.CodeGenerateException {
        if (jobService.getJob(jobReq.getName()).isEmpty()) {
            return Result.success(jobService.createJob(jobReq));
        } else {
            return Result.failure(SeatunnelErrorEnum.TASK_NAME_ALREADY_EXISTS);
        }
    }

    @GetMapping
    @Operation(summary = "get job definition")
    Result<PageInfo<JobDefinitionRes>> getJobDefinition(
            @Parameter(description = "job name") @RequestParam(required = false) String searchName,
            @Parameter(description = "page num", required = true) @RequestParam Integer pageNo,
            @Parameter(description = "page size", required = true) @RequestParam Integer pageSize,
            @Parameter(description = "job mode") @RequestParam(required = false) String jobMode) {
        return Result.success(jobService.getJob(searchName, pageNo, pageSize, jobMode));
    }

    @GetMapping("/{jobId}")
    @Operation(summary = "get job definition")
    Result<JobDefinition> getJobDefinition(@PathVariable long jobId) {
        return Result.success(jobService.getJobDefinitionByJobId(jobId));
    }

    @DeleteMapping
    @Operation(summary = "delete job definition")
    Result<Void> deleteJobDefinition(
            @Parameter(description = "id", required = true) @RequestParam long id) {
        jobService.deleteJob(id);
        jobTask.deleteTaskByVersionId(id);
        return Result.success();
    }
}
