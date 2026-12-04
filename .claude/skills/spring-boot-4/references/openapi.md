# OpenAPI-first (extracts)

Source of truth: `contracts/openapi.yaml` (ADR 0005). Check the current plugin version before pinning it.

## Generator settings (`openapi-generator-maven-plugin`, 7.20+ for Boot 4)
- `generatorName=spring`, `useSpringBoot4=true`, `useJackson3=true`, `useTags=true`, `openApiNullable=false`.
- `modelNameSuffix=Dto`: no clash with domain types.
- Output under `target/generated-sources/openapi`, never committed, never edited.
- With `delegatePattern=true`, keep `skipDefaultInterface=false` (the controller instantiates a no-op delegate)
  and cover every operation with a contract test.

## Gotchas
- `useSpringBoot3=true` on a Boot 4 build.
- `generateSupportingFiles=true` adds a second `@SpringBootApplication`: list only
  `<supportingFilesToGenerate>ApiUtil.java</supportingFilesToGenerate>`.
- Mixing generated models with hand-written ones.
