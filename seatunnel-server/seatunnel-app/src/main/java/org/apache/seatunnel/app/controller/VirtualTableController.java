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
import org.apache.seatunnel.app.dal.dao.IUserDao;
import org.apache.seatunnel.app.dal.entity.User;
import org.apache.seatunnel.app.domain.request.datasource.VirtualTableReq;
import org.apache.seatunnel.app.domain.response.PageInfo;
import org.apache.seatunnel.app.domain.response.datasource.VirtualTableDetailRes;
import org.apache.seatunnel.app.domain.response.datasource.VirtualTableRes;
import org.apache.seatunnel.app.service.IVirtualTableService;

import org.apache.commons.collections4.CollectionUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.annotation.Resource;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/seatunnel/api/v1/virtual_table")
public class VirtualTableController extends BaseController {

    @Autowired private IVirtualTableService virtualTableService;

    @Resource(name = "userDaoImpl")
    private IUserDao userMapper;

    @Operation(summary = "create virtual table")
    @Parameters({
        @Parameter(
                name = "tableReq",
                description = "virtual table request",
                required = true,
                schema = @Schema(implementation = VirtualTableReq.class))
    })
    @PostMapping("/create")
    Result<String> createVirtualTable(@RequestBody VirtualTableReq tableReq) {
        return Result.success(virtualTableService.createVirtualTable(tableReq));
    }

    @Operation(summary = "update virtual table")
    @Parameters({
        @Parameter(
                name = "id",
                description = "virtual table id",
                required = true,
                schema = @Schema(implementation = String.class)),
        @Parameter(
                name = "tableReq",
                description = "virtual table request",
                required = true,
                schema = @Schema(implementation = VirtualTableReq.class))
    })
    @PutMapping("/{id}")
    Result<Boolean> updateVirtualTable(
            @PathVariable("id") String id, @RequestBody VirtualTableReq tableReq) {
        return Result.success(virtualTableService.updateVirtualTable(id, tableReq));
    }

    @Operation(summary = "check virtual table valid")
    @Parameters({
        @Parameter(
                name = "virtualTableReq",
                description = "virtual table request",
                required = true,
                schema = @Schema(implementation = VirtualTableReq.class))
    })
    @GetMapping("/check/valid")
    Result<Boolean> checkVirtualTableValid(@RequestBody VirtualTableReq virtualTableReq) {
        return Result.success(virtualTableService.checkVirtualTableValid(virtualTableReq));
    }

    @Operation(summary = "get support field type")
    @GetMapping("/support/field_type")
    Result<List<String>> getSupportFieldType(@RequestParam("pluginName") String pluginName) {
        // return Result.success(virtualTableService.queryTableDynamicTable(pluginName));
        // todo @liuli
        return null;
    }

    @Operation(summary = "delete virtual table")
    @Parameters({
        @Parameter(
                name = "id",
                description = "virtual table id",
                required = true,
                schema = @Schema(implementation = String.class))
    })
    @DeleteMapping("/{id}")
    Result<Boolean> deleteVirtualTable(@PathVariable("id") String id) {
        return Result.success(virtualTableService.deleteVirtualTable(id));
    }

    @Operation(summary = "query virtual table detail by id")
    @Parameters({
        @Parameter(
                name = "id",
                description = "virtual table id",
                required = true,
                schema = @Schema(implementation = String.class))
    })
    @GetMapping("/{id}")
    Result<VirtualTableDetailRes> queryVirtualTable(@PathVariable("id") String id) {
        // rsp add plugin name
        return Result.success(virtualTableService.queryVirtualTable(id));
    }

    @GetMapping("/list")
    Result<PageInfo<VirtualTableRes>> getVirtualTableList(
            @RequestParam("pluginName") String pluginName,
            @RequestParam("datasourceName") String datasourceName,
            @RequestParam("pageNo") Integer pageNo,
            @RequestParam("pageSize") Integer pageSize) {
        PageInfo<VirtualTableRes> virtualTableList =
                virtualTableService.getVirtualTableList(
                        pluginName, datasourceName, pageNo, pageSize);
        if (virtualTableList.getTotalCount() == 0
                || CollectionUtils.isEmpty(virtualTableList.getData())) {
            return Result.success(virtualTableList);
        }
        Map<Integer, String> userIdNameMap = userIdNameMap();
        virtualTableList
                .getData()
                .forEach(
                        virtualTableRes -> {
                            virtualTableRes.setCreateUserName(
                                    userIdNameMap.getOrDefault(
                                            virtualTableRes.getCreateUserId(), ""));
                            virtualTableRes.setUpdateUserName(
                                    userIdNameMap.getOrDefault(
                                            virtualTableRes.getUpdateUserId(), ""));
                        });
        return Result.success(virtualTableList);
    }

    @GetMapping("/dynamic_config")
    Result<String> getDynamicConfig(
            @RequestParam("pluginName") String pluginName,
            @RequestParam("datasourceName") String datasourceName) {
        return Result.success(virtualTableService.queryTableDynamicTable(pluginName));
    }

    public Map<Integer, String> userIdNameMap() {
        return userMapper.queryEnabledUsers().stream()
                .collect(Collectors.toMap(User::getId, User::getUsername));
    }
}
