package org.blackhuhu.commandsystem.Util.FileStructure;

import java.util.List;
import java.util.Map;

public record JsonLoadUnit(
        String type,
        Map<String, Object> props,
        List<JsonLoadUnit> children
) {}
