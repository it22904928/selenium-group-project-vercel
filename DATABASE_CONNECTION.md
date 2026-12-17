# Optional MySQL JDBC connection

The project includes an optional helper, `DatabaseConnection.openConnection()`. It reads connection settings from the current process environment; it does not connect unless a caller explicitly invokes the method.

## Choose the URL for your machine

Set `DB_URL` to the MySQL JDBC URL in this format:

```text
jdbc:mysql://<server-host>:<port>/<database>
```

The supplied connection details show both a remote server host and `127.0.0.1`. For a Java process running on your computer, use the remote server host only if that server accepts connections from your network. `127.0.0.1` means the computer running Java; use it only if MySQL is running locally or you have a local tunnel configured. The screenshot does not identify the MySQL server version, so this project uses Connector/J 9.7.0 with the compatibility assumption that the server is MySQL 8.0 or newer. Connector/J 9.7.0 is documented for MySQL Server 8.0 and later. If the server is older, confirm and choose a compatible driver version first.

## Set variables in Windows PowerShell

These values apply to the current PowerShell window and child processes started from it. Replace the URL and username placeholders with approved connection details. Enter the password at the hidden prompt; do not put it in this file or in a command you save.

```powershell
$env:DB_URL = "jdbc:mysql://<server-host>:<port>/<database>"
$env:DB_USERNAME = "<database-user>"
$secureDbPassword = Read-Host "Database password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secureDbPassword).Password
Remove-Variable secureDbPassword
```

## Open and close a connection

Use try-with-resources so Java closes the JDBC connection, including when work throws an exception:

```java
import com.ineedtofindsomeonefor.ui.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

try (Connection connection = DatabaseConnection.openConnection()) {
    // Use the connection here when database work is explicitly needed.
} catch (SQLException exception) {
    // Handle connection errors without logging credentials.
}
```

`openConnection()` throws a clear `IllegalStateException` if `DB_URL`, `DB_USERNAME`, or `DB_PASSWORD` is unset or blank, and `SQLException` if JDBC cannot open the configured connection. No database connection or query is performed by the existing Selenium tests.

The screenshot included a database password. Treat that password as exposed and ask the database administrator to rotate it before using the account.
