import java.io.File

plugins {
    java
    // Bundles the plugin (and any dependencies you choose to shade) into a single jar
    id("com.gradleup.shadow") version "9.4.1"
}

group = providers.gradleProperty("maven_group").get()
version = providers.gradleProperty("plugin_version").get()
val mc = providers.gradleProperty("mc").get()
val pluginId = providers.gradleProperty("plugin_id").get()
val pluginName = providers.gradleProperty("plugin_name").get()

// The Java version your plugin's bytecode targets.
// Must be <= the Java version ZenithProxy runs on (the 1.21.4 channel runs Java 21+, 26.x runs Java 25).
val javaReleaseVersion = if (mc.startsWith("1.")) 21 else 25

// Code that differs between Minecraft versions lives in src/compat/<dir>.
val compatDir = if (mc.startsWith("1.")) mc else mc.substringBefore('.')

java {
    toolchain {
        // The JDK used to *compile*. Must be >= the JDK ZenithProxy was built with (25)
        // because compilation runs ZenithProxy's bundled annotation processor.
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
    // Repos used by ZenithProxy — only needed if you `shade` extra dependencies
    maven("https://maven.2b2t.vc/releases")
    maven("https://maven.2b2t.vc/remote")
}

// --- ZenithProxy API jar ------------------------------------------------------
// Plugins compile against the ZenithProxy "fat" jar — the exact jar the launcher
// runs. It bundles the entire API plus the @Plugin annotation processor that emits
// your plugin's metadata file (zenithproxy.plugin.json). No Maven publishing needed.
val zenithJarPath: String = providers.gradleProperty("zenith_jar")
    .orElse(layout.projectDirectory.file("libs/ZenithProxy.jar").asFile.absolutePath)
    .get()
val zenithJar = files(zenithJarPath)

dependencies {
    // `compileOnly` + `annotationProcessor`: the proxy provides these classes at runtime,
    // and running it as an annotation processor generates your plugin's metadata file.
    compileOnly(zenithJar)
    annotationProcessor(zenithJar)
}

// Fail early with a helpful message if the API jar is missing
val checkZenithJar = tasks.register("checkZenithJar") {
    val path = zenithJarPath
    doFirst {
        if (!File(path).exists()) {
            throw GradleException(
                "\nZenithProxy API jar not found at:\n  $path\n\n" +
                "Place the ZenithProxy fat jar (the one the launcher runs) at libs/ZenithProxy.jar,\n" +
                "or point the build at it with: -Pzenith_jar=/path/to/ZenithProxy.jar\n" +
                "You can copy it from your ZenithProxy install dir or download it from:\n" +
                "  https://github.com/rfresh2/ZenithProxy/releases  (asset: ZenithProxy.jar, +java.<mc> channel)\n"
            )
        }
    }
}

// --- BuildConstants templating ------------------------------------------------
// Replaces ${...} placeholders in src/main/templates with values from gradle.properties
val templateProps = mapOf(
    "version" to version.toString(),
    "mc_version" to mc,
    "plugin_id" to pluginId,
    "maven_group" to group.toString(),
)
val generateTemplates = tasks.register<Copy>("generateTemplates") {
    inputs.properties(templateProps)
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/templates/java/main"))
    expand(templateProps)
    filteringCharset = "UTF-8"
}

sourceSets.named("main") {
    java.srcDir(generateTemplates.map { it.destinationDir })
    java.srcDir("src/compat/$compatDir")
}

tasks.withType<JavaCompile>().configureEach {
    dependsOn(checkZenithJar)
    options.encoding = "UTF-8"
    options.release = javaReleaseVersion
}

// --- Packaging ----------------------------------------------------------------
tasks.named<Jar>("jar") {
    enabled = false // the shadow jar is the plugin artifact
}

tasks.named<Jar>("shadowJar") {
    archiveBaseName = pluginName
    archiveVersion = "$version+$mc"
    archiveClassifier = ""
}

tasks.named("build") {
    dependsOn("shadowJar")
}

// --- Local testing ------------------------------------------------------------
// `./gradlew run` launches ZenithProxy with this plugin loaded in the ./run directory.
// First run walks you through the normal proxy setup (account, target server, etc.).
val pluginJar = tasks.named<Jar>("shadowJar").flatMap { it.archiveFile }

val installPluginToRun = tasks.register<Copy>("installPluginToRun") {
    from(pluginJar)
    into(layout.projectDirectory.dir("run/plugins"))
}

tasks.register<JavaExec>("run") {
    group = "application"
    description = "Run ZenithProxy with this plugin loaded (local testing)"
    dependsOn(installPluginToRun)
    notCompatibleWithConfigurationCache("Interactive proxy console reads System.in")
    classpath = zenithJar
    mainClass = "com.zenith.Proxy"
    workingDir = layout.projectDirectory.dir("run").asFile
    standardInput = System.`in`
    jvmArgs = listOf(
        "-Xmx300m",
        "--enable-native-access=ALL-UNNAMED",
        "--sun-misc-unsafe-memory-access=allow",
    )
    outputs.upToDateWhen { false }
}
