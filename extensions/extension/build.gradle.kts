extension {
    name = "extensions/extension.mpe"
}

android {
    namespace = "app.liquidgboard.extension"

    sourceSets["main"].java.srcDir(layout.projectDirectory.dir(helperDir("src")))
}

// The keyboard code lives in the LiquidGboard repo (helper/). It is read from the git submodule
// liquidgboard/ (pinned to a release) by default; point -Plgb.helperDir=<path to LiquidGboard/helper> at a checkout to
// develop against it.
fun helperDir(child: String): String =
    (findProperty("lgb.helperDir") as String? ?: rootDir.resolve("liquidgboard/helper").path) + "/" + child

// Stand-ins for Honor's hidden framework classes. They exist only so the helper compiles: the real
// classes are on the phone, so they must never end up in the extension.
val androidComponents = extensions.getByType<com.android.build.api.variant.ApplicationAndroidComponentsExtension>()

val honorStubs = tasks.register<JavaCompile>("compileHonorStubs") {
    source(fileTree(helperDir("stubs")) { include("**/*.java") })
    classpath = files(androidComponents.sdkComponents.bootClasspath)
    destinationDirectory.set(layout.buildDirectory.dir("honor-stubs"))
    options.release.set(11)
}

val honorStubsJar = tasks.register<Jar>("honorStubsJar") {
    from(honorStubs.map { it.destinationDirectory })
    archiveFileName.set("honor-stubs.jar")
    destinationDirectory.set(layout.buildDirectory.dir("honor-stubs-jar"))
}

dependencies {
    compileOnly(files(honorStubsJar.flatMap { it.archiveFile }))
}
