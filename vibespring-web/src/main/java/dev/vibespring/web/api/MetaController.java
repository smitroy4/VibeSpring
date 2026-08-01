package dev.vibespring.web.api;

import dev.vibespring.model.enums.AuthenticationMode;
import dev.vibespring.model.enums.CascadeType;
import dev.vibespring.model.enums.DatabaseVendor;
import dev.vibespring.model.enums.DdlAuto;
import dev.vibespring.model.enums.DtoKind;
import dev.vibespring.model.enums.FetchType;
import dev.vibespring.model.enums.FieldType;
import dev.vibespring.model.enums.HttpMethod;
import dev.vibespring.model.enums.IdGenerationType;
import dev.vibespring.model.enums.ProjectFeature;
import dev.vibespring.model.enums.QueryOperator;
import dev.vibespring.model.enums.RelationshipType;
import dev.vibespring.model.enums.SortDirection;
import dev.vibespring.model.enums.ValidationRuleType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Exposes the model enums so the client can populate editors.
 */
@RestController
@RequestMapping("/api/meta")
public final class MetaController {

    /**
     * Returns every model enum as a map of enum name to value list.
     *
     * @return the enum values
     */
    @GetMapping("/enums")
    public Map<String, List<String>> enums() {
        Map<String, List<String>> result = new LinkedHashMap<>();
        register(result, FieldType.class);
        register(result, IdGenerationType.class);
        register(result, QueryOperator.class);
        register(result, SortDirection.class);
        register(result, RelationshipType.class);
        register(result, CascadeType.class);
        register(result, FetchType.class);
        register(result, DtoKind.class);
        register(result, ProjectFeature.class);
        register(result, DatabaseVendor.class);
        register(result, DdlAuto.class);
        register(result, HttpMethod.class);
        register(result, ValidationRuleType.class);
        register(result, AuthenticationMode.class);
        return result;
    }

    private static <E extends Enum<E>> void register(Map<String, List<String>> target,
                                                     Class<E> type) {
        target.put(type.getSimpleName(),
                Arrays.stream(type.getEnumConstants()).map(Enum::name).toList());
    }
}
