package dev.vibespring.generator;

import com.palantir.javapoet.ClassName;

/**
 * Central registry of fully qualified names used in generated code.
 *
 * <p>Centralizing these names removes magic strings from generators and gives the compiler a
 * single place to adjust when the generated stack changes.</p>
 */
public final class SupportClasses {

    private SupportClasses() {
    }

    // jakarta.persistence
    public static final ClassName ENTITY = ClassName.get("jakarta.persistence", "Entity");
    public static final ClassName TABLE = ClassName.get("jakarta.persistence", "Table");
    public static final ClassName ID = ClassName.get("jakarta.persistence", "Id");
    public static final ClassName GENERATED_VALUE = ClassName.get("jakarta.persistence", "GeneratedValue");
    public static final ClassName GENERATION_TYPE = ClassName.get("jakarta.persistence", "GenerationType");
    public static final ClassName COLUMN = ClassName.get("jakarta.persistence", "Column");
    public static final ClassName ENUMERATED = ClassName.get("jakarta.persistence", "Enumerated");
    public static final ClassName ENUM_TYPE = ClassName.get("jakarta.persistence", "EnumType");
    public static final ClassName VERSION = ClassName.get("jakarta.persistence", "Version");
    public static final ClassName ENTITY_LISTENERS = ClassName.get("jakarta.persistence", "EntityListeners");
    public static final ClassName ONE_TO_ONE = ClassName.get("jakarta.persistence", "OneToOne");
    public static final ClassName ONE_TO_MANY = ClassName.get("jakarta.persistence", "OneToMany");
    public static final ClassName MANY_TO_ONE = ClassName.get("jakarta.persistence", "ManyToOne");
    public static final ClassName MANY_TO_MANY = ClassName.get("jakarta.persistence", "ManyToMany");
    public static final ClassName JOIN_COLUMN = ClassName.get("jakarta.persistence", "JoinColumn");
    public static final ClassName JOIN_TABLE = ClassName.get("jakarta.persistence", "JoinTable");
    public static final ClassName CASCADE_TYPE = ClassName.get("jakarta.persistence", "CascadeType");
    public static final ClassName FETCH_TYPE = ClassName.get("jakarta.persistence", "FetchType");
    public static final ClassName INDEX = ClassName.get("jakarta.persistence", "Index");
    public static final ClassName UNIQUE_CONSTRAINT = ClassName.get("jakarta.persistence", "UniqueConstraint");

    // jakarta.validation
    public static final ClassName NOT_NULL = ClassName.get("jakarta.validation.constraints", "NotNull");
    public static final ClassName NOT_BLANK = ClassName.get("jakarta.validation.constraints", "NotBlank");
    public static final ClassName SIZE = ClassName.get("jakarta.validation.constraints", "Size");
    public static final ClassName MIN = ClassName.get("jakarta.validation.constraints", "Min");
    public static final ClassName MAX = ClassName.get("jakarta.validation.constraints", "Max");
    public static final ClassName PATTERN = ClassName.get("jakarta.validation.constraints", "Pattern");
    public static final ClassName EMAIL = ClassName.get("jakarta.validation.constraints", "Email");
    public static final ClassName POSITIVE = ClassName.get("jakarta.validation.constraints", "Positive");
    public static final ClassName POSITIVE_OR_ZERO = ClassName.get("jakarta.validation.constraints", "PositiveOrZero");
    public static final ClassName NEGATIVE = ClassName.get("jakarta.validation.constraints", "Negative");
    public static final ClassName NEGATIVE_OR_ZERO = ClassName.get("jakarta.validation.constraints", "NegativeOrZero");
    public static final ClassName PAST = ClassName.get("jakarta.validation.constraints", "Past");
    public static final ClassName FUTURE = ClassName.get("jakarta.validation.constraints", "Future");
    public static final ClassName VALID = ClassName.get("jakarta.validation", "Valid");

    // spring data
    public static final ClassName JPA_REPOSITORY = ClassName.get("org.springframework.data.jpa.repository", "JpaRepository");
    public static final ClassName JPA_SPECIFICATION_EXECUTOR = ClassName.get("org.springframework.data.jpa.repository", "JpaSpecificationExecutor");
    public static final ClassName QUERY_ANNOTATION = ClassName.get("org.springframework.data.jpa.repository", "Query");
    public static final ClassName PARAM = ClassName.get("org.springframework.data.repository.query", "Param");
    public static final ClassName SPECIFICATION = ClassName.get("org.springframework.data.jpa.domain", "Specification");
    public static final ClassName PAGE = ClassName.get("org.springframework.data.domain", "Page");
    public static final ClassName PAGEABLE = ClassName.get("org.springframework.data.domain", "Pageable");
    public static final ClassName SORT = ClassName.get("org.springframework.data.domain", "Sort");
    public static final ClassName SORT_DIRECTION = ClassName.get("org.springframework.data.domain", "Sort", "Direction");
    public static final ClassName PAGE_REQUEST = ClassName.get("org.springframework.data.domain", "PageRequest");
    public static final ClassName CREATED_DATE = ClassName.get("org.springframework.data.annotation", "CreatedDate");
    public static final ClassName LAST_MODIFIED_DATE = ClassName.get("org.springframework.data.annotation", "LastModifiedDate");
    public static final ClassName AUDITING_ENTITY_LISTENER = ClassName.get("org.springframework.data.jpa.domain.support", "AuditingEntityListener");
    public static final ClassName ENABLE_JPA_AUDITING = ClassName.get("org.springframework.data.jpa.repository.config", "EnableJpaAuditing");

