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

package org.apache.seatunnel.app.domain.response.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
public class BaseUserInfoRes {
    @Schema(description = "user id", implementation = int.class)
    private int id;

    @Schema(description = "user name", implementation = String.class)
    private String name;

    @Schema(description = "user token", implementation = String.class)
    private String token;

    @Schema(description = "user status")
    private byte status;

    @Schema(description = "user type")
    private byte type;

    @Schema(description = "user create time", implementation = Date.class)
    private Date createTime;

    @Schema(description = "user update time", implementation = Date.class)
    private Date updateTime;
}
