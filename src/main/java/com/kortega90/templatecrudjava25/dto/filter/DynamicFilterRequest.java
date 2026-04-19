package com.kortega90.templatecrudjava25.dto.filter;

import java.util.Map;

public class DynamicFilterRequest {

    private Map<String, Object> filters;

    public Map<String, Object> getFilters() {
        return filters;
    }

    public void setFilters(Map<String, Object> filters) {
        this.filters = filters;
    }
}
