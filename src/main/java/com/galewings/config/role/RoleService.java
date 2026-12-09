package com.galewings.config.role;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RoleService {

    private final RoleProperties roleProperties;

    public RoleService(RoleProperties roleProperties) {
        this.roleProperties = roleProperties;
    }

    public List<RoleProperties.Item> findByGroup(String groupCode) {
        return Optional.ofNullable(roleProperties.groups())
                .map(groups -> groups.get(groupCode))
                .map(RoleProperties.Group::items)
                .orElse(List.of());
    }

    public Optional<RoleProperties.Item> findByCode(String code) {
        return roleProperties.groups().values().stream()
                .flatMap(group -> group.items().stream())
                .filter(item -> item.code().equals(code))
                .findFirst();
    }

    public Map<String, RoleProperties.Group> groups() {
        return roleProperties.groups();
    }
}
