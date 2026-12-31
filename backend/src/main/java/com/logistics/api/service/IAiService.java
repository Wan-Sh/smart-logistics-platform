package com.logistics.api.service;

import java.util.Map;

public interface IAiService {
    Map<String, Object> health();
    Map<String, Object> cities();
    Map<String, Object> benchmarks();
    Map<String, Object> invoke(String type, Map<String, Object> payload);
}
