@Library('shared-lib@master') _
pipeline {
    agent any 
    stages {
        stage('Code Checkout') {
            steps {
                // git clone url branch:master
                git branch: 'main',
                    url: 'https://github.com/Meanborey/devopsdeploy-reactjs'
            }
        }

stage("Code Scan"){
    environment {
        scannerHome= tool 'sonar-scanner' 
    }
    steps{
        script{
            def projectKey = 'devopsdeploy-reactjs' 
            def projectName = 'DevopsdeployReactjs'
            def projectVersion = '1.0.0'  
            sonarScan(projectName, projectKey, projectVersion)
        }      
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

