package dev.vibespring.generator.relationship;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import dev.vibespring.core.context.GenerationContext;
import dev.vibespring.core.relationship.ResolvedRelationship;
import dev.vibespring.generator.SupportClasses;
import dev.vibespring.model.Entity;
import dev.vibespring.model.Field;
import dev.vibespring.model.Relationship;
import dev.vibespring.model.enums.CascadeType;
import dev.vibespring.model.enums.FetchType;
import dev.vibespring.model.enums.RelationshipType;

import javax.lang.model.element.Modifier;
import java.util.List;
import java.util.Objects;

/**
 * Generates the JPA member declarations for the relationships of an entity.
 *
 * <p>This is a collaborator of {@link dev.vibespring.generator.entity.EntityGenerator}: it emits
 * only the {@link FieldSpec}s that describe associations, keeping entity generation small and this
 * concern independently testable.</p>
 */
public final class RelationshipMemberGenerator {

    /**
     * Generates the relationship members of an entity.
     *
     * @param context the generation context
     * @param entity  the entity
     * @return the relationship field specs
     */
    public List<FieldSpec> generate(GenerationContext context, Entity entity) {
        Objects.requireNonNull(context, "context must not be null");
        Objects.requireNonNull(entity, "entity must not be null");
        return context.relationshipsOf(entity).stream()
                .map(resolved -> member(context, resolved))
                .toList();
    }

    private FieldSpec member(GenerationContext context, ResolvedRelationship resolved) {
        Relationship relationship = resolved.relationship();
        ClassName target = ClassName.get(
                context.packaging().entityPackage(context.project().basePackage()),
                context.naming().entityClassName(resolved.target().name()));

        TypeName type;
        if (resolved.isCollection()) {
            type = ParameterizedTypeName.get(SupportClasses.SET, target);
        } else {
            type = target;
        }

        FieldSpec.Builder builder = FieldSpec.builder(type,
                context.naming().fieldName(relationship.name()), Modifier.PRIVATE);
        builder.addAnnotation(relationshipAnnotation(context, resolved));
        separateJoinColumn(context, resolved).ifPresent(builder::addAnnotation);
        if (resolved.isCollection()) {
            builder.initializer("new $T<>()", SupportClasses.LINKED_HASH_SET);
        }
        return builder.build();
    }

    private AnnotationSpec relationshipAnnotation(GenerationContext context,
                                                 ResolvedRelationship resolved) {
        Relationship relationship = resolved.relationship();
        boolean owning = relationship.owning();
        String mappedBy = relationship.mappedBy();

        return switch (relationship.type()) {
            case ONE_TO_ONE -> {
                AnnotationSpec.Builder b = AnnotationSpec.builder(SupportClasses.ONE_TO_ONE);
                addCascade(b, relationship);
                addFetch(b, relationship);
                addOrphanRemoval(b, relationship);
                if (mappedBy != null) {
                    b.addMember("mappedBy", "$S", mappedBy);
                } else {
                    b.addMember("joinColumn", "$L",
                            joinColumn(context, resolved));
                }
                yield b.build();
            }
            case ONE_TO_MANY -> {
                AnnotationSpec.Builder b = AnnotationSpec.builder(SupportClasses.ONE_TO_MANY);
                addCascade(b, relationship);
                addFetch(b, relationship);
                addOrphanRemoval(b, relationship);
                if (mappedBy != null) {
                    b.addMember("mappedBy", "$S", mappedBy);
                }
                yield b.build();
            }
            case MANY_TO_ONE -> {
                AnnotationSpec.Builder b = AnnotationSpec.builder(SupportClasses.MANY_TO_ONE);
                addCascade(b, relationship);
                addFetch(b, relationship);
                yield b.build();
            }
            case MANY_TO_MANY -> manyToMany(context, relationship, resolved, owning);
        };
    }

