import utils.docker.Constant
def call() {
    sh """
        echo "Email Message: ${Constant.EMAIL_MESSAGE}"
        whoami
        curl ifconfig.me
        echo "Hello, World!"
    """
}
