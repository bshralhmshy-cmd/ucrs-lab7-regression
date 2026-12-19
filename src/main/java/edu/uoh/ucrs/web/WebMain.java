package edu.uoh.ucrs.web;

import edu.uoh.ucrs.api.ApiServer;

public class WebMain {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }

        ApiServer server = new ApiServer();
        server.start(port);

        System.out.println("UCRS v1.1.1 - Lab 7 Corrected Build started successfully.");
        System.out.println("Web UI:      http://localhost:" + port + "/");
        System.out.println("API health:  http://localhost:" + port + "/api/health");
        System.out.println("Lab reset:   POST http://localhost:" + port + "/api/reset");
        System.out.println("Stop and rerun WebMain to reset the in-memory data as well.");
    }
}
