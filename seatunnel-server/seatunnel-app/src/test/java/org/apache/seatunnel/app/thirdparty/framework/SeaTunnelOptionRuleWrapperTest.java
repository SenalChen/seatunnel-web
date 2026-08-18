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
package org.apache.seatunnel.app.thirdparty.framework;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.Options;
import org.apache.seatunnel.app.dynamicforms.FormStructure;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SeaTunnelOptionRuleWrapperTest {

    @Test
    public void testWrapperIgnoresDuplicateOptionalOptions() {
        Option<String> firstDebezium =
                Options.key("debezium").stringType().defaultValue("first");
        Option<String> duplicateDebezium =
                Options.key("debezium").stringType().defaultValue("duplicate");

        FormStructure formStructure =
                SeaTunnelOptionRuleWrapper.wrapper(
                        Arrays.asList(firstDebezium, duplicateDebezium),
                        Collections.emptyList(),
                        "MongoDB-CDC[source]");

        assertEquals(1, formStructure.getForms().size());
        assertEquals("debezium", formStructure.getForms().get(0).getField());
        assertEquals("first", formStructure.getForms().get(0).getDefaultValue());
    }
}
