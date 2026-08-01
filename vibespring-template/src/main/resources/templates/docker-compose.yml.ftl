services:
  app:
    build: .
    ports:
      - "${serverPort}:${serverPort}"
<#if vendor == "POSTGRESQL">
  db:
    image: postgres:16
    environment:
      POSTGRES_DB: ${artifactId}
      POSTGRES_USER: ${databaseUsername!'postgres'}
      POSTGRES_PASSWORD: ${databasePassword!'postgres'}
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data

volumes:
  postgres-data:
</#if>
