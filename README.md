# h2-file-console

A small Java 21 application that starts the H2 Web Console for inspecting file-based H2 databases. It does not use Spring Boot.

## Requirements

- JDK 21
- Maven 3.9 or newer

## Run

Start the console on the default port, `8082`:

```shell
mvn compile exec:java
```

To use a different port, pass it as the first application argument:

```shell
mvn compile exec:java -Dexec.args="9092"
```

The application opens `http://localhost:8082` (or the selected port) in the default browser. Press `Ctrl+C` in the terminal to stop the server.

## Default testing database

At startup, the application creates a small testing database at `data/test-database.mv.db`. It contains a `TEST_ITEM` table and one sample row.

Use the absolute JDBC URL printed in the terminal. When Maven is started from the project directory, this portable equivalent also works:

```text
jdbc:h2:file:./data/test-database
```

The default credentials are:

- User name: `sa`
- Password: leave empty

The initializer is safe to run repeatedly: it preserves the database and only inserts the sample row when it is missing.

## Connect to an existing `.mv.db` file

On the H2 login page:

1. Keep the driver class as `org.h2.Driver`.
2. Enter a file URL in the **JDBC URL** field.
3. Enter the database user name and password, then select **Connect**.

For a database file located at `C:\data\inventory.mv.db` on Windows, use:

```text
jdbc:h2:file:C:/data/inventory
```

Do **not** include the `.mv.db` suffix. H2 adds it when resolving the database file.

> [!WARNING]
> Opening a database that is already in use by another process can fail because of file locking. Do not bypass locking; stop the other process first, or use that application's supported server connection URL.

> [!WARNING]
> The H2 dependency version should match the H2 version that created the database. Incompatible versions can reject or misinterpret older database files. Change the `h2.version` property in `pom.xml` when necessary, and work from a backup.
