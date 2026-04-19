# Migration Summary

## Objetivo

Transformar o `template-crud-java25` em um template Spring Boot reutilizavel em Java 25, portando apenas funcionalidades genericas inspiradas no `docControlBackEnd` e removendo acoplamentos de dominio, seguranca OAuth/Auth Server/Resource Server e casos de uso especificos.

## Classes Migradas ou Recriadas

- `model/EntidadeGenerica`
- `repository/RepositoryGenerico`
- `service/ServiceGenerico`
- `controller/ControllerGenerico`
- `controller/handle/ControllerExceptionHandler`
- `dto/error/CustomError`
- `dto/error/FieldMessage`
- `dto/error/ValidationError`
- `dto/filter/DynamicFilterRequest`
- `dto/filter/FieldType`
- `predicate/criteria/BooleanTypeExpression`
- `predicate/criteria/DateExpression`
- `predicate/criteria/EnumExpression`
- `predicate/criteria/Expression`
- `predicate/criteria/NumberExpression`
- `predicate/criteria/SearchCriteria`
- `predicate/criteria/SearchPredicate`
- `predicate/criteria/StringExpression`
- `config/swagger/SearchPredicateParameterCustomizer`
- `config/searchgeneric/EntityFieldInfo`
- `config/searchgeneric/EntityMetadataRegistry`
- `config/JacksonConfig`
- `config/resttemplate/BaseRestTemplateConfig`
- `config/resttemplate/DevRestTemplateConfig`
- `config/resttemplate/ProductionRestTemplateConfig`
- `config/resttemplate/HttpConnectionMetrics`
- `config/resttemplate/MetricsInterceptor`
- `config/openai/OpenAiConfig`
- `config/openai/OpenAiProperties`
- `config/storage/R2Config`
- `util/filter/GenericFilterBuilder`
- `service/exceptions/DatabaseException`
- `service/exceptions/ForbiddenException`
- `service/exceptions/ResourceNotFoundException`

## Classes Descartadas

- Configuracoes de Authorization Server, Resource Server, custom grants e security.
- Controllers, services, repositories, predicates e entities de dominio do docControl.
- Modulos de agentes, IA generica, Meta AI, storage service de negocio e `OpenAiQueryService`.
- DTOs de usuario, agentes e IA.
- Validators com nome/acoplamento de documento.
- Migrations e imports de dados de negocio.
- Exemplo funcional em `example/*`: foi criado inicialmente porque o prompt original solicitava um exemplo minimo, mas removido para manter o template inicial sem endpoints ou entidades demonstrativas.

## Classes Refatoradas

- `EntidadeGenerica`: removida dependencia de `AIQueryable`.
- `ControllerGenerico`: removidos imports de dominio e anotacoes `@PreAuthorize`.
- `EntityMetadataRegistry`: deixou de escanear `com.kortega90.docControl.model` e passou a usar o metamodel JPA.
- `OpenAiConfig`: mantem apenas o client OpenAI, sem criar servico de negocio.
- `R2Config`: ativacao condicional por property para nao exigir credenciais no template.
- `JacksonConfig`: removida dependencia `jackson-datatype-hibernate6`, incompativel com Hibernate 7 do Spring Boot 4.
- `GenericFilterBuilder`: mantido como utilitario generico, sem exemplos de dominio.

## Decisoes Arquiteturais

- Pacote base do template: `com.kortega90.templatecrudjava25`.
- Java configurado como 25 via `<java.version>25</java.version>` e `maven-compiler-plugin` com `<release>${java.version}</release>`.
- QueryDSL foi preservado para o search generico.
- Springdoc OpenAPI foi preservado e validado em `/v3/api-docs`.
- OAuth/Auth Server/Resource Server e Spring Security foram removidos para nao acoplar o template.
- `db/migration` foi preservado com uma migration base vazia e reutilizavel.
- OpenAI e R2 ficam desabilitados por padrao e so criam beans quando as properties de enable forem ativadas.

## Validacao Executada

- `mvn clean compile` com `JAVA_HOME=C:\JAVA\zulu25.32.21-ca-jdk25.0.2-win_x64`: sucesso.
- `mvn test` com `JAVA_HOME=C:\JAVA\zulu25.32.21-ca-jdk25.0.2-win_x64`: sucesso.
- Teste de contexto Spring: sucesso.
- Teste de Swagger `/v3/api-docs`: sucesso.
- Busca por referencias residuais a `docControl`: sem ocorrencias em `src` e `pom.xml`.

## Pendencias

- O ambiente padrao do terminal ainda aponta para Java 21. Para compilar sem setar variavel temporaria, ajuste `JAVA_HOME`/`PATH` para `C:\JAVA\zulu25.32.21-ca-jdk25.0.2-win_x64`.
- O Maven em Java 25 mostra warnings de bibliotecas de teste/annotation processing relacionados a Mockito/ByteBuddy/Lombok e APIs futuras do JDK. Eles nao quebram compile nem testes.
