# SeaTunnel Engine 2.3.13 Compatibility Design

## Objective

Upgrade `seatunnel-web` so that it supports SeaTunnel Engine 2.3.13 only, and repair the Maven reactor relationship for every module under `seatunnel-datasource-plugins`.

The Windows local acceptance environment will use MySQL configured by the user. Database installation, credentials, and connection configuration are outside this change.

## Scope

### Engine version alignment

- Change the root Maven property `seatunnel-framework.version` from `2.3.11` to `2.3.13`.
- Add one `SEATUNNEL_ENGINE_VERSION` constant to the existing application constants class.
- Replace the duplicated runtime literals in `EngineServiceImpl` and `JobDefinitionServiceImpl` with that constant.
- Update active 2.3.11 references in the English and Chinese README files, integration-test instructions, Mpack metadata and documentation, the known-dependency list, and release dependency notices.
- Compile against the 2.3.13 Engine Client, API, plugin-discovery, transform, serializer, and related artifacts.
- If compilation exposes a 2.3.13 API incompatibility, change only the directly affected Engine Client, job status, metrics, savepoint, or plugin-discovery call sites.

### Datasource Maven reactor repair

- Use `${revision}` as the parent version in every datasource child POM. The `st_revision` property belongs to the CBAS project and is not defined by `seatunnel-web`.
- Add all existing datasource projects that contain a POM to the `seatunnel-datasource-plugins` parent reactor.
- Specifically add these currently omitted modules:
  - `datasource-cassandra`
  - `datasource-http`
  - `datasource-iceberg`
  - `datasource-jdbc-cloudberry`
  - `datasource-jdbc-dameng`
  - `datasource-jdbc-doris`
  - `datasource-jdbc-kingbase`
  - `datasource-jdbc-oceanbase`
  - `datasource-jdbc-snowflake`
  - `datasource-rabbitmq`
  - `datasource-redis`
  - `datasource-rocketmq`
  - `datasource-sftp`
- Preserve the dependencies already present in `datasource-all`; do not add duplicates.
- Insert modules next to related existing modules without sorting or reformatting unrelated XML.

## Compatibility boundaries

- SeaTunnel Engine 2.3.11 compatibility is intentionally removed.
- Java, Spring Boot, frontend dependencies, authentication, database schema, and MySQL configuration are not upgraded in this phase.
- Existing datasource business logic is unchanged unless a 2.3.13 compilation failure proves that a compatibility adjustment is required.
- Existing user changes in the dirty worktree are preserved. Only lines required by this design may be edited.

## Version data flow

Maven dependencies use the root `seatunnel-framework.version` property. Runtime responses and newly created job definitions use `Constants.SEATUNNEL_ENGINE_VERSION`. Documentation, packaging metadata, integration-test examples, and dependency notices all state 2.3.13 so that build-time, runtime, and operator-facing versions agree.

## Error handling

- A missing Maven artifact or repository failure is reported separately from a source compatibility failure.
- A reactor failure identifies the first unresolved parent or module rather than triggering unrelated code changes.
- Engine integration verification reports connection, submission, status, metrics, cancellation, and savepoint failures as separate checks.

## Verification

Verification proceeds from narrow to broad:

1. Search all datasource POMs and confirm that no parent uses `${st_revision}`.
2. Parse the datasource parent POM and confirm every child directory containing a POM is listed exactly once in `<modules>`.
3. Search active project files for remaining `2.3.11` references and classify any intentional historical references before completion.
4. Build the datasource reactor to verify parent resolution and all newly aggregated modules.
5. Compile the server application against SeaTunnel 2.3.13.
6. Run directly affected unit tests.
7. Build the distribution and verify its dependency/JAR inventory contains 2.3.13 rather than 2.3.11.
8. When the user supplies the Windows MySQL and Engine environment, start the 2.3.13 Engine and Web application and smoke-test login, engine listing, a minimal FakeSource-to-Console job, status and metrics retrieval, cancellation, and savepoint behavior where applicable.

Full tests are run only if the changes or failures show that the impact extends beyond the directly affected modules.

## Completion criteria

- All SeaTunnel framework dependencies resolve to 2.3.13.
- Runtime engine responses and new job definitions report 2.3.13.
- No datasource child POM references `${st_revision}`.
- Every datasource module with a POM participates in the Maven reactor exactly once.
- Relevant compilation and tests pass, or any external environment blocker is documented with the exact failed command and error.
- The final Git diff contains no unrelated formatting, import reordering, blank-line changes, or duplicate methods/dependencies.
