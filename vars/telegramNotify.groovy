def call(Map config = [:]) {
    def message = config.message
    def parseMode = config.parseMode ?: 'Markdown'
    def credentialsId = config.credentialsId ?: 'TELEGRAM_BOT'

    if (!message) {
        error 'Telegram message is required.'
    }

    withCredentials([
        usernamePassword(
            credentialsId: credentialsId,
            usernameVariable: 'TELEGRAM_CHAT_ID',
            passwordVariable: 'TELEGRAM_TOKEN'
        )
    ]) {
        withEnv([
            "TELEGRAM_MESSAGE=${message}",
            "TELEGRAM_PARSE_MODE=${parseMode}"
        ]) {
            sh '''
                set +x
                curl --fail --silent --show-error --request POST \
                    "https://api.telegram.org/bot${TELEGRAM_TOKEN}/sendMessage" \
                    --data-urlencode "chat_id=${TELEGRAM_CHAT_ID}" \
                    --data-urlencode "parse_mode=${TELEGRAM_PARSE_MODE}" \
                    --data-urlencode "text=${TELEGRAM_MESSAGE}"
            '''
        }
    }
}