    private AnnotationSpec manyToMany(GenerationContext context, Relationship relationship,
                                      ResolvedRelationship resolved, boolean owning) {
        AnnotationSpec.Builder b = AnnotationSpec.builder(SupportClasses.MANY_TO_MANY);
        addCascade(b, relationship);
        addFetch(b, relationship);
        if (!owning) {
            b.addMember("mappedBy", "$S", relationship.mappedBy());
            return b.build();
        }
        String ownerTable = context.naming().tableName(resolved.owner().name());
        String targetTable = context.naming().tableName(resolved.target().name());
        AnnotationSpec ownerJoin = AnnotationSpec.builder(SupportClasses.JOIN_COLUMN)
                .addMember("name", "$S", ownerTable + "_" + primaryKeyColumn(context, resolved.owner()))
                .build();
        AnnotationSpec targetJoin = AnnotationSpec.builder(SupportClasses.JOIN_COLUMN)
                .addMember("name", "$S", targetTable + "_" + primaryKeyColumn(context, resolved.target()))
                .build();
        AnnotationSpec joinTable = AnnotationSpec.builder(SupportClasses.JOIN_TABLE)
                .addMember("name", "$S", ownerTable + "_" + targetTable)
                .addMember("joinColumns", "$L", ownerJoin)
                .addMember("inverseJoinColumns", "$L", targetJoin)
                .build();
        b.addMember("joinTable", "$L", joinTable);
        return b.build();
    }

    private AnnotationSpec joinColumn(GenerationContext context, ResolvedRelationship resolved) {
        Entity owner = resolved.owner();
        Relationship relationship = resolved.relationship();
        String name = relationship.joinColumn() != null
                ? relationship.joinColumn()
                : defaultJoinColumnName(context, owner, relationship);
        return AnnotationSpec.builder(SupportClasses.JOIN_COLUMN)
                .addMember("name", "$S", name)
                .build();
    }

    private java.util.Optional<AnnotationSpec> separateJoinColumn(GenerationContext context,
                                                                  ResolvedRelationship resolved) {
        Relationship relationship = resolved.relationship();
        return switch (relationship.type()) {
            case MANY_TO_ONE -> java.util.Optional.of(joinColumn(context, resolved));
            case ONE_TO_MANY ->
                    relationship.mappedBy() == null
                            ? java.util.Optional.of(joinColumn(context, resolved))
                            : java.util.Optional.empty();
            default -> java.util.Optional.empty();
        };
    }

    private String defaultJoinColumnName(GenerationContext context, Entity owner,
                                         Relationship relationship) {
        String pkColumn = primaryKeyColumn(context, owner);
        return switch (relationship.type()) {
            case ONE_TO_ONE, MANY_TO_ONE ->
                    context.naming().columnName(relationship.name()) + "_" + pkColumn;
            case ONE_TO_MANY ->
                    context.naming().tableName(owner.name()) + "_" + pkColumn;
            case MANY_TO_MANY -> null;
        };
    }

    private String primaryKeyColumn(GenerationContext context, Entity entity) {
        for (Field field : entity.fields()) {
            if (field.primaryKey()) {
                if (field.columnName() != null) {
                    return field.columnName();
                }
                return context.naming().columnName(field.name());
            }
        }
        return "id";
    }

    private static void addCascade(AnnotationSpec.Builder builder, Relationship relationship) {
        for (CascadeType cascade : relationship.cascade()) {
            builder.addMember("cascade", "$T.$L", SupportClasses.CASCADE_TYPE, cascade.name());
        }
    }

    private static void addFetch(AnnotationSpec.Builder builder, Relationship relationship) {
        FetchType fetch = relationship.fetch();
        if (fetch != null) {
            builder.addMember("fetch", "$T.$L", SupportClasses.FETCH_TYPE, fetch.name());
        }
    }

    private static void addOrphanRemoval(AnnotationSpec.Builder builder, Relationship relationship) {
        if (relationship.orphanRemoval()) {
            builder.addMember("orphanRemoval", "$L", true);
        }
    }
}
