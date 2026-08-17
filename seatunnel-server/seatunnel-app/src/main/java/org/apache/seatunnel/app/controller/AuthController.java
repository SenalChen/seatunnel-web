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
import org.apache.seatunnel.app.service.IRoleService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;

@RequestMapping("/seatunnel/api/v1/auth")
@RestController
public class AuthController {

    @Resource private IRoleService roleServiceImpl;

    @GetMapping("/userRole")
    @Operation(summary = "check relation between user and role")
    @Parameters({
        @Parameter(
                name = "username",
                description = "user name",
                schema = @Schema(implementation = String.class)),
        @Parameter(
                name = "roleName",
                description = "role name",
                schema = @Schema(implementation = String.class)),
    })
    public Result<Boolean> userRole(
            @RequestParam("username") @NotNull String username,
            @RequestParam("roleName") @NotNull String roleName) {
        final boolean b = roleServiceImpl.checkUserRole(username, roleName);
        return Result.success(b);
    }
}
