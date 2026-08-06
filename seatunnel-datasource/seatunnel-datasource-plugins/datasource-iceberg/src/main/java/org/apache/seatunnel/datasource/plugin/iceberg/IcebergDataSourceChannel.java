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

package org.apache.seatunnel.datasource.plugin.iceberg;

import org.apache.seatunnel.api.configuration.util.OptionRule;
import org.apache.seatunnel.datasource.plugin.api.DataSourceChannel;
import org.apache.seatunnel.datasource.plugin.api.DataSourcePluginException;
import org.apache.seatunnel.datasource.plugin.api.model.TableField;

import org.apache.commons.lang3.StringUtils;

import lombok.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Method;

public class IcebergDataSourceChannel implements DataSourceChannel {
    private static final String ICEBERG_CATALOG_UTIL = "org.apache.iceberg.CatalogUtil";
    private static final String ICEBERG_NAMESPACE = "org.apache.iceberg.catalog.Namespace";
    private static final String ICEBERG_TABLE_IDENTIFIER = "org.apache.iceberg.catalog.TableIdentifier";
    private static final String HIVE_CATALOG_IMPL = "org.apache.iceberg.hive.HiveCatalog";
    private static final String REST_CATALOG_IMPL = "org.apache.iceberg.rest.RESTCatalog";
    private static final String HADOOP_CATALOG_IMPL = "org.apache.iceberg.hadoop.HadoopCatalog";

    @Override
    public OptionRule getDataSourceOptions(@NonNull String pluginName) {
        return IcebergDataSourceConfig.OPTION_RULE;
    }

    @Override
    public OptionRule getDatasourceMetadataFieldsByDataSourceName(@NonNull String pluginName) {
        return IcebergDataSourceConfig.METADATA_RULE;
    }

    @Override
    public List<String> getTables(
            @NonNull String pluginName,
            Map<String, String> requestParams,
            String database,
            Map<String, String> options) {
        Object catalog = null;
        try {
            catalog = createCatalog(requestParams);
            Object namespace = namespaceFromDatabase(database, requestParams);
            List<?> tableIdentifiers = (List<?>) invokeMethod(catalog, "listTables", namespace);
            List<String> tables = new ArrayList<>(tableIdentifiers.size());
            for (Object tableIdentifier : tableIdentifiers) {
                String tableName = String.valueOf(invokeMethod(tableIdentifier, "name"));
                tables.add(tableName);
            }
            return tables;
        } catch (Exception ex) {
            throw new DataSourcePluginException("get iceberg tables failed, " + ex.getMessage(), ex);
        } finally {
            closeCatalogQuietly(catalog);
        }
    }

    @Override
    public List<String> getDatabases(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        Object catalog = null;
        try {
            catalog = createCatalog(requestParams);
            Object rootNamespace = getRootNamespace();
            List<?> namespaceObjects = (List<?>) invokeMethod(catalog, "listNamespaces", rootNamespace);
            List<String> namespaces = new ArrayList<>(namespaceObjects.size());
            for (Object namespace : namespaceObjects) {
                namespaces.add(namespaceToString(namespace));
            }
            if (namespaces.isEmpty()) {
                String defaultNamespace =
                        StringUtils.defaultIfBlank(
                                requestParams.get(IcebergOptionRule.NAMESPACE.key()),
                                IcebergOptionRule.NAMESPACE.defaultValue());
                namespaces.add(defaultNamespace);
            }
            return namespaces;
        } catch (Exception ex) {
            throw new DataSourcePluginException("get iceberg namespaces failed, " + ex.getMessage(), ex);
        } finally {
            closeCatalogQuietly(catalog);
        }
    }

