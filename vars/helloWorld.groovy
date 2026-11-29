def call() {
    sh """
        whoami
        curl ifconfig.me
        echo "Hello, World!"
    """
}
