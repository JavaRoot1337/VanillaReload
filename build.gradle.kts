plugins {
    `java-library`
}

group = "ru.javaroot"
version = "1.0.0"

val targetJava = 25
val paperApiVersion: String by project
val localPluginsPath = (project.findProperty("localPluginsDir") as String?)
    ?: System.getenv("VR_PLUGINS_DIR")
    ?: "C:/Users/ROOT/Desktop/26.2/plugins"
val localPluginsDir = file(localPluginsPath)

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    mavenCentral()
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(targetJava))
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
    compileOnly("com.zaxxer:HikariCP:6.2.1")
    compileOnly("me.clip:placeholderapi:2.11.6")

    testImplementation("io.papermc.paper:paper-api:$paperApiVersion")
    testImplementation("com.zaxxer:HikariCP:6.2.1")
    testImplementation("org.xerial:sqlite-jdbc:3.49.1.0")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-core:5.15.2")
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(targetJava)
        options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-processing"))
    }

    processResources {
        filteringCharset = "UTF-8"
        val props = mapOf("version" to project.version.toString())
        inputs.properties(props)
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
    }

    test {
        useJUnitPlatform()
    }

    jar {
        archiveBaseName.set("VanillaReload")
    }

    val deployLocal = register("deployLocal") {
        dependsOn(jar)
        onlyIf { localPluginsDir.isDirectory }
        doLast {
            val builtJar = jar.get().archiveFile.get().asFile
            val existing = localPluginsDir.listFiles { file ->
                file.isFile && file.name.startsWith("VanillaReload") && file.name.endsWith(".jar")
            } ?: emptyArray()
            for (oldFile in existing) {
                oldFile.delete()
            }
            builtJar.copyTo(file("${localPluginsDir.absolutePath}/${builtJar.name}"), overwrite = true)
        }
    }

    build {
        finalizedBy(deployLocal)
    }
}
