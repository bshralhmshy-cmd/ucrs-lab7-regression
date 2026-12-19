package edu.uoh.ucrs.api;

public class ApiMain {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        ApiServer server = new ApiServer();
        server.start(port);

        System.out.println("UCRS v1.0 API + Web UI started successfully.");
        System.out.println("Web UI:     http://localhost:" + port + "/");
        System.out.println("API health: http://localhost:" + port + "/api/health");
    }
}
