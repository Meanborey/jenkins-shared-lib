def call(Map config = [:]) {
    def imageName = config.imageName
    def imageTag = config.imageTag
    def dockerfile = config.dockerfile
    def template = config.template

    if (!imageName || !imageTag || !dockerfile || !template) {
        error 'dockerBuild requires imageName, imageTag, dockerfile, and template'
    }

    writeFile file: dockerfile, text: libraryResource(template)
    return docker.build("${imageName}:${imageTag}", "-f ${dockerfile} .")
}
