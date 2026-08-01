package dev.vibespring.generator.entity;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.core.type.JavaTypeResolver;
import dev.vibespring.generator.Generator;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.generator.artifact.FileKind;
import dev.vibespring.generator.artifact.GeneratedFile;
import dev.vibespring.generator.relationship.RelationshipMemberGenerator;
import dev.vibespring.generator.support.AccessorNames;
import dev.vibespring.generator.support.JavaSourceRenderer;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.IndexDefinition;
import dev.vibespring.model.enums.FieldType;
import dev.vibespring.model.enums.IdGenerationType;

import javax.lang.model.element.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Generates JPA entity classes from entity metadata.
 *
 * <p>The entity generator emits the persistence model only. Column naming, audit columns, soft
 * delete and optimistic locking are derived purely from metadata; nothing is inferred by
 * inspecting existing code.</p>
 */
public final class EntityGenerator implements Generator {

    private static final String FIELD_DELETED = "deleted";
    private static final String FIELD_VERSION = "version";
    private static final String FIELD_CREATED_AT = "createdAt";
    private static final String FIELD_UPDATED_AT = "updatedAt";

    private final JavaTypeResolver typeResolver = new JavaTypeResolver();
    private final RelationshipMemberGenerator relationshipMembers = new RelationshipMemberGenerator();
    private final JavaSourceRenderer renderer = new JavaSourceRenderer();

    @Override
    public String name() {
        return "entity";
    }

    @Override
    public List<GeneratedFile> generate(GenerationContext context) {
        Objects.requireNonNull(context, "context must not be null");
        List<GeneratedFile> files = new ArrayList<>();
        for (Entity entity : context.project().entities()) {
            files.add(generateEntity(context, entity));
        }
        return files;
    }

    private GeneratedFile generateEntity(GenerationContext context, Entity entity) {
        String packageName = context.packaging().entityPackage(context.project().basePackage());
        ClassName className = ClassName.get(packageName,
                context.naming().entityClassName(entity.name()));

        TypeSpec.Builder builder = TypeSpec.classBuilder(className)
                .addModifiers(Modifier.PUBLIC)
                .addAnnotation(SupportClasses.ENTITY)
                .addAnnotation(tableAnnotation(context, entity));

        if (entity.comment() != null && !entity.comment().isBlank()) {
            builder.addJavadoc("$L\n", entity.comment());
        }
        if (entity.auditable()) {
            builder.addAnnotation(AnnotationSpec.builder(SupportClasses.ENTITY_LISTENERS)
                    .addMember("value", "$T.class", SupportClasses.AUDITING_ENTITY_LISTENER)
                    .build());
        }
        if (entity.softDelete()) {
            String tableName = tableName(context, entity);
            builder.addAnnotation(AnnotationSpec.builder(SupportClasses.SQL_DELETE)
                    .addMember("sql", "$S",
                            "UPDATE " + tableName + " SET " + FIELD_DELETED + " = true WHERE id = ?")
                    .build());
            builder.addAnnotation(AnnotationSpec.builder(SupportClasses.SQL_RESTRICTION)
                    .addMember("value", "$S", FIELD_DELETED + " = false")
                    .build());
        }

        for (Field field : entity.fields()) {
            builder.addField(fieldSpec(context, field));
        }
        if (entity.auditable()) {
            builder.addField(auditField(context, FIELD_CREATED_AT, true));
            builder.addField(auditField(context, FIELD_UPDATED_AT, false));
        }
        if (entity.softDelete()) {
            builder.addField(softDeleteField(context));
        }
        if (entity.optimisticLocking()) {
            builder.addField(versionField(context));
        }
        for (FieldSpec member : relationshipMembers.generate(context, entity)) {
            builder.addField(member);
        }

        for (Field field : entity.fields()) {
            builder.addMethods(Arrays.asList(accessors(context, fieldSpec(context, field))));
        }
        if (entity.auditable()) {
            builder.addMethods(Arrays.asList(accessors(context, auditField(context, FIELD_CREATED_AT, true))));
            builder.addMethods(Arrays.asList(accessors(context, auditField(context, FIELD_UPDATED_AT, false))));
        }
        if (entity.softDelete()) {
            builder.addMethods(Arrays.asList(accessors(context, softDeleteField(context))));
        }
        if (entity.optimisticLocking()) {
            builder.addMethods(Arrays.asList(accessors(context, versionField(context))));
        }
        for (FieldSpec member : relationshipMembers.generate(context, entity)) {
            builder.addMethods(collectionAccessors(context, member));
        }

        JavaFile javaFile = JavaFile.builder(packageName, builder.build()).build();
        return renderer.render(javaFile);
    }

