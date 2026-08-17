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
// import org.apache.seatunnel.app.domain.request.script.CreateScriptReq;
// import org.apache.seatunnel.app.domain.request.script.PublishScriptReq;
// import org.apache.seatunnel.app.domain.request.script.ScriptListReq;
// import org.apache.seatunnel.app.domain.request.script.UpdateScriptContentReq;
// import org.apache.seatunnel.app.domain.request.script.UpdateScriptParamReq;
// import org.apache.seatunnel.app.domain.response.PageInfo;
// import org.apache.seatunnel.app.domain.response.script.CreateScriptRes;
// import org.apache.seatunnel.app.domain.response.script.ScriptFullInfoRes;
// import org.apache.seatunnel.app.domain.response.script.ScriptParamRes;
// import org.apache.seatunnel.app.domain.response.script.ScriptSimpleInfoRes;
// import org.apache.seatunnel.app.service.IScriptService;
//
// import org.springframework.web.bind.annotation.DeleteMapping;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PatchMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.PutMapping;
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
// import java.util.List;
//
// @RequestMapping("/seatunnel/api/v1/script")
// @RestController
// public class ScriptController {
//    @Resource private IScriptService iScriptService;
//
//    @PostMapping
//    @Operation(summary = "add an script with content")
//    public Result<CreateScriptRes> createScript(
//            @RequestBody @NotNull CreateScriptReq createScriptReq,
//            @Hidden @UserId Integer operatorId) {
//        createScriptReq.setCreatorId(operatorId);
//        return Result.success(iScriptService.createScript(createScriptReq));
//    }
//
//    @PutMapping("/{scriptId}/content")
//    @Operation(summary = "update script")
//    public Result<Void> updateScriptContent(
//            @Parameter(description = "script id", required = true) @PathVariable(value =
// "scriptId")
//                    Integer scriptId,
//            @RequestBody @NotNull UpdateScriptContentReq req,
//            @Hidden @UserId Integer operatorId) {
//        req.setScriptId(scriptId);
//        req.setMenderId(operatorId);
//
//        iScriptService.updateScriptContent(req);
//        return Result.success();
//    }
//
//    @DeleteMapping("/{scriptId}")
//    @Operation(summary = "delete script")
//    public Result<Void> delete(
//            @Parameter(description = "script id", required = true) @PathVariable(value =
// "scriptId")
//                    Integer scriptId) {
//        iScriptService.delete(scriptId);
//        return Result.success();
//    }
//
//    @GetMapping
//    @Operation(summary = "script list")
//    public Result<PageInfo<ScriptSimpleInfoRes>> list(
//            @Parameter(description = "script name") @RequestParam(required = false) String name,
//            @Parameter(description = "script status") @RequestParam(required = false) Byte status,
//            @Parameter(description = "page num", required = true) @RequestParam Integer pageNo,
//            @Parameter(description = "page size", required = true) @RequestParam Integer pageSize)
// {
//
//        final ScriptListReq req = new ScriptListReq();
//        req.setName(name);
//        req.setPageNo(pageNo);
//        req.setPageSize(pageSize);
//
//        return Result.success(iScriptService.list(req));
//    }
//
//    @GetMapping("/{scriptId}/content")
//    @Operation(summary = "fetch script content")
//    public Result<String> fetchScriptContent(
//            @Parameter(description = "script id", required = true) @PathVariable(value =
// "scriptId")
//                    Integer scriptId) {
//        return Result.success(iScriptService.fetchScriptContent(scriptId));
//    }
//
//    @GetMapping("/{scriptId}")
//    public Result<ScriptFullInfoRes> detail(
//            @Parameter(description = "script id", required = true) @PathVariable(value =
// "scriptId")
//                    Integer scriptId) {
//        return Result.success(iScriptService.detail(scriptId));
//    }
//
//    @PutMapping("/{scriptId}/param")
//    @Operation(summary = "update script param")
//    public Result<Void> updateScriptParam(
//            @Parameter(description = "script id", required = true) @PathVariable(value =
// "scriptId")
//                    Integer scriptId,
//            @RequestBody @NotNull UpdateScriptParamReq updateScriptParamReq) {
//        updateScriptParamReq.setScriptId(scriptId);
//        iScriptService.updateScriptParam(updateScriptParamReq);
//        return Result.success();
//    }
//
//    @GetMapping("/{scriptId}/param")
//    @Operation(summary = "fetch script param")
//    public Result<List<ScriptParamRes>> fetchScriptParam(
//            @Parameter(description = "script id", required = true) @PathVariable(value =
// "scriptId")
//                    Integer scriptId) {
//        return Result.success(iScriptService.fetchScriptParam(scriptId));
//    }
//
//    @PatchMapping("/{scriptId}/publish")
//    @Operation(summary = "publish script")
//    public Result<Void> publish(
//            @Parameter(description = "script id", required = true) @PathVariable(value =
// "scriptId")
//                    Integer scriptId,
//            @Hidden @UserId Integer operatorId) {
//
//        final PublishScriptReq req = new PublishScriptReq();
//        req.setScriptId(scriptId);
//        req.setOperatorId(operatorId);
//
//        iScriptService.publishScript(req);
//        return Result.success();
//    }
// }
