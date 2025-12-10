package io.github.hugo1307.landguard.config.data.lands;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class GeometryConfiguration {
    private boolean biDimensional;
    private int minHeight;
    private int maxHeight;
}
