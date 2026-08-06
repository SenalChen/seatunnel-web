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

package org.apache.seatunnel.datasource.plugin.sftp;

import org.apache.seatunnel.api.configuration.Option;
import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.api.configuration.util.RequiredOption;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SftpOptionRuleTest {

    @Test
    public void connectionRuleRequiresSftpCredentialsAndUsesDefaultPort() {
        assertEquals(
                new HashSet<>(Arrays.asList("host", "port", "user", "password")),
                requiredKeys(SftpOptionRule.connectionRule()));
        assertEquals(22, SftpOptionRule.PORT.defaultValue());
    }

    @Test
    public void metadataRuleRequiresPathAndFileFormat() {
        assertTrue(requiredKeys(SftpOptionRule.metadataRule()).contains("path"));
        assertTrue(requiredKeys(SftpOptionRule.metadataRule()).contains("file_format_type"));
    }

    @Test
    public void metadataRuleOwnsAllSourceAndSinkFormatOptions() {
        Map<String, Set<String>> actual = conditionalKeys(SftpOptionRule.metadataRule());

        assertEquals(
                new HashSet<>(
                        Arrays.asList(
                                "field_delimiter",
                                "skip_header_row_number",
                                "row_delimiter",
                                "compress_codec",
                                "enable_header_write",
                                "schema",
                                "encoding")),
                actual.get("text"));
        assertEquals(
                new HashSet<>(
                        Arrays.asList(
                                "skip_header_row_number",
                                "row_delimiter",
                                "compress_codec",
                                "enable_header_write",
                                "schema",
                                "encoding")),
                actual.get("csv"));
        assertEquals(
                new HashSet<>(
                        Arrays.asList("row_delimiter", "compress_codec", "schema", "encoding")),
                actual.get("json"));
        assertEquals(new HashSet<>(Arrays.asList("schema")), actual.get("excel"));
        assertEquals(
                new HashSet<>(
                        Arrays.asList(
                                "xml_row_tag",
                                "xml_use_attr_format",
                                "xml_root_tag",
                                "schema",
                                "encoding")),
                actual.get("xml"));
        assertEquals(new HashSet<>(Arrays.asList("compress_codec")), actual.get("orc"));
        assertEquals(
                new HashSet<>(
                        Arrays.asList(
                                "compress_codec",
                                "parquet_avro_write_fixed_as_int96",
                                "parquet_avro_write_timestamp_as_int96")),
                actual.get("parquet"));
        assertEquals(7, actual.size());
    }

    @Test
    public void textFileFormatUsesLowerCaseValue() {
        assertEquals("text", SftpOptionRule.FileFormat.TEXT.toString());
    }

    private Map<String, Set<String>> conditionalKeys(OptionRule optionRule) {
        Map<String, Set<String>> result = new HashMap<>();
        optionRule.getRequiredOptions().stream()
                .filter(RequiredOption.ConditionalRequiredOptions.class::isInstance)
                .map(RequiredOption.ConditionalRequiredOptions.class::cast)
                .forEach(
                        requiredOption -> {
                            Set<String> keys =
                                    requiredOption.getRequiredOption().stream()
                                            .map(Option::key)
                                            .collect(Collectors.toSet());
                            org.apache.seatunnel.api.configuration.util.Expression expression =
                                    requiredOption.getExpression();
                            while (expression != null) {
                                result.computeIfAbsent(
                                                expression
                                                        .getCondition()
                                                        .getExpectValue()
                                                        .toString(),
                                                ignored -> new HashSet<>())
                                        .addAll(keys);
                                expression = expression.hasNext() ? expression.getNext() : null;
                            }
                        });
        return result;
    }

    private Set<String> requiredKeys(OptionRule optionRule) {
        return optionRule.getRequiredOptions().stream()
                .flatMap(requiredOption -> requiredOption.getOptions().stream())
                .map(Option::key)
                .collect(Collectors.toSet());
    }
}
