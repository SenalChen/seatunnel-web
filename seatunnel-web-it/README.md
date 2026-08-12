Build seatunnel-web
./mvnw clean install -DskipTests

Prerequisites: JDK 17 and Maven 3.6.3 or later.

Run seatunnel-web-it integration tests
./mvnw -T 1C -B verify -DskipUT=true -DskipIT=false -DSEATUNNEL_HOME=/some/path/apache-seatunnel-2.3.13 -DST_WEB_BASEDIR_PATH=seatunnel-web-dist/target/apache-seatunnel-web-1.0.3-SNAPSHOT/apache-seatunnel-web-1.0.3-SNAPSHOT
NOTE: Please remember to update the versions according to the latest supported versions.

When running the tests on Java 17, add the following VM options:
-DitJvmArgs="-Xmx1024m --add-opens java.base/java.lang.invoke=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED"

While running integrations tests from IDE, ensure following VM options are set
-DSEATUNNEL_HOME=/some/path/apache-seatunnel-2.3.13
-DST_WEB_BASEDIR_PATH=/some/path/seatunnel-web-dist/target/apache-seatunnel-web-1.0.3-SNAPSHOT/apache-seatunnel-web-1.0.3-SNAPSHOT

These integration-test values are passed to the test process as Maven system properties (or IDE VM options). They are separate from local application startup: `SeatunnelApplication` loads `SEATUNNEL_HOME` and `ST_WEB_BASEDIR_PATH`, together with the database and JWT settings, from the project-root `.env` created from `.env.example`. On Windows, use forward slashes in paths. Do not copy application `.env` values into test commands or this document.

By default, integration tests use the H2 database. If you want to use the MySQL database, update the MySQL database details in src/test/resources/application.yml and run the seatunnel-web-it integration tests with the -DdbType=mysql option as shown below:
./mvnw -T 1C -B verify -DskipUT=true -DskipIT=false -DdbType=mysql -DSEATUNNEL_HOME=/some/path/apache-seatunnel-2.3.13 -DST_WEB_BASEDIR_PATH=seatunnel-web-dist/target/apache-seatunnel-web-1.0.3-SNAPSHOT/apache-seatunnel-web-1.0.3-SNAPSHOT
