# Productos Monolítica (`productos-monolitica`)

Aplicación monolítica en Java 21 empaquetada como **WAR** (`application/war`) para la gestión de productos, desarrollada como parte del Trabajo Final de DevSecOps.

- **Repositorio GitHub:** `https://github.com/ypomaresh/productos-monolitica`
- **Artefacto generado:** `target/productos-monolitica-1.0.0.war`

## Descripción del Pipeline (`Jenkinsfile`)

El pipeline se ejecuta en Jenkins sobre un agente Docker (`maven:3.9.16-eclipse-temurin-21`) y consta de los siguientes stages:

1. **Build:** Compila el proyecto con `mvn clean compile -B -ntp`.
2. **Testing (JUnit + JaCoCo):** Ejecuta las pruebas unitarias con JUnit 5 y genera el reporte de cobertura con JaCoCo (`mvn test jacoco:report -B -ntp`), publicando los resultados en Jenkins (`junit` y `recordCoverage`).
3. **Sonar:** Envía el análisis estático y la cobertura de JaCoCo a SonarQube (`withSonarQubeEnv('sonarqube')`).
4. **Quality Gate:** Espera el resultado del Quality Gate de SonarQube (`waitForQualityGate abortPipeline: true`).
5. **Generar artefacto y almacenar en Artifactory:** Empaqueta el archivo `.war` (`mvn package -DskipTests -B -ntp`) y lo publica en JFrog Artifactory (`productos-monolitica-release` / `productos-monolitica-snapshot`) mediante File Spec (`server.upload`).

## Ejecución local

```bash
./mvnw clean test jacoco:report package
```
