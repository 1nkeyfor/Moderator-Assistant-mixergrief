# Build tools

Files used by the GitHub Actions build workflow.

- `project-source.zip` — Gradle/Fabric project source archive.
- `patches/RulesRepository.java` — replacement rule repository copied into the extracted source before compilation.

The workflow references these paths directly. Keep them in sync if you rename or replace either file.
