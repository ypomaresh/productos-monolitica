pipeline {
    agent {
        docker {
            image 'maven:3.9.16-eclipse-temurin-21'
        }
    }
    environment {
        MAVEN_OPTS = "-Dmaven.repo.local=${WORKSPACE}/.m2/repository"
        SONAR_USER_HOME = "${WORKSPACE}/.sonar"
    }
    stages {
        stage('Build') {
            steps {
                sh 'mvn clean compile -B -ntp'
            }
        }
        stage('Testing (JUnit + JaCoCo)') {
            steps {
                sh 'mvn test jacoco:report -B -ntp'
            }
            post {
                success {
                    junit 'target/surefire-reports/*.xml'
                    recordCoverage(tools: [[parser: 'JACOCO']])
                }
            }
        }
        stage('Sonar') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -B -ntp'
                }
            }
        }
        stage('Quality Gate') {
            steps {
                timeout(time: 2, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
        stage('Generar artefacto y almacenar en Artifactory') {
            steps {
                sh 'mvn package -DskipTests -B -ntp'
                script {
                    def releaseRepo = 'productos-monolitica-release'
                    def snapshotRepo = 'productos-monolitica-snapshot'

                    def server = Artifactory.server 'artifactory'
                    def pom = readMavenPom file: 'pom.xml'
                    def targetRepo = pom.version.endsWith('-SNAPSHOT') ? snapshotRepo : releaseRepo
                    def groupIdPath = pom.groupId.replaceAll("\\.", "/")

                    def uploadSpec = """
                        {
                            "files": [
                                {
                                    "pattern": "target/.*\\.war",
                                    "target": "${targetRepo}/${groupIdPath}/${pom.artifactId}/${pom.version}/",
                                    "regexp": "true",
                                    "props": "build.url=${env.RUN_DISPLAY_URL};build.number=${env.BUILD_NUMBER}"
                                }
                            ]
                        }
                    """
                    server.upload spec: uploadSpec
                }
            }
        }
    }
    post {
        success {
            archiveArtifacts artifacts: 'target/*.war', fingerprint: true
        }
        cleanup {
            cleanWs()
        }
    }
}
