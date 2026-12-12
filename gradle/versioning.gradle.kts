import org.gradle.api.GradleException
import java.io.ByteArrayOutputStream

private val LEGACY_VERSION_CODE = 400004
private val MAX_VERSION_CODE = 2_100_000_000L
private val releaseTagPattern =
    Regex("^v(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)$")

data class AppReleaseVersion(
    val tag: String,
    val name: String,
    val major: Int,
    val minor: Int,
    val patch: Int,
    val versionCode: Int,
)

fun gitOutput(vararg args: String, allowFailure: Boolean = false): String? {
    val stdout = ByteArrayOutputStream()
    val stderr = ByteArrayOutputStream()
    val result = project.exec {
        workingDir(rootProject.rootDir)
        commandLine(listOf("git") + args)
        standardOutput = stdout
        errorOutput = stderr
        isIgnoreExitValue = true
    }
    if (result.exitValue != 0 && !allowFailure) {
        throw GradleException(
            "git ${args.joinToString(" ")} failed: ${stderr.toString(Charsets.UTF_8.name()).trim()}"
        )
    }
    return if (result.exitValue == 0) {
        stdout.toString(Charsets.UTF_8.name()).trim()
    } else {
        null
    }
}

fun gitSucceeds(vararg args: String): Boolean {
    val result = project.exec {
        workingDir(rootProject.rootDir)
        commandLine(listOf("git") + args)
        standardOutput = ByteArrayOutputStream()
        errorOutput = ByteArrayOutputStream()
        isIgnoreExitValue = true
    }
    return result.exitValue == 0
}

fun tryParseReleaseVersion(tag: String): AppReleaseVersion? {
    val match = releaseTagPattern.matchEntire(tag) ?: return null
    val major = match.groupValues[1].toLongOrNull() ?: return null
    val minor = match.groupValues[2].toLongOrNull() ?: return null
    val patch = match.groupValues[3].toLongOrNull() ?: return null
    if (minor > 999 || patch > 999) return null

    val code = major * 100_000L + minor * 1_000L + patch
    if (code > MAX_VERSION_CODE) return null
    return AppReleaseVersion(
        tag = tag,
        name = "$major.$minor.$patch",
        major = major.toInt(),
        minor = minor.toInt(),
        patch = patch.toInt(),
        versionCode = code.toInt(),
    )
}

fun parseReleaseVersion(tag: String): AppReleaseVersion =
    tryParseReleaseVersion(tag)
        ?: throw GradleException(
            "Invalid release tag '$tag'. Expected vX.Y.Z with X >= 0, 0 <= Y,Z <= 999, " +
                "no leading zeroes, and versionCode <= $MAX_VERSION_CODE."
        )

fun releaseVersionsFrom(tags: String?): List<AppReleaseVersion> =
    tags.orEmpty()
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .mapNotNull(::tryParseReleaseVersion)
        .toList()

fun allReleaseVersions(): List<AppReleaseVersion> = releaseVersionsFrom(
    gitOutput("tag", "--list", "v*", "--format=%(refname:strip=2)")
)

fun mergedReleaseVersions(): List<AppReleaseVersion> = releaseVersionsFrom(
    gitOutput(
        "tag", "--merged", "HEAD", "--list", "v*",
        "--format=%(refname:strip=2)"
    )
)

fun currentReleaseTag(): String? {
    val ciRefType = System.getenv("GITHUB_REF_TYPE")
    if (ciRefType == "tag") {
        return System.getenv("GITHUB_REF_NAME")
            ?: throw GradleException("GITHUB_REF_NAME is missing for a tag build.")
    }
    if (!ciRefType.isNullOrBlank()) return null

    return releaseVersionsFrom(
        gitOutput(
            "tag", "--points-at", "HEAD", "--list", "v*",
            "--format=%(refname:strip=2)"
        )
    ).maxByOrNull { it.versionCode }?.tag
}

fun legacyVersion(): AppReleaseVersion = AppReleaseVersion(
    tag = "legacy",
    name = "4.0.0",
    major = 4,
    minor = 0,
    patch = 0,
    versionCode = LEGACY_VERSION_CODE,
)

val explicitReleaseTag = currentReleaseTag()
val baseReleaseVersion = explicitReleaseTag?.let(::parseReleaseVersion)
    ?: mergedReleaseVersions().maxByOrNull { it.versionCode }
    ?: legacyVersion()
val commitSha = System.getenv("GITHUB_SHA")?.take(7)
    ?: gitOutput("rev-parse", "--short=7", "HEAD").orEmpty()
val resolvedVersionName = if (explicitReleaseTag != null) {
    baseReleaseVersion.name
} else {
    "${baseReleaseVersion.name}+$commitSha"
}
val resolvedVersionCode = baseReleaseVersion.versionCode
val isReleaseVersion = explicitReleaseTag != null

