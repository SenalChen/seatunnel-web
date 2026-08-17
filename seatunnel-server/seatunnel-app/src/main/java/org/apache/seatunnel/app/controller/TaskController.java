/// *
// * Licensed to the Apache Software Foundation (ASF) under one or more
// * contributor license agreements.  See the NOTICE file distributed with
// * this work for additional information regarding copyright ownership.
// * The ASF licenses this file to You under the Apache License, Version 2.0
// * (the "License"); you may not use this file except in compliance with
// * the License.  You may obtain a copy of the License at
// *
// *    http://www.apache.org/licenses/LICENSE-2.0
// *
// * Unless required by applicable law or agreed to in writing, software
// * distributed under the License is distributed on an "AS IS" BASIS,
// * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// * See the License for the specific language governing permissions and
// * limitations under the License.
// */
//
// package org.apache.seatunnel.app.controller;
//
// import org.apache.seatunnel.app.aspect.UserId;
// import org.apache.seatunnel.app.common.Result;
// import org.apache.seatunnel.app.domain.request.task.ExecuteReq;
// import org.apache.seatunnel.app.domain.request.task.InstanceListReq;
// import org.apache.seatunnel.app.domain.request.task.InstanceLogRes;
// import org.apache.seatunnel.app.domain.request.task.JobListReq;
// import org.apache.seatunnel.app.domain.request.task.RecycleScriptReq;
// import org.apache.seatunnel.app.domain.response.PageInfo;
// import org.apache.seatunnel.app.domain.response.task.InstanceSimpleInfoRes;
// import org.apache.seatunnel.app.domain.response.task.JobSimpleInfoRes;
// import org.apache.seatunnel.app.service.ITaskService;
//
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PatchMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;
//
// import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.Parameter;
// import io.swagger.v3.oas.annotations.Hidden;
//
// import jakarta.annotation.Resource;
// import jakarta.validation.constraints.NotNull;
//
// @RequestMapping("/seatunnel/api/v1/task")
// @RestController
// public class TaskController {
//
//    @Resource private ITaskService iTaskService;
//
//    @PatchMapping("/{jobId}/recycle")
//    @Operation(summary = "recycle job")
//    Result<Void> recycle(
//            @Parameter(description = "job id", required = true) @PathVariable(value = "jobId")
// Long
// jobId,
//            @Hidden @UserId Integer operatorId) {
//        final RecycleScriptReq req = new RecycleScriptReq();
//        req.setJobId(jobId);
//        req.setOperatorId(operatorId);
//
//        iTaskService.recycleScriptFromScheduler(req);
//        return Result.success();
//    }
//
//    @GetMapping("/job")
//    @Operation(summary = "list job")
//    Result<PageInfo<JobSimpleInfoRes>> listJob(
//            @Parameter(description = "job name") @RequestParam(required = false) String name,
//            @Parameter(description = "page num", required = true) @RequestParam Integer pageNo,
//            @Parameter(description = "page size", required = true) @RequestParam Integer pageSize)
// {
//        final JobListReq req = new JobListReq();
//        req.setName(name);
//        req.setPageNo(pageNo);
//        req.setPageSize(pageSize);
//
//        return Result.success(iTaskService.listJob(req));
//    }
//
//    @GetMapping("/instance")
//    @Operation(summary = "list instance")
//    Result<PageInfo<InstanceSimpleInfoRes>> listInstance(
//            @Parameter(description = "job name", required = false) @RequestParam(required = false)
//                    String name,
//            @Parameter(description = "page num", required = true) @RequestParam Integer pageNo,
//            @Parameter(description = "page size", required = true) @RequestParam Integer pageSize)
// {
//        final InstanceListReq req = new InstanceListReq();
//        req.setName(name);
//        req.setPageNo(pageNo);
//        req.setPageSize(pageSize);
//
//        return Result.success(iTaskService.listInstance(req));
//    }
//
//    @PostMapping("/{objectId}/execute")
//    @Operation(summary = "execute script temporary")
//    Result<InstanceSimpleInfoRes> tmpExecute(
//            @Parameter(description = "object id", required = true) @PathVariable(value =
// "objectId")
//                    Long objectId,
//            @RequestBody @NotNull ExecuteReq req,
//            @Hidden @UserId Integer operatorId) {
//        req.setObjectId(objectId);
//        req.setOperatorId(operatorId);
//
//        return Result.success(iTaskService.tmpExecute(req));
//    }
//
//    @GetMapping("/{taskInstanceId}")
//    @Operation(summary = "query instance log")
//    Result<InstanceLogRes> queryInstanceLog(
//            @Parameter(description = "task instance id", required = true)
//                    @PathVariable(value = "taskInstanceId")
//                    Long taskInstanceId) {
//        return Result.success(iTaskService.queryInstanceLog(taskInstanceId));
//    }
//
//    @PatchMapping("/{taskInstanceId}")
//    @Operation(summary = "kill running instance")
//    Result<Void> kill(
//            @Parameter(description = "task instance id", required = true)
//                    @PathVariable(value = "taskInstanceId")
//                    Long taskInstanceId) {
//        iTaskService.kill(taskInstanceId);
//        return Result.success();
//    }
// }
