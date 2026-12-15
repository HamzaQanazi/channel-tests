// Rainbow Channel Tests pipeline: checkout -> mvn clean test (chosen suite, headless) -> Allure report.
// Needs the Allure Jenkins plugin, a Maven + JDK 17 tool configured under the names below,
// and one "Username with password" credential holding the test account (User A).
pipeline {
    agent any

    tools {
        maven 'Maven3'   // Manage Jenkins > Tools: rename to match your Maven installation
        jdk 'JDK25'      // Manage Jenkins > Tools: must match the JDK name configured there (the project compiles for Java 17+)
    }

    parameters {
        choice(name: 'SUITE',
               choices: ['smoke', 'regression', 'negative'],
               description: 'Runs testng-<SUITE>.xml')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox'], description: 'Browser to run in (headless)')
    }

    // the display name is not a secret; the email and password come from the Jenkins credential below
    environment {
        USERA_DISPLAYNAME = 'Hamza T1'
    }

    options {
        timestamps()
        timeout(time: 90, unit: 'MINUTES')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Test') {
            steps {
                // credentials become USERA_EMAIL / USERA_PASSWORD ..., which ConfigReader reads
                withCredentials([
                    usernamePassword(credentialsId: 'rainbow-user-a', usernameVariable: 'USERA_EMAIL', passwordVariable: 'USERA_PASSWORD')
                ]) {
                    script {
                        def cmd = "mvn -B clean test -Dsuite=testng-${params.SUITE}.xml -Dbrowser=${params.BROWSER} -Dheadless=true"
                        if (isUnix()) {
                            sh cmd
                        } else {
                            bat cmd
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            allure includeProperties: false, results: [[path: 'target/allure-results']]
        }
    }
}
