def call(String name, String key, String version) {
    def scannerHome = tool 'sonar-scanner'

    withSonarQubeEnv(credentialsId: 'SONAR-TOKEN', installationName: 'sonar-scanner') {
        withEnv([
            "SONAR_SCANNER_HOME=${scannerHome}",
            "SONAR_PROJECT_NAME=${name}",
            "SONAR_PROJECT_KEY=${key}",
            "SONAR_PROJECT_VERSION=${version}"
        ]) {
            sh '''
                "$SONAR_SCANNER_HOME/bin/sonar-scanner" \
                    -Dsonar.projectKey="$SONAR_PROJECT_KEY" \
                    -Dsonar.projectName="$SONAR_PROJECT_NAME" \
                    -Dsonar.projectVersion="$SONAR_PROJECT_VERSION"
            '''
        }
    }
}
