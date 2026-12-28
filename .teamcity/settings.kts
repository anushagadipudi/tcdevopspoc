import jetbrains.buildServer.configs.kotlin.*
import common.DockerBuildTemplate
import common.standardGitVcsRoot
import common.dockerBuild
import common.standardVcsTrigger

version = "2024.03"

project {
    vcsRoot(AppVcsRoot)
    template(DockerBuildTemplate)
    buildType(BuildAndPushDocker)
}

object AppVcsRoot = standardGitVcsRoot(
    id = "TcDevOpsPocVcs",
    name = "teamcity-poc-app",
    repoUrl = "https://github.com/anushagadipudi/tcdevopspoc.git",
    branch = "master"
)

object BuildAndPushDocker : BuildType({
    name = "Build and Push Docker Image"
    description = "Builds the Node.js app Docker image"

    templates(DockerBuildTemplate)   // inherit all steps, triggers, features

    vcs {
        root(AppVcsRoot)
    }

    // Override only what differs from the template defaults
    params {
        param("IMAGE_NAME", "teamcity-poc-app")
        param("DOCKERFILE_PATH", "tcdevopspoc/app/Dockerfile")
        param("DOCKER_CONTEXT", "tcdevopspoc/app")
    }

    triggers {
        standardVcsTrigger(
            paths = listOf("tcdevopspoc/app/**")
        )
    }

    artifactRules = "tcdevopspoc/app/** => app-source.zip"
})
