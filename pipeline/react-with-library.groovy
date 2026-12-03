@Library('shared-lib@master') _
pipeline {
    agent any 
    stages {
        stage('Code Checkout') {
            steps {
                // git clone url branch:master
                git url: 'https://github.com/Meanborey/devopsdeploy-reactjs', 
                    branch: 'main'
            }
        }
        stage("Code Scan V2"){
            when{
                expression { false }
            }
            environment {
                scannerHome= tool 'sonar-scanner' 
            }  
            steps{
                script{
                    def key="devopsdeploy-reactjs"
                    sonarScanV2(
                    projectKey: "${key}",
                    command: "${scannerHome}/bin/sonar-scanner \
                            -Dsonar.projectKey=${key}", 
                    version: "1.0.0"
                    )
                }
            }
        }
        stage("Code Scan"){
            when { 
                expression {false }
            }
            environment {
                scannerHome= tool 'sonar-scanner' 
            }
            steps{
                script{
                    def projectKey = 'devopsdeploy-reactjs' 
                    def projectName = 'DevopsdeployReactjs'
                    def projectVersion = '1.0.0'  
                    sonarScan("${projectName}","${projectKey}","${projectVersion}")
                }      
            }        
            }
                

 
        
        stage("Build"){
            steps{
               script{
                def imageName = dockerBuild(
                    imageName: 'lib-react-jenkin', 
                    imageTag: 'v1.0.0',
                    dockerfile: "lib.Dockerfile" ,
                    template: "docker/reactjs.Dockerfile"
                )
                
               }
            }
        }
    
    }
}

