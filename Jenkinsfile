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

        stage('Rendimiento JMeter') {
            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'
                    $resultados = 'target/jmeter-torneos.jtl'
                    if (Test-Path -LiteralPath $resultados) {
                        Remove-Item -LiteralPath $resultados
                    }
                    & jmeter.bat -n -t qa/jmeter/consultar-torneos.jmx -l $resultados -j target/jmeter.log
                    if ($LASTEXITCODE -ne 0) {
                        throw 'JMeter no pudo ejecutar el plan.'
                    }
                    $muestras = @(Import-Csv -LiteralPath $resultados)
                    $fallos = @($muestras | Where-Object { $_.success -ne 'true' })
                    if ($muestras.Count -ne 25 -or $fallos.Count -gt 0) {
                        throw "JMeter registró $($muestras.Count) de 25 muestras y $($fallos.Count) fallos."
                    }
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'target/jmeter-torneos.jtl, target/jmeter.log', allowEmptyArchive: true
                }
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
