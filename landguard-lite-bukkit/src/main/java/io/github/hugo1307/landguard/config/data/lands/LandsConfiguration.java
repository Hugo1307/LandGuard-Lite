package io.github.hugo1307.landguard.config.data.lands;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class LandsConfiguration {
    private int minLandArea;
    private int maxLandArea;
    private int maxMembers;
    private GeometryConfiguration geometry;
}
