import jetbrains.buildServer.configs.kotlin.*
import jetbrains.buildServer.configs.kotlin.vcs.GitVcsRoot
import common.DockerBuildTemplate
import common.dockerBuild
import common.standardVcsTrigger

version = "2024.03"

project {
    vcsRoot(AppVcsRoot)
    template(DockerBuildTemplate)
    buildType(BuildAndPushDocker)
}

object AppVcsRoot : GitVcsRoot({
    id("TcDevOpsPocVcs")
    name = "teamcity-poc-app"
    url = "https://github.com/anushagadipudi/tcdevopspoc.git"
    branch = "refs/heads/master"
    branchSpec = "+:refs/heads/*"
})

object BuildAndPushDocker : BuildType({
    name = "Build and Push Docker Image"
    description = "Builds the Node.js app Docker image"

    templates(DockerBuildTemplate)

    vcs {
        root(AppVcsRoot)
    }

    params {
        param("IMAGE_NAME", "%DOCKER_USERNAME%/teamcity-poc-app")
        param("DOCKERFILE_PATH", "app/Dockerfile")
        param("DOCKER_CONTEXT", "app")
        param("DOCKER_USERNAME", "%env.DOCKER_USERNAME%")
        password("DOCKER_PASSWORD", "%env.DOCKER_PASSWORD%")
    }

    triggers {
        standardVcsTrigger(
            paths = listOf("app/**")
        )
    }

    artifactRules = "app/** => app-source.zip"
})
