package io.github.hugo1307.landguard.config.data.protection;

import io.github.hugo1307.landguard.data.types.Flag;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class FlagValueConfiguration {
    private Flag flag;
    private boolean enabled;
}
