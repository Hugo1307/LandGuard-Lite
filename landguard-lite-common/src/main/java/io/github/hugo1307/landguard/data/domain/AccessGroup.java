package io.github.hugo1307.landguard.data.domain;

import io.github.hugo1307.landguard.data.models.AccessGroupModel;
import io.github.hugo1307.landguard.data.types.LandPermission;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Set;

@Data
@AllArgsConstructor
@ToString
public class AccessGroup implements LogicalEntity<AccessGroupModel> {

    private Long id;
    private String name;
    private Integer accessLevel;
    private Set<LandPermission> permissions;

    @Override
    public AccessGroupModel toDataModel() {
        return new AccessGroupModel(id, name, accessLevel, permissions);
    }

}
