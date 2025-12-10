package io.github.hugo1307.landguard.config.data;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class GeneralConfiguration {
    private String defaultDescription;
    private int maxLandsPerPlayer;
}
