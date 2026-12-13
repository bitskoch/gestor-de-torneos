pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    options {
        skipDefaultCheckout(true)
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and test') {
            steps {
                bat 'mvn -B -ntp clean verify'
            }
        }

        stage('Selenium') {
            steps {
                bat 'mvn -B -ntp -Dtest=TorneoSeleniumIT test'
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
        }
        success {
            archiveArtifacts artifacts: 'target/torneos.jar', fingerprint: true
        }
    }
}
