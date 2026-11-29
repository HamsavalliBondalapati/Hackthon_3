package com.eduassess.gateway.controller;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/gateway")
@CrossOrigin(origins = "*")
public class GatewayDiscoveryController {

    private final DiscoveryClient discoveryClient;

    public GatewayDiscoveryController(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    @GetMapping("/discovery")
    public ResponseEntity<Map<String, Object>> getDiscoverySnapshot() {
        List<String> services = discoveryClient.getServices();
        Map<String, List<Map<String, Object>>> registry = new LinkedHashMap<>();

        for (String serviceId : services) {
            List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);
            List<Map<String, Object>> instanceList = instances.stream().map(inst -> {
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("instanceId", inst.getInstanceId());
                info.put("serviceId", inst.getServiceId());
                info.put("host", inst.getHost());
                info.put("port", inst.getPort());
                info.put("uri", inst.getUri().toString());
                return info;
            }).collect(Collectors.toList());
            registry.put(serviceId, instanceList);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("gateway", "api-gateway:8080");
        response.put("eurekaEnabled", true);
        response.put("serviceCount", services.size());
        response.put("totalInstances", registry.values().stream().mapToInt(List::size).sum());
        response.put("services", registry);
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }
}
