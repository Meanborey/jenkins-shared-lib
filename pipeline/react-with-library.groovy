@Library('shared-lib@master') _
pipeline {
    agent any 
    stages {
        stage('Code Checkout') {
            steps {
                // git clone url branch:master
                git branch: 'main', url: 'https://github.com/keoKAY/spring-sample-product-jpa.git'
            }
        }
        stage('Project Detection') {
            steps {
                script {
                    def scanResult = new ProjectTypeScanner(this).scan()
                    echo "Detected project type: ${scanResult.projectType}"
                    echo "Detected build tools: ${scanResult.buildTools.join(', ')}"
                }
            }
        }
        stage("Code Scan V2"){
            when{
                expression{ false }
            }
            environment {
                scannerHome= tool 'sonar-scanner' 
            }  
            steps{
                script{
                    def key="spring-sample-product-jpa"
                    sonarScanv2(
                    projectKey: "${key}",
                    command: "${scannerHome}/bin/sonar-scanner \
                            -Dsonar.projectKey=${key}", 
                    version: "1.0.0"
                    )
                }
            }
        }
        stage("Code Scan"){
            when{
                expression{ false }
            }
            environment {
                scannerHome= tool 'sonar-scanner' 
            }
            steps{
                script{
                    def projectKey = 'spring-sample-product-jpa'
                    def projectName = 'SpringSampleProductJpa'
                    def projectVersion = '1.0.0'  
                    sonarScan("${projectName}","${projectKey}","${projectVersion}")
                }      
            }        
            }
                

 
        
        stage("Build"){
            when{
                expression{ false }
            }
            steps{
               script{
                def imageName = dockerBuild(
                    imageName: 'lib-spring-jenkin',
                    imageTag: 'v1.0.0',
                    dockerfile: "lib.Dockerfile" ,
                    template: "spring.Dockerfile"
                )
                
               }
            }
        }
    }

    post {
        success {
            telegramNotify(message: """*Build Status:* Success
_Job:_ ${env.JOB_NAME}""")
        }
    }
}

