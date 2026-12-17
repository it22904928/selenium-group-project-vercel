pipeline {
    agent any

    tools {
        jdk 'jdk21'
        maven 'maven3'
    }

    triggers {
        githubPush()
        cron('H 2 * * *')
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '30'))
        timeout(time: 60, unit: 'MINUTES')
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Test') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B clean test -Dheadless=true -Dbrowser=chrome -Dmaven.test.failure.ignore=true'
                    } else {
                        bat 'mvn -B clean test -Dheadless=true -Dbrowser=chrome -Dmaven.test.failure.ignore=true'
                    }
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true

            script {
                if (fileExists('allure-results')) {
                    allure commandline: 'allure', includeProperties: false,
                            results: [[path: 'allure-results']]
                } else {
                    echo 'No Allure results were generated.'
                }
            }

            archiveArtifacts artifacts: 'allure-results/**, allure-report/**, target/surefire-reports/*.xml',
                    allowEmptyArchive: true,
                    fingerprint: true
        }
    }
}
