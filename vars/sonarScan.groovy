@Library('shared-lib@master') _

pipeline {
    agent any

    stages {
        stage('Code Checkout') {
            steps {
                git branch: 'master',
                    url: 'https://github.com/Meanborey/jenkins-shared-lib-g13.git'
            }
        }

        stage('Code Scan') {
            steps {
                sonarScan(
                    'ReactjsDevOps13template',
                    'reactjs-devops13-template',
                    '1.0.0'
                )
            }
        }

       stage("Build"){
            steps{
                sh """
                    docker build -t jenkins-react -f prod.Dockerfile .
                """
            }
        }
    }
}