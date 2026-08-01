export type AuthenticationMode = "NONE" | "BASIC" | "JWT";
export type CascadeType =
  | "ALL"
  | "PERSIST"
  | "MERGE"
  | "REMOVE"
  | "DETACH"
  | "REFRESH";
export type DatabaseVendor =
  | "H2"
  | "POSTGRESQL"
  | "MYSQL"
  | "MARIADB"
  | "HSQLDB"
  | "ORACLE"
  | "SQLSERVER"
  | "SQLITE";
export type DdlAuto = "NONE" | "VALIDATE" | "UPDATE" | "CREATE" | "CREATE_DROP";
export type DtoKind = "RESPONSE" | "CREATE_REQUEST" | "UPDATE_REQUEST" | "CUSTOM";
export type FetchType = "LAZY" | "EAGER";
export type FieldType =
  | "STRING"
  | "TEXT"
  | "INTEGER"
  | "LONG"
  | "DOUBLE"
  | "BIG_DECIMAL"
  | "BOOLEAN"
  | "LOCAL_DATE"
  | "LOCAL_DATE_TIME"
  | "INSTANT"
  | "UUID"
  | "ENUM"
  | "BINARY"
  | "JSON";
export type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";
export type IdGenerationType = "NONE" | "IDENTITY" | "SEQUENCE" | "UUID";
export type ProjectFeature =
  | "MAPSTRUCT"
  | "SPECIFICATIONS"
  | "DYNAMIC_QUERY"
  | "DOCKER"
  | "DOCKER_COMPOSE"
  | "GITHUB_ACTIONS"
  | "OPENAPI"
  | "SECURITY"
  | "ACTUATOR";
export type QueryOperator =
  | "EQUALS"
  | "NOT_EQUALS"
  | "CONTAINS"
  | "STARTS_WITH"
  | "ENDS_WITH"
  | "GREATER_THAN"
  | "GREATER_THAN_OR_EQUAL"
  | "LESS_THAN"
  | "LESS_THAN_OR_EQUAL"
  | "IN"
  | "NOT_IN"
  | "BETWEEN"
  | "IS_NULL"
  | "IS_NOT_NULL";
export type RelationshipType =
  | "ONE_TO_ONE"
  | "ONE_TO_MANY"
  | "MANY_TO_ONE"
  | "MANY_TO_MANY";
export type SortDirection = "ASC" | "DESC";
export type ValidationRuleType =
  | "NOT_NULL"
  | "NOT_BLANK"
  | "SIZE"
  | "MIN"
  | "MAX"
  | "MIN_LENGTH"
  | "MAX_LENGTH"
  | "PATTERN"
  | "EMAIL"
  | "POSITIVE"
  | "POSITIVE_OR_ZERO"
  | "NEGATIVE"
  | "NEGATIVE_OR_ZERO"
  | "PAST"
  | "FUTURE";

export interface BuildConfig {
  javaVersion: string;
  springBootVersion: string;
}

export interface WebConfig {
  contextPath?: string;
  serverPort: number;
  corsEnabled: boolean;
}

export interface DatabaseConfig {
  vendor: DatabaseVendor;
  url?: string;
  username?: string;
  password?: string;
  ddlAuto: DdlAuto;
  showSql: boolean;
}

export interface ProjectConfig {
  database: DatabaseConfig;
  web: WebConfig;
  build: BuildConfig;
}

export interface ValidationRule {
  type: ValidationRuleType;
  parameters: Record<string, unknown>;
}

export interface Field {
  name: string;
  type: FieldType;
  columnName?: string;
  primaryKey: boolean;
  idGeneration: IdGenerationType;
  nullable: boolean;
  unique: boolean;
  length?: number;
  precision?: number;
  scale?: number;
  defaultValue?: string;
  indexed: boolean;
  enumType?: string;
  validations: ValidationRule[];
  comment?: string;
}

export interface Relationship {
  name: string;
  type: RelationshipType;
  targetEntity: string;
  mappedBy?: string;
  joinColumn?: string;
  owning: boolean;
  cascade: CascadeType[];
  fetch: FetchType;
  orphanRemoval: boolean;
  comment?: string;
}

export interface IndexDefinition {
  name?: string;
  columns: string[];
  unique: boolean;
}

export interface SecurityRule {
  entity?: string;
  operations: HttpMethod[];
  roles: string[];
}

export interface Entity {
  name: string;
  tableName?: string;
  schema?: string;
  comment?: string;
  auditable: boolean;
  softDelete: boolean;
  optimisticLocking: boolean;
  fields: Field[];
  relationships: Relationship[];
  indexes: IndexDefinition[];
  security: SecurityRule[];
}

export interface DtoField {
  source: string;
  targetName?: string;
  ignored: boolean;
}

export interface DtoDefinition {
  name?: string;
  entity: string;
  kind: DtoKind;
  fields: DtoField[];
  description?: string;
}

export interface MethodParameter {
  name: string;
  type: string;
}

export interface RepositoryMethod {
  name: string;
  returnType: string;
  parameters: MethodParameter[];
  query?: string;
  nativeQuery: boolean;
  paginated: boolean;
}

export interface RepositoryDefinition {
  entity: string;
  name?: string;
  customMethods: RepositoryMethod[];
}

export interface ServiceDefinition {
  entity: string;
  name?: string;
  queries: string[];
}

export interface Filter {
  field: string;
  operator: QueryOperator;
  value?: string;
}

export interface SortField {
  field: string;
  direction: SortDirection;
}

export interface Pagination {
  enabled: boolean;
  defaultPageSize: number;
  maxPageSize: number;
}

export interface QueryDefinition {
  name: string;
  entity: string;
  filters: Filter[];
  sort: SortField[];
  pagination: Pagination;
}

export interface MappingDefinition {
  entity: string;
  dto: string;
  ignoreUpdateFields: string[];
}

export interface SecurityConfig {
  enabled: boolean;
  authentication: AuthenticationMode;
  rules: SecurityRule[];
}

export interface Project {
  name: string;
  description?: string;
  groupId: string;
  artifactId: string;
  version: string;
  basePackage: string;
  features: ProjectFeature[];
  config: ProjectConfig;
  entities: Entity[];
  dtos: DtoDefinition[];
  repositories: RepositoryDefinition[];
  services: ServiceDefinition[];
  queries: QueryDefinition[];
  mappings: MappingDefinition[];
  security: SecurityConfig;
}
