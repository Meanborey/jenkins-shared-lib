class ProjectTypeScanner implements Serializable {
    private final def steps

    ProjectTypeScanner(def steps) {
        this.steps = steps
    }

    Map scan(String directory = '.') {
        def packageJson = readIfPresent(directory, 'package.json')
        def pom = readIfPresent(directory, 'pom.xml')
        def gradle = readIfPresent(directory, 'build.gradle')
        def gradleKts = readIfPresent(directory, 'build.gradle.kts')
        def packageManagerFiles = [
            npm: exists(directory, 'package-lock.json') || exists(directory, 'npm-shrinkwrap.json'),
            yarn: exists(directory, 'yarn.lock'),
            pnpm: exists(directory, 'pnpm-lock.yaml')
        ]

        def hasNodeProject = packageJson != null
        def hasGradle = gradle != null || gradleKts != null || exists(directory, 'gradlew')
        def hasMaven = pom != null || exists(directory, 'mvnw')
        def springBuildFiles = [pom, gradle, gradleKts].findAll { it != null }.join('\n')
        def isSpring = (springBuildFiles =~ /(?i)org\.springframework|spring-boot/).find()
        def isReact = hasNodeProject && (packageJson =~ /(?m)["']react["']\s*:/).find()

        def buildTools = []
        if (hasNodeProject) {
            buildTools << 'Node.js'
            if (packageManagerFiles.npm || (!packageManagerFiles.yarn && !packageManagerFiles.pnpm)) {
                buildTools << 'npm'
            }
            if (packageManagerFiles.yarn) {
                buildTools << 'Yarn'
            }
            if (packageManagerFiles.pnpm) {
                buildTools << 'pnpm'
            }
        }
        if (hasGradle) {
            buildTools << 'Gradle'
        }
        if (hasMaven) {
            buildTools << 'Maven'
        }

        def projectType = isReact ? 'React' :
            isSpring ? 'Spring' :
            hasNodeProject ? 'Node.js' :
            hasGradle || hasMaven ? 'Java' : 'Unknown'

        return [projectType: projectType, buildTools: buildTools]
    }

    private boolean exists(String directory, String fileName) {
        steps.fileExists(projectPath(directory, fileName))
    }

    private String readIfPresent(String directory, String fileName) {
        def path = projectPath(directory, fileName)
        steps.fileExists(path) ? steps.readFile(file: path) : null
    }

    private String projectPath(String directory, String fileName) {
        !directory || directory == '.' ? fileName : "${directory.replaceAll('/+$', '')}/${fileName}"
    }
}
