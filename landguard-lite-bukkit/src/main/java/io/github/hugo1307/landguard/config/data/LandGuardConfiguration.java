package io.github.hugo1307.landguard.config.data;

import io.github.hugo1307.landguard.config.data.lands.LandsConfiguration;
import io.github.hugo1307.landguard.config.data.protection.ProtectionConfiguration;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LandGuardConfiguration {

    private CloudConfiguration cloud;
    private DatabaseConfiguration database;
    private GeneralConfiguration general;
    private LandsConfiguration land;
    private ProtectionConfiguration protection;

}
