plugins {
    kotlin("jvm") version "2.3.0"
    java
}

group = "mikhail.shell"
version = "1.0.0"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.register<Jar>("con-client") {
    archiveFileName = "con-client.jar"
    manifest {
        attributes(
            "Main-Class" to "mikhail.shell.test.concurrency.ClientKt"
        )
    }
    from(sourceSets.main.get().output) {
        include("mikhail/shell/test/concurrency/**")
    }
    dependsOn(configurations.runtimeClasspath)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(
        {
            configurations.runtimeClasspath.get().filter { it.exists() }.map { zipTree(it) }
        }
    )
}

tasks.register<JavaExec>("con-server") {
    mainClass = "mikhail.shell.test.concurrency.Server"
    classpath = sourceSets.main.get().runtimeClasspath
    jvmArgs("--enable-preview")
    javaLauncher.set(
        javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    )
}

tasks.register<JavaExec>("dummy") {
    mainClass = "mikhail.shell.test.concurrency.Dummy"
    classpath = sourceSets.main.get().runtimeClasspath
    jvmArgs("--enable-preview")
    javaLauncher.set(
        javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    )
}

tasks.register<JavaExec>("heap-sort") {
    mainClass = "mikhail.shell.test.algo.HeapSort"
    classpath = sourceSets.main.get().runtimeClasspath
    jvmArgs("--enable-preview")
    javaLauncher.set(
        javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    )
}

tasks.register<JavaExec>("network-manager") {
    mainClass = "mikhail.shell.test.net.NetworkManager"
    classpath = sourceSets.main.get().runtimeClasspath
    jvmArgs("--enable-preview")
    javaLauncher.set(
        javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    )
}

tasks.register<JavaExec>("file-tester") {
    mainClass = "mikhail.shell.test.files.FilesStart"
    classpath = sourceSets.main.get().runtimeClasspath
    args = listOf("D:\\Downloads\\Star Wars Episode II - Attack of the Clones - Yoda VS Count Dooku - 4K ULTRA HD. (video-converter.com).mov")
    javaLauncher = javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("--enable-preview")
}

dependencies {
    implementation("org.apache.sshd:sshd-core:2.16.0")

    implementation("org.snmp4j:snmp4j:3.9.6")

    val jave = "3.5.0"
    implementation("ws.schild:jave-core:$jave")
    implementation("ws.schild:jave-nativebin-win64:$jave")
    implementation("ws.schild:jave-nativebin-linux64:$jave")

    implementation("org.apache.commons:commons-imaging:1.0.0-alpha6")

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(25)
}