    private AnnotationSpec tableAnnotation(GenerationContext context, Entity entity) {
        AnnotationSpec.Builder builder = AnnotationSpec.builder(SupportClasses.TABLE)
                .addMember("name", "$S", tableName(context, entity));
        if (entity.schema() != null && !entity.schema().isBlank()) {
            builder.addMember("schema", "$S", entity.schema());
        }
        for (IndexDefinition index : entity.indexes()) {
            AnnotationSpec.Builder indexSpec = AnnotationSpec.builder(SupportClasses.INDEX)
                    .addMember("name", "$S", indexName(context, entity, index))
                    .addMember("columnList", "$S", indexColumns(context, entity, index));
            if (index.unique()) {
                indexSpec.addMember("unique", "$L", true);
            }
            builder.addMember("indexes", "$L", indexSpec.build());
        }
        return builder.build();
    }

    private String tableName(GenerationContext context, Entity entity) {
        return entity.tableName() != null ? entity.tableName()
                : context.naming().tableName(entity.name());
    }

    private String indexName(GenerationContext context, Entity entity, IndexDefinition index) {
        if (index.name() != null && !index.name().isBlank()) {
            return index.name();
        }
        return "idx_" + tableName(context, entity) + "_" + String.join("_", index.columns());
    }

    private String indexColumns(GenerationContext context, Entity entity, IndexDefinition index) {
        return String.join(", ", index.columns().stream()
                .map(column -> columnName(context, entity, column))
                .toList());
    }

    private String columnName(GenerationContext context, Entity entity, String fieldName) {
        for (Field field : entity.fields()) {
            if (field.name().equals(fieldName)) {
                return field.columnName() != null ? field.columnName()
                        : context.naming().columnName(field.name());
            }
        }
        return context.naming().columnName(fieldName);
    }

    private FieldSpec fieldSpec(GenerationContext context, Field field) {
        TypeName javaType = resolveType(field);
        FieldSpec.Builder builder = FieldSpec.builder(javaType,
                context.naming().fieldName(field.name()), Modifier.PRIVATE);

        if (field.primaryKey()) {
            builder.addAnnotation(SupportClasses.ID);
            if (field.idGeneration() != IdGenerationType.NONE) {
                builder.addAnnotation(generatedValue(field.idGeneration()));
            }
        }
        builder.addAnnotation(columnAnnotation(context, field));
        if (field.type() == FieldType.ENUM) {
            builder.addAnnotation(AnnotationSpec.builder(SupportClasses.ENUMERATED)
                    .addMember("value", "$T.STRING", SupportClasses.ENUM_TYPE)
                    .build());
        }
        if (field.type() == FieldType.JSON) {
            builder.addAnnotation(AnnotationSpec.builder(SupportClasses.JDBC_TYPE_CODE)
                    .addMember("value", "$T.JSON", SupportClasses.SQL_TYPES)
                    .build());
        }
        if (field.defaultValue() != null) {
            builder.addAnnotation(AnnotationSpec.builder(SupportClasses.COLUMN_DEFAULT)
                    .addMember("value", "$S", field.defaultValue())
                    .build());
        }
        return builder.build();
    }

    private TypeName resolveType(Field field) {
        if (field.type() == FieldType.BINARY) {
            return ArrayTypeName.of(byte.class);
        }
        return ClassName.bestGuess(typeResolver.resolve(field));
    }

    private AnnotationSpec generatedValue(IdGenerationType strategy) {
        return AnnotationSpec.builder(SupportClasses.GENERATED_VALUE)
                .addMember("strategy", "$T.$L", SupportClasses.GENERATION_TYPE, strategy.name())
                .build();
    }