    // hibernate
    public static final ClassName SQL_DELETE = ClassName.get("org.hibernate.annotations", "SQLDelete");
    public static final ClassName SQL_RESTRICTION = ClassName.get("org.hibernate.annotations", "SQLRestriction");
    public static final ClassName COLUMN_DEFAULT = ClassName.get("org.hibernate.annotations", "ColumnDefault");
    public static final ClassName JDBC_TYPE_CODE = ClassName.get("org.hibernate.annotations", "JdbcTypeCode");
    public static final ClassName SQL_TYPES = ClassName.get("org.hibernate.type", "SqlTypes");

    // spring web
    public static final ClassName REST_CONTROLLER = ClassName.get("org.springframework.web.bind.annotation", "RestController");
    public static final ClassName REQUEST_MAPPING = ClassName.get("org.springframework.web.bind.annotation", "RequestMapping");
    public static final ClassName GET_MAPPING = ClassName.get("org.springframework.web.bind.annotation", "GetMapping");
    public static final ClassName POST_MAPPING = ClassName.get("org.springframework.web.bind.annotation", "PostMapping");
    public static final ClassName PUT_MAPPING = ClassName.get("org.springframework.web.bind.annotation", "PutMapping");
    public static final ClassName PATCH_MAPPING = ClassName.get("org.springframework.web.bind.annotation", "PatchMapping");
    public static final ClassName DELETE_MAPPING = ClassName.get("org.springframework.web.bind.annotation", "DeleteMapping");
    public static final ClassName REQUEST_BODY = ClassName.get("org.springframework.web.bind.annotation", "RequestBody");
    public static final ClassName PATH_VARIABLE = ClassName.get("org.springframework.web.bind.annotation", "PathVariable");
    public static final ClassName REQUEST_PARAM = ClassName.get("org.springframework.web.bind.annotation", "RequestParam");
    public static final ClassName RESPONSE_STATUS = ClassName.get("org.springframework.web.bind.annotation", "ResponseStatus");

    // spring misc
    public static final ClassName SERVICE = ClassName.get("org.springframework.stereotype", "Service");
    public static final ClassName TRANSACTIONAL = ClassName.get("org.springframework.transaction.annotation", "Transactional");
    public static final ClassName COMPONENT = ClassName.get("org.springframework.stereotype", "Component");
    public static final ClassName CONFIGURATION = ClassName.get("org.springframework.context.annotation", "Configuration");
    public static final ClassName BEAN = ClassName.get("org.springframework.context.annotation", "Bean");
    public static final ClassName CROSS_ORIGIN = ClassName.get("org.springframework.web.bind.annotation", "CrossOrigin");

    // spring http
    public static final ClassName HTTP_STATUS = ClassName.get("org.springframework.http", "HttpStatus");
    public static final ClassName RESPONSE_ENTITY = ClassName.get("org.springframework.http", "ResponseEntity");
    public static final ClassName HTTP_METHOD = ClassName.get("org.springframework.http", "HttpMethod");

    // mapstruct
    public static final ClassName MAPPER = ClassName.get("org.mapstruct", "Mapper");
    public static final ClassName MAPPING = ClassName.get("org.mapstruct", "Mapping");
    public static final ClassName MAPPING_TARGET = ClassName.get("org.mapstruct", "MappingTarget");

    // spring boot
    public static final ClassName SPRING_BOOT_APPLICATION = ClassName.get("org.springframework.boot.autoconfigure", "SpringBootApplication");
    public static final ClassName SPRING_APPLICATION = ClassName.get("org.springframework.boot", "SpringApplication");

    // java
    public static final ClassName SET = ClassName.get("java.util", "Set");
    public static final ClassName LINKED_HASH_SET = ClassName.get("java.util", "LinkedHashSet");
    public static final ClassName LIST = ClassName.get("java.util", "List");
    public static final ClassName OPTIONAL = ClassName.get("java.util", "Optional");
    public static final ClassName UUID = ClassName.get("java.util", "UUID");
    public static final ClassName LOCAL_DATE = ClassName.get("java.time", "LocalDate");
    public static final ClassName LOCAL_DATE_TIME = ClassName.get("java.time", "LocalDateTime");
    public static final ClassName INSTANT = ClassName.get("java.time", "Instant");
    public static final ClassName BIG_DECIMAL = ClassName.get("java.math", "BigDecimal");
    public static final ClassName OBJECTS = ClassName.get("java.util", "Objects");
    public static final ClassName COLLECTIONS = ClassName.get("java.util", "Collections");
}
