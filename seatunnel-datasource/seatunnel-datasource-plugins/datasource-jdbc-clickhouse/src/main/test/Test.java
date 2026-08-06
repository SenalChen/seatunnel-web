import org.apache.seatunnel.common.utils.JsonUtils;
import org.apache.seatunnel.datasource.plugin.api.DataSourceChannel;
import org.apache.seatunnel.datasource.plugin.clickhouse.jdbc.ClickhouseJdbcDataSourceChannel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author chensj
 * @date 2026/5/15 15:32
 */
public class Test {
    public static void main(String[] args) throws SQLException {

        DataSourceChannel channel = new ClickhouseJdbcDataSourceChannel();

        Map<String, String>  dataMap = new LinkedHashMap<>();
        dataMap.put( "url", "jdbc:clickhouse://60.245.209.91:8123/your_database?charset=UTF-8&connect_timeout=10000&socket_timeout=60000&compress=1&decompress=1&max_execution_time=300&http_keep_alive=true&max_threads=8&databaseTerm=schema");
        dataMap.put("driver", "ru.yandex.clickhouse.ClickHouseDriver");
        dataMap.put("user", "root");
        dataMap.put("password", "RootPass123");

        boolean pluginName = channel.checkDataSourceConnectivity("Jdbc", dataMap);

//        Connection connection =
//                DriverManager.getConnection(
//                        "jdbc:clickhouse://60.245.209.91:8123/your_database?charset=UTF-8&connect_timeout=10000&socket_timeout=60000&compress=1&decompress=1&max_execution_time=300&http_keep_alive=true&max_threads=8&databaseTerm=schema",
//                        "root",
//                        "RootPass123");
//        System.out.println(connection.getMetaData().getConnection());
        System.out.println(pluginName);
    }
}
