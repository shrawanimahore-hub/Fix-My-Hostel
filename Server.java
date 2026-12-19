package backend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Server {

    public static void main(String[] args) throws Exception {

        // Force database initialization
        DBConnection.getConnection().close();

        System.out.println("DBConnection loaded");

        HttpServer server =
                HttpServer.create(
                        new InetSocketAddress(8080),
                        0
                );

        // =====================================================
        // ADD COMPLAINT
        // =====================================================

        server.createContext("/addComplaint", exchange -> {

            handleCors(exchange);

            if (exchange.getRequestMethod()
                    .equalsIgnoreCase("OPTIONS")) {
                return;
            }

            if (!exchange.getRequestMethod()
                    .equalsIgnoreCase("POST")) {

                sendText(
                        exchange,
                        405,
                        "Method Not Allowed"
                );

                return;
            }

            String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            System.out.println(
                    "ADD COMPLAINT BODY = " + body
            );

            String[] data = body.split(",", 5);

            if (data.length != 5) {

                sendText(
                        exchange,
                        400,
                        "Invalid complaint data"
                );

                return;
            }

            // IMPORTANT:
            // ComplaintDAO.addComplaint() returns void.
            ComplaintDAO.addComplaint(
                    data[0].trim(),
                    data[1].trim(),
                    data[2].trim(),
                    data[3].trim(),
                    data[4].trim(),
                    LocalDate.now().toString()
            );

            sendText(
                    exchange,
                    200,
                    "Complaint submitted successfully"
            );
        });

        // =====================================================
        // GET STUDENT COMPLAINTS
        // =====================================================

        server.createContext(
                "/getStudentComplaints",
                exchange -> {

                    handleCors(exchange);

                    if (exchange.getRequestMethod()
                            .equalsIgnoreCase("OPTIONS")) {
                        return;
                    }

                    String studentId =
                            getStudentId(exchange);

                    List<Map<String, String>> complaints =
                            ComplaintDAO.getStudentComplaints(
                                    studentId
                            );

                    sendJson(
                            exchange,
                            listToJson(complaints)
                    );
                }
        );

        // =====================================================
        // DASHBOARD COUNTS
        // =====================================================

        server.createContext(
                "/dashboardCounts",
                exchange -> {

                    handleCors(exchange);

                    if (exchange.getRequestMethod()
                            .equalsIgnoreCase("OPTIONS")) {
                        return;
                    }

                    String studentId =
                            getStudentId(exchange);

                    Map<String, Integer> counts =
                            ComplaintDAO.getDashboardCounts(
                                    studentId
                            );

                    int total =
                            counts.getOrDefault(
                                    "total", 0
                            );

                    int pending =
                            counts.getOrDefault(
                                    "pending", 0
                            );

                    int resolved =
                            counts.getOrDefault(
                                    "resolved", 0
                            );

                    String json =
                            "{"
                            + "\"total\":" + total
                            + ","
                            + "\"pending\":" + pending
                            + ","
                            + "\"resolved\":" + resolved
                            + "}";

                    sendJson(exchange, json);
                }
        );

        // =====================================================
        // ADMIN - GET ALL COMPLAINTS
        // =====================================================

        server.createContext(
                "/getAllComplaints",
                exchange -> {

                    handleCors(exchange);

                    if (exchange.getRequestMethod()
                            .equalsIgnoreCase("OPTIONS")) {
                        return;
                    }

                    List<Map<String, String>> complaints =
                            ComplaintDAO.getAllComplaints();

                    System.out.println(
                            "ADMIN FETCH SIZE = "
                            + complaints.size()
                    );

                    sendJson(
                            exchange,
                            listToJson(complaints)
                    );
                }
        );

        // =====================================================
        // ADMIN - UPDATE STATUS
        // =====================================================

        server.createContext(
                "/updateStatus",
                exchange -> {

                    handleCors(exchange);

                    if (exchange.getRequestMethod()
                            .equalsIgnoreCase("OPTIONS")) {
                        return;
                    }

                    if (!exchange.getRequestMethod()
                            .equalsIgnoreCase("POST")) {

                        sendText(
                                exchange,
                                405,
                                "Method Not Allowed"
                        );

                        return;
                    }

                    String body = new String(
                            exchange.getRequestBody().readAllBytes(),
                            StandardCharsets.UTF_8
                    );

                    System.out.println(
                            "UPDATE STATUS BODY = " + body
                    );

                    String[] data =
                            body.split(",", 2);

                    if (data.length != 2) {

                        sendText(
                                exchange,
                                400,
                                "Invalid status data"
                        );

                        return;
                    }

                    int id;

                    try {

                        id = Integer.parseInt(
                                data[0].trim()
                        );

                    } catch (NumberFormatException e) {

                        sendText(
                                exchange,
                                400,
                                "Invalid complaint ID"
                        );

                        return;
                    }

                    String status =
                            data[1].trim();

                    // IMPORTANT:
                    // ComplaintDAO.updateStatus() returns void.
                    ComplaintDAO.updateStatus(
                            id,
                            status
                    );

                    sendText(
                            exchange,
                            200,
                            "Status updated successfully"
                    );
                }
        );

        // =====================================================
        // START SERVER
        // =====================================================

        server.start();

        System.out.println(
                "Server running at http://localhost:8080"
        );
    }

    // =====================================================
    // GET STUDENT ID
    // =====================================================

    private static String getStudentId(
            HttpExchange exchange) {

        String query =
                exchange.getRequestURI().getQuery();

        if (query == null) {
            return "";
        }

        if (!query.startsWith("studentId=")) {
            return "";
        }

        return query.substring(
                "studentId=".length()
        );
    }

    // =====================================================
    // CORS
    // =====================================================

    private static void handleCors(
            HttpExchange exchange)
            throws IOException {

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Origin",
                "*"
        );

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods",
                "GET,POST,OPTIONS"
        );

        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers",
                "Content-Type"
        );

        if (exchange.getRequestMethod()
                .equalsIgnoreCase("OPTIONS")) {

            exchange.sendResponseHeaders(
                    204,
                    -1
            );
        }
    }

    // =====================================================
    // SEND JSON
    // =====================================================

    private static void sendJson(
            HttpExchange exchange,
            String json)
            throws IOException {

        byte[] response =
                json.getBytes(
                        StandardCharsets.UTF_8
                );

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(
                200,
                response.length
        );

        try (OutputStream output =
                     exchange.getResponseBody()) {

            output.write(response);
        }
    }

    // =====================================================
    // SEND TEXT
    // =====================================================

    private static void sendText(
            HttpExchange exchange,
            int statusCode,
            String text)
            throws IOException {

        byte[] response =
                text.getBytes(
                        StandardCharsets.UTF_8
                );

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; charset=UTF-8"
        );

        exchange.sendResponseHeaders(
                statusCode,
                response.length
        );

        try (OutputStream output =
                     exchange.getResponseBody()) {

            output.write(response);
        }
    }

    // =====================================================
    // LIST TO JSON
    // =====================================================

    private static String listToJson(
            List<Map<String, String>> list) {

        StringBuilder json =
                new StringBuilder("[");

        for (int i = 0;
             i < list.size();
             i++) {

            Map<String, String> row =
                    list.get(i);

            json.append("{");

            int count = 0;

            for (Map.Entry<String, String> entry :
                    row.entrySet()) {

                json.append("\"")
                        .append(
                                escapeJson(
                                        entry.getKey()
                                )
                        )
                        .append("\":\"")
                        .append(
                                escapeJson(
                                        entry.getValue()
                                )
                        )
                        .append("\"");

                count++;

                if (count < row.size()) {
                    json.append(",");
                }
            }

            json.append("}");

            if (i < list.size() - 1) {
                json.append(",");
            }
        }

        json.append("]");

        return json.toString();
    }

    // =====================================================
    // ESCAPE JSON
    // =====================================================

    private static String escapeJson(
            String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}