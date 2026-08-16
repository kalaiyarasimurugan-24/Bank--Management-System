import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class Main {

    static String accountNumber = "";
    static String accountName = "";
    static double balance = 0;

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0);

        server.createContext("/", exchange -> {

            String query = exchange.getRequestURI().getQuery();
            String message = "";

            if (query != null && query.contains("accountNumber")) {

                String[] data = query.split("&");

                accountNumber = URLDecoder.decode(
                        data[0].split("=")[1], StandardCharsets.UTF_8);

                accountName = URLDecoder.decode(
                        data[1].split("=")[1], StandardCharsets.UTF_8);

                balance = Double.parseDouble(
                        data[2].split("=")[1]);

                message = "<h2>Account Created Successfully! ✅</h2>"
                        + "<p>Account Number: " + accountNumber + "</p>"
                        + "<p>Account Holder: " + accountName + "</p>"
                        + "<p>Balance: ₹" + balance + "</p>";
            }

            String html = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <title>Bank Management System</title>
                    </head>

                    <body>

                    <h1>🏦 Bank Management System</h1>

                    <h2>Create Bank Account</h2>

                    <form action="/" method="get">

                        Account Number:
                        <input type="text" name="accountNumber"
                               required>
                        <br><br>

                        Account Holder Name:
                        <input type="text" name="accountName"
                               required>
                        <br><br>

                        Initial Balance:
                        <input type="number" name="balance"
                               required>
                        <br><br>

                        <button type="submit">
                            Create Account
                        </button>

                    </form>

                    MESSAGE

                    </body>
                    </html>
                    """;

            html = html.replace("MESSAGE", message);

            byte[] data = html.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "text/html; charset=UTF-8");

            exchange.sendResponseHeaders(200, data.length);

            OutputStream output = exchange.getResponseBody();
            output.write(data);
            output.close();
        });

        server.start();

        System.out.println("Bank webpage started!");
        System.out.println("Open: http://localhost:8080");
    }
}