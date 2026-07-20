package com.example.h2console;

import org.h2.tools.Server;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;

/** Starts a local H2 web console for inspecting file-based databases. */
public final class H2ConsoleApplication {
    private static final int DEFAULT_PORT = 8082;

    private H2ConsoleApplication() {
    }

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IllegalArgumentException exception) {
            System.err.println("Invalid configuration: " + exception.getMessage());
            System.exit(2);
        } catch (SQLException exception) {
            System.err.println("Unable to start the H2 Web Console: " + exception.getMessage());
            System.exit(1);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("The H2 Web Console was interrupted.");
        }
    }

    private static void run(String[] args) throws SQLException, InterruptedException {
        int port = parsePort(args);
        Server webServer = Server.createWebServer("-webPort", Integer.toString(port)).start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Stopping the H2 Web Console...");
            webServer.stop();
        }, "h2-console-shutdown"));

        String consoleUrl = "http://localhost:" + port;
        System.out.println("H2 Web Console started at " + consoleUrl);
        System.out.println("Example file JDBC URL: jdbc:h2:file:C:/data/my-database");
        System.out.println("Do not include the .mv.db suffix in the JDBC URL.");
        openBrowser(consoleUrl);

        new CountDownLatch(1).await();
    }

    private static int parsePort(String[] args) {
        if (args.length == 0) {
            return DEFAULT_PORT;
        }

        try {
            int port = Integer.parseInt(args[0]);
            if (port < 1 || port > 65_535) {
                throw new IllegalArgumentException("port must be between 1 and 65535");
            }
            return port;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("port must be an integer: " + args[0], exception);
        }
    }

    private static void openBrowser(String consoleUrl) {
        if (GraphicsEnvironment.isHeadless() || !Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            System.err.println("A browser could not be opened automatically. Open " + consoleUrl + " manually.");
            return;
        }

        try {
            Desktop.getDesktop().browse(new URI(consoleUrl));
        } catch (IOException | URISyntaxException | SecurityException exception) {
            System.err.println("A browser could not be opened automatically: " + exception.getMessage());
            System.err.println("Open " + consoleUrl + " manually.");
        }
    }
}
