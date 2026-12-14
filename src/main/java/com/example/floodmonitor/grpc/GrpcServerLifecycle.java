package com.example.floodmonitor.grpc;

import com.example.floodmonitor.service.SimulationService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class GrpcServerLifecycle {

    private final SimulationService simulationService;
    private final int port;
    private Server server;

    public GrpcServerLifecycle(SimulationService simulationService,
                               @Value("${grpc.server.port:9090}") int port) {
        this.simulationService = simulationService;
        this.port = port;
    }

    @PostConstruct
    public void start() throws IOException {
        if (port <= 0) {
            return;
        }
        server = ServerBuilder.forPort(port)
                .addService(new FloodMonitorGrpcService(simulationService))
                .build()
                .start();
    }

    @PreDestroy
    public void stop() throws InterruptedException {
        if (server != null) {
            server.shutdown().awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}