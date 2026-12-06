package com.galewings.config.role;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "role")
public record RoleProperties(
        Map<String, Group> groups
) {

    public RoleProperties {
        groups = groups == null ? Map.of() : groups;
    }

    public record Group(String name, List<Item> items) {

        public Group {
            items = items == null ? List.of() : items;
        }
    }

    public record Item(String code, String name) {
    }
}