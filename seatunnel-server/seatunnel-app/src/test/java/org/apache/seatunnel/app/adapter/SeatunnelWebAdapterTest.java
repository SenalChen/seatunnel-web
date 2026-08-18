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

package org.apache.seatunnel.app.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.handler.MappedInterceptor;
import org.springframework.web.util.ServletRequestPathUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SeatunnelWebAdapterTest {

    @Test
    public void testSpringdocPathsAreExcludedFromAuthenticationInterceptor() {
        TestInterceptorRegistry registry = new TestInterceptorRegistry();
        new SeatunnelWebAdapter().addInterceptors(registry);
        MappedInterceptor interceptor =
                (MappedInterceptor) registry.getRegisteredInterceptors().get(0);

        assertFalse(interceptor.matches(request("/v3/api-docs")));
        assertFalse(interceptor.matches(request("/v3/api-docs/swagger-config")));
        assertFalse(interceptor.matches(request("/swagger-ui/index.html")));
        assertTrue(interceptor.matches(request("/seatunnel/api/v1/jobs")));
    }

    private static MockHttpServletRequest request(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        request.setServletPath(path);
        ServletRequestPathUtils.parseAndCache(request);
        return request;
    }

    private static class TestInterceptorRegistry extends InterceptorRegistry {

        private List<Object> getRegisteredInterceptors() {
            return super.getInterceptors();
        }
    }
}
