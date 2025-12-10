package io.github.hugo1307.landguard.config.data.protection;

import io.github.hugo1307.landguard.data.types.Flag;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@NoArgsConstructor
@Getter
@Setter
public class ProtectionConfiguration {
    private List<AccessGroupConfiguration> defaultAccessGroups;
    private List<FlagValueConfiguration> defaultFlagValues;

    public Map<Flag, Boolean> getDefaultFlagValuesAsMap() {
        return defaultFlagValues.stream()
                .collect(Collectors.toMap(FlagValueConfiguration::getFlag, FlagValueConfiguration::isEnabled));
    }

}
