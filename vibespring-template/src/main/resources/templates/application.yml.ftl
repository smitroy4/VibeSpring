server:
  port: ${serverPort}
<#if contextPath??>
  servlet:
    context-path: ${contextPath}
</#if>

spring:
  application:
    name: ${artifactId}
  datasource:
    url: ${databaseUrl}
    username: ${databaseUsername!'sa'}
    password: ${databasePassword!''}
    driver-class-name: ${databaseDriver}
  jpa:
    hibernate:
      ddl-auto: ${ddlAuto}
    show-sql: ${showSql?string('true','false')}
    open-in-view: false
