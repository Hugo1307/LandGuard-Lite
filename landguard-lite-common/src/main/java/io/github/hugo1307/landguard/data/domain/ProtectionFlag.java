package io.github.hugo1307.landguard.data.domain;

import io.github.hugo1307.landguard.data.models.ProtectionFlagModel;
import io.github.hugo1307.landguard.data.types.Flag;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProtectionFlag implements LogicalEntity<ProtectionFlagModel> {

    private Long id;
    private Flag flag;
    private boolean enabled;

    @Override
    public ProtectionFlagModel toDataModel() {
        return new ProtectionFlagModel(id, flag, enabled);
    }

}