    @Override
    public boolean checkDataSourceConnectivity(
            @NonNull String pluginName, @NonNull Map<String, String> requestParams) {
        Object catalog = null;
        try {
            catalog = createCatalog(requestParams);
            Object rootNamespace = getRootNamespace();
            invokeMethod(catalog, "listNamespaces", rootNamespace);
            return true;
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "check iceberg connectivity failed, " + ex.getMessage(), ex);
        } finally {
            closeCatalogQuietly(catalog);
        }
    }

    @Override
    public List<TableField> getTableFields(
            @NonNull String pluginName,
            @NonNull Map<String, String> requestParams,
            @NonNull String database,
            @NonNull String table) {
        Object catalog = null;
        try {
            catalog = createCatalog(requestParams);
            Object tableIdentifier = tableIdentifierOf(database, table, requestParams);
            Object icebergTable = invokeMethod(catalog, "loadTable", tableIdentifier);
            Object schema = invokeMethod(icebergTable, "schema");
            List<?> columns = (List<?>) invokeMethod(schema, "columns");
            List<TableField> tableFields = new ArrayList<>(columns.size());
            for (Object column : columns) {
                TableField tableField = new TableField();
                tableField.setName(String.valueOf(invokeMethod(column, "name")));
                Object typeObj = invokeMethod(column, "type");
                tableField.setType(String.valueOf(typeObj));
                Object docObj = invokeMethod(column, "doc");
                tableField.setComment(docObj == null ? "" : String.valueOf(docObj));
                Boolean required = (Boolean) invokeMethod(column, "isRequired");
                tableField.setNullable(!required);
                tableField.setPrimaryKey(false);
                tableFields.add(tableField);
            }
            return tableFields;
        } catch (Exception ex) {
            throw new DataSourcePluginException(
                    "get iceberg table fields failed, " + ex.getMessage(), ex);
        } finally {
            closeCatalogQuietly(catalog);
        }
    }

    /** 通过反射创建 Iceberg Catalog，避免 datasource 模块直接引入 iceberg 编译依赖。 */
    private Object createCatalog(Map<String, String> requestParams) throws Exception {

        String catalogName =
                StringUtils.defaultIfBlank(
                        requestParams.get(IcebergOptionRule.CATALOG_NAME.key()),
                        IcebergOptionRule.CATALOG_NAME.defaultValue());
        String catalogTypeRaw =
                StringUtils.defaultIfBlank(
                        requestParams.get(IcebergOptionRule.CATALOG_TYPE.key()),
                        IcebergOptionRule.CATALOG_TYPE.defaultValue().name());
        String warehouse = requestParams.get(IcebergOptionRule.WAREHOUSE.key());
        if (StringUtils.isBlank(warehouse)) {
            throw new DataSourcePluginException("warehouse cannot be empty");
        }
        String catalogImplClassName = mapCatalogImpl(catalogTypeRaw);
        Map<String, String> catalogProperties = new HashMap<>();
        catalogProperties.put("warehouse", warehouse);
        catalogProperties.put("catalog-impl", catalogImplClassName);
        String uri = requestParams.get(IcebergOptionRule.URI.key());
        if (StringUtils.isNotBlank(uri)) {
            catalogProperties.put("uri", uri);
        }
        String user = requestParams.get(IcebergOptionRule.USER.key());
        if (StringUtils.isNotBlank(user)) {
            catalogProperties.put("user", user);
        }
        String password = requestParams.get(IcebergOptionRule.PASSWORD.key());
        if (StringUtils.isNotBlank(password)) {
            catalogProperties.put("password", password);
        }

        // REST Catalog + S3 后端（MinIO / RustFS 等）专用参数
        if (IcebergOptionRule.CatalogType.REST.name().equalsIgnoreCase(catalogTypeRaw)) {
            String s3AccessKeyId = requestParams.get(IcebergOptionRule.S3_ACCESS_KEY_ID.key());
            if (StringUtils.isNotBlank(s3AccessKeyId)) {
                catalogProperties.put(IcebergOptionRule.S3_ACCESS_KEY_ID.key(), s3AccessKeyId);
            }
            String s3SecretAccessKey = requestParams.get(IcebergOptionRule.S3_SECRET_ACCESS_KEY.key());
            if (StringUtils.isNotBlank(s3SecretAccessKey)) {
                catalogProperties.put(IcebergOptionRule.S3_SECRET_ACCESS_KEY.key(), s3SecretAccessKey);
            }
            String s3Endpoint = requestParams.get(IcebergOptionRule.S3_ENDPOINT.key());
            if (StringUtils.isNotBlank(s3Endpoint)) {
                catalogProperties.put(IcebergOptionRule.S3_ENDPOINT.key(), s3Endpoint);
            }
            // io-impl 决定 REST Catalog 使用哪种 FileIO，S3 场景须指定 S3FileIO
            catalogProperties.put(
                    IcebergOptionRule.IO_IMPL.key(),
                    StringUtils.defaultIfBlank(
                            requestParams.get(IcebergOptionRule.IO_IMPL.key()),
                            IcebergOptionRule.IO_IMPL.defaultValue()));
            // AWS SDK 需要 region，自建 S3 可填任意非空值
            catalogProperties.put(
                    IcebergOptionRule.REGION.key(),
                    StringUtils.defaultIfBlank(
                            requestParams.get(IcebergOptionRule.REGION.key()),
                            IcebergOptionRule.REGION.defaultValue()));
            // 自建 S3 必须使用路径风格访问
            catalogProperties.put(
                    IcebergOptionRule.S3_PATH_STYLE_ACCESS.key(),
                    StringUtils.defaultIfBlank(
                            requestParams.get(IcebergOptionRule.S3_PATH_STYLE_ACCESS.key()),
                            IcebergOptionRule.S3_PATH_STYLE_ACCESS.defaultValue()));
            // 自建 S3 禁用远程签名
            catalogProperties.put(
                    IcebergOptionRule.S3_REMOTE_SIGNING_ENABLED.key(),
                    StringUtils.defaultIfBlank(
                            requestParams.get(IcebergOptionRule.S3_REMOTE_SIGNING_ENABLED.key()),
                            IcebergOptionRule.S3_REMOTE_SIGNING_ENABLED.defaultValue()));
            // 客户端连接池缓存清理间隔
            catalogProperties.put(
                    IcebergOptionRule.CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS.key(),
                    StringUtils.defaultIfBlank(
                            requestParams.get(IcebergOptionRule.CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS.key()),
                            String.valueOf(IcebergOptionRule.CLIENT_POOL_CACHE_EVICTION_INTERVAL_MS.defaultValue())));
        }

        Class<?> catalogUtilClass = Class.forName(ICEBERG_CATALOG_UTIL);
        for (Method method : catalogUtilClass.getMethods()) {
            if (!"loadCatalog".equals(method.getName())) {
                continue;
            }
            if (method.getParameterCount() == 4) {
                return method.invoke(null, catalogImplClassName, catalogName, catalogProperties, null);
            }
            if (method.getParameterCount() == 3) {
                return method.invoke(null, catalogImplClassName, catalogName, catalogProperties);
            }
        }
        throw new DataSourcePluginException("can not find CatalogUtil.loadCatalog method");
    }

    private Object namespaceFromDatabase(String database, Map<String, String> requestParams)
            throws Exception {
        String namespaceText =
                StringUtils.defaultIfBlank(
                        database,
                        StringUtils.defaultIfBlank(
                                requestParams.get(IcebergOptionRule.NAMESPACE.key()),
                                IcebergOptionRule.NAMESPACE.defaultValue()));
        return namespaceOf(namespaceText);
    }

    private Object tableIdentifierOf(String database, String table, Map<String, String> requestParams)
            throws Exception {
        Object namespace = namespaceFromDatabase(database, requestParams);
        Class<?> tableIdentifierClass = Class.forName(ICEBERG_TABLE_IDENTIFIER);
        Method ofMethod = tableIdentifierClass.getMethod("of", Class.forName(ICEBERG_NAMESPACE), String.class);
        return ofMethod.invoke(null, namespace, table);
    }

    private Object namespaceOf(String namespaceText) throws Exception {
        Class<?> namespaceClass = Class.forName(ICEBERG_NAMESPACE);
        Method ofMethod = namespaceClass.getMethod("of", String[].class);
        String[] parts = StringUtils.split(namespaceText, '.');
        if (parts == null || parts.length == 0) {
            parts = new String[] {IcebergOptionRule.NAMESPACE.defaultValue()};
        }
        return ofMethod.invoke(null, new Object[] {parts});
    }

    private Object getRootNamespace() throws Exception {
        Class<?> namespaceClass = Class.forName(ICEBERG_NAMESPACE);
        Method emptyMethod = namespaceClass.getMethod("empty");
        return emptyMethod.invoke(null);
    }

    private Object invokeMethod(Object target, String methodName, Object... args) throws Exception {
        Method targetMethod = null;
        Method[] methods = target.getClass().getMethods();
        for (Method method : methods) {
            if (!method.getName().equals(methodName)) {
                continue;
            }
            if (method.getParameterCount() == args.length) {
                targetMethod = method;
                break;
            }
        }
        if (targetMethod == null) {
            throw new DataSourcePluginException(
                    "method not found: " + target.getClass().getName() + "." + methodName);
        }
        return targetMethod.invoke(target, args);
    }

    private String namespaceToString(Object namespace) throws Exception {
        Object levelsObject = invokeMethod(namespace, "levels");
        if (!(levelsObject instanceof String[])) {
            return String.valueOf(namespace);
        }
        String[] levels = (String[]) levelsObject;
        return String.join(".", levels);
    }

    private String mapCatalogImpl(String catalogTypeRaw) {
        String catalogTypeUpper = catalogTypeRaw.toUpperCase();
        if (IcebergOptionRule.CatalogType.HIVE.name().equals(catalogTypeUpper)) {
            return HIVE_CATALOG_IMPL;
        }
        if (IcebergOptionRule.CatalogType.REST.name().equals(catalogTypeUpper)) {
            return REST_CATALOG_IMPL;
        }
        if (IcebergOptionRule.CatalogType.HADOOP.name().equals(catalogTypeUpper)) {
            return HADOOP_CATALOG_IMPL;
        }
        throw new DataSourcePluginException("unsupported catalog_type: " + catalogTypeRaw);
    }

    private void closeCatalogQuietly(Object catalog) {
        if (catalog == null) {
            return;
        }
        try {
            invokeMethod(catalog, "close");
        } catch (Exception ignored) {
            // ignore close exception
        }
    }
}