extensions.extraProperties["applicationVersionName"] = resolvedVersionName
extensions.extraProperties["applicationVersionCode"] = resolvedVersionCode

fun validateVersionAgainstHistory(version: AppReleaseVersion) {
    if (version.versionCode <= LEGACY_VERSION_CODE) {
        throw GradleException(
            "${version.tag} produces versionCode=${version.versionCode}; " +
                "it must be greater than legacy versionCode=$LEGACY_VERSION_CODE."
        )
    }
    val previous = allReleaseVersions()
        .filter { it.tag != version.tag }
        .maxByOrNull { it.versionCode }
    if (previous != null && version.versionCode <= previous.versionCode) {
        throw GradleException(
            "${version.tag} produces versionCode=${version.versionCode}; " +
                "it must be greater than ${previous.tag} (${previous.versionCode})."
        )
    }
}

fun requireMainBranchWithoutDivergence() {
    val branch = gitOutput("branch", "--show-current").orEmpty()
    if (branch != "main") {
        throw GradleException("Release tags must be created from main; current branch is '$branch'.")
    }
    val counts = gitOutput("rev-list", "--left-right", "--count", "origin/main...HEAD")
        .orEmpty()
        .split(Regex("\\s+"))
        .mapNotNull { it.toIntOrNull() }
    if (counts.size != 2) {
        throw GradleException("Unable to compare HEAD with origin/main. Fetch origin/main first.")
    }
    if (counts[0] != 0) {
        throw GradleException("Local main has diverged from or is behind origin/main. Reconcile it first.")
    }
}

tasks.register("printVersionMetadata") {
    group = "versioning"
    description = "Prints the resolved application version metadata."
    doLast {
        println("versionName=$resolvedVersionName")
        println("versionCode=$resolvedVersionCode")
        println("release=$isReleaseVersion")
        println("tag=${explicitReleaseTag.orEmpty()}")
    }
}

tasks.register("validateReleaseTag") {
    group = "versioning"
    description = "Validates the current release tag, version history, and main containment."
    doLast {
        val tag = explicitReleaseTag
            ?: throw GradleException("The current build is not associated with an exact release tag.")
        val version = parseReleaseVersion(tag)
        validateVersionAgainstHistory(version)

        val isCi = System.getenv("CI").equals("true", ignoreCase = true)
        if (isCi) {
            if (!gitSucceeds("merge-base", "--is-ancestor", "HEAD", "origin/main")) {
                throw GradleException("Release tag '$tag' is not contained in origin/main.")
            }
        } else {
            requireMainBranchWithoutDivergence()
        }
        println("Validated $tag: versionName=${version.name}, versionCode=${version.versionCode}")
    }
}

tasks.register("createReleaseTag") {
    group = "versioning"
    description = "Creates an annotated release tag using -Pversion=X.Y.Z or -Pbump=major|minor|patch."
    doLast {
        val explicitVersion = project.providers.gradleProperty("version").orNull?.trim().orEmpty()
        val bump = project.providers.gradleProperty("bump").orNull?.trim()?.lowercase().orEmpty()
        val dryRun = project.providers.gradleProperty("dryRun").orNull?.equals("true", true) == true
        require((explicitVersion.isEmpty()) xor (bump.isEmpty())) {
            "Specify exactly one of -Pversion=X.Y.Z or -Pbump=major|minor|patch."
        }

        val highest = allReleaseVersions().maxByOrNull { it.versionCode }
        val target = if (explicitVersion.isNotEmpty()) {
            parseReleaseVersion("v${explicitVersion.removePrefix("v")}")
        } else {
            val base = highest
                ?: throw GradleException("No release tag exists. Use -Pversion=X.Y.Z for the first tag.")
            when (bump) {
                "major" -> parseReleaseVersion("v${base.major + 1}.0.0")
                "minor" -> parseReleaseVersion("v${base.major}.${base.minor + 1}.0")
                "patch" -> parseReleaseVersion("v${base.major}.${base.minor}.${base.patch + 1}")
                else -> throw GradleException("Unknown bump '$bump'. Use major, minor, or patch.")
            }
        }
        validateVersionAgainstHistory(target)
        if (gitSucceeds("rev-parse", "-q", "--verify", "refs/tags/${target.tag}")) {
            throw GradleException("Tag ${target.tag} already exists.")
        }

        if (dryRun) {
            println("Would create ${target.tag} at HEAD with versionCode=${target.versionCode}")
            return@doLast
        }

        requireMainBranchWithoutDivergence()
        val status = gitOutput("status", "--porcelain").orEmpty()
        if (status.isNotEmpty()) {
            throw GradleException("The worktree must be clean before creating a release tag.")
        }
        gitOutput("tag", "-a", target.tag, "-m", "Release ${target.tag}", "HEAD")
        println("Created ${target.tag} at HEAD with versionCode=${target.versionCode}")
    }
}
