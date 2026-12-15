pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    options {
        skipDefaultCheckout(true)
    }

    parameters {
        booleanParam(name: 'RUN_SONARQUBE', defaultValue: false, description: 'Analizar código y esperar el Quality Gate')
        booleanParam(name: 'RUN_ZAP', defaultValue: false, description: 'Generar el informe pasivo de ZAP')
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

        stage('ZAP pasivo') {
            when { expression { params.RUN_ZAP } }
            options { timeout(time: 5, unit: 'MINUTES') }
            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'
                    $plan = (Resolve-Path -LiteralPath 'qa/zap/pasivo.yaml').Path
                    $zapHome = Join-Path $PWD 'target/zap-home'
                    New-Item -ItemType Directory -Force -Path $zapHome, 'target/zap' | Out-Null
                    $zap = (Get-Command zap.bat -CommandType Application -ErrorAction Stop).Source
                    Push-Location -LiteralPath (Split-Path -Parent $zap)
                    try {
                        & $zap -cmd -port 8095 -dir $zapHome -autorun $plan
                    } finally {
                        Pop-Location
                    }
                    if ($LASTEXITCODE -ne 0) {
                        throw "El plan pasivo de ZAP falló con código $LASTEXITCODE."
                    }
                    if (-not (Test-Path -LiteralPath 'target/zap/zap-pasivo.html' -PathType Leaf)) {
                        throw 'ZAP no generó el informe HTML.'
                    }
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'target/zap/zap-pasivo.html', allowEmptyArchive: true
                }
            }
        }

        stage('SonarQube') {
            when { expression { params.RUN_SONARQUBE } }
            options { timeout(time: 10, unit: 'MINUTES') }
            steps {
                withCredentials([string(credentialsId: 'sonarqube-token', variable: 'SONAR_TOKEN')]) {
                    bat 'call sonar-scanner.bat -Dsonar.qualitygate.wait=true'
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
