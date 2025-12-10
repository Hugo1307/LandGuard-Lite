package io.github.hugo1307.landguard.config.data.protection;

import io.github.hugo1307.landguard.data.types.LandPermission;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@Getter
@Setter
public class AccessGroupConfiguration {
    private String name;
    private int accessLevel;
    private List<LandPermission> permissions;
}