    private AnnotationSpec columnAnnotation(GenerationContext context, Field field) {
        AnnotationSpec.Builder builder = AnnotationSpec.builder(SupportClasses.COLUMN);
        builder.addMember("name", "$S", columnName(context, field));
        if (!field.nullable()) {
            builder.addMember("nullable", "$L", false);
        }
        if (field.unique()) {
            builder.addMember("unique", "$L", true);
        }
        if (field.length() != null) {
            builder.addMember("length", "$L", field.length());
        }
        if (field.precision() != null) {
            builder.addMember("precision", "$L", field.precision());
        }
        if (field.scale() != null) {
            builder.addMember("scale", "$L", field.scale());
        }
        return builder.build();
    }

    private String columnName(GenerationContext context, Field field) {
        return field.columnName() != null ? field.columnName()
                : context.naming().columnName(field.name());
    }

    private FieldSpec auditField(GenerationContext context, String name, boolean insertOnly) {
        FieldSpec.Builder builder = FieldSpec.builder(SupportClasses.LOCAL_DATE_TIME,
                context.naming().fieldName(name), Modifier.PRIVATE);
        builder.addAnnotation(name.equals(FIELD_CREATED_AT)
                ? SupportClasses.CREATED_DATE : SupportClasses.LAST_MODIFIED_DATE);
        AnnotationSpec.Builder column = AnnotationSpec.builder(SupportClasses.COLUMN)
                .addMember("name", "$S", context.naming().columnName(name))
                .addMember("nullable", "$L", false);
        if (insertOnly) {
            column.addMember("updatable", "$L", false);
        }
        builder.addAnnotation(column.build());
        return builder.build();
    }

    private FieldSpec softDeleteField(GenerationContext context) {
        return FieldSpec.builder(boolean.class, context.naming().fieldName(FIELD_DELETED),
                        Modifier.PRIVATE)
                .addAnnotation(AnnotationSpec.builder(SupportClasses.COLUMN)
                        .addMember("name", "$S", context.naming().columnName(FIELD_DELETED))
                        .addMember("nullable", "$L", false)
                        .build())
                .build();
    }

    private FieldSpec versionField(GenerationContext context) {
        return FieldSpec.builder(long.class, context.naming().fieldName(FIELD_VERSION),
                        Modifier.PRIVATE)
                .addAnnotation(SupportClasses.VERSION)
                .addAnnotation(AnnotationSpec.builder(SupportClasses.COLUMN)
                        .addMember("name", "$S", context.naming().columnName(FIELD_VERSION))
                        .addMember("nullable", "$L", false)
                        .build())
                .build();
    }

    private MethodSpec[] accessors(GenerationContext context, FieldSpec field) {
        String fieldName = context.naming().fieldName(field.name());
        String capitalized = AccessorNames.capitalize(fieldName);
        TypeName type = field.type();

        MethodSpec getter = MethodSpec.methodBuilder(AccessorNames.getter(fieldName, type))
                .addModifiers(Modifier.PUBLIC)
                .returns(type)
                .addStatement("return this.$N", fieldName)
                .build();
        MethodSpec setter = MethodSpec.methodBuilder(AccessorNames.setter(fieldName))
                .addModifiers(Modifier.PUBLIC)
                .addParameter(type, fieldName)
                .addStatement("this.$N = $N", fieldName, fieldName)
                .build();
        return new MethodSpec[]{getter, setter};
    }

    private List<MethodSpec> collectionAccessors(GenerationContext context, FieldSpec field) {
        String fieldName = context.naming().fieldName(field.name());
        String capitalized = AccessorNames.capitalize(fieldName);
        TypeName type = field.type();
        List<MethodSpec> methods = new ArrayList<>();
        methods.add(MethodSpec.methodBuilder("get" + capitalized)
                .addModifiers(Modifier.PUBLIC)
                .returns(type)
                .addStatement("return this.$N", fieldName)
                .build());
        methods.add(MethodSpec.methodBuilder("set" + capitalized)
                .addModifiers(Modifier.PUBLIC)
                .addParameter(type, fieldName)
                .addStatement("this.$N = $N", fieldName, fieldName)
                .build());
        return methods;
    }
}
