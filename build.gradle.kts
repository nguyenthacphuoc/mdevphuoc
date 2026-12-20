plugins {
    java
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "vn.mydph.mdevphuoc"
version = project.findProperty("version") ?: "1.0.0"

repositories {
    mavenCentral()
    maven {
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
    maven {
        url = uri("https://jitpack.io")
    }
    maven {
        url = uri("https://repo.helpch.at/releases")
    }
    maven {
        url = uri("https://repo.glaremasters.me/repository/public/")
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("com.github.koca2000:NoteBlockAPI:75b19d0") {
        exclude(group = "org.spigotmc", module = "spigot-api")
    }
    compileOnly("com.github.placeholderapi:placeholderapi:2.11.6")
    implementation("com.google.code.gson:gson:2.11.0")
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
    options.encoding = "UTF-8"
}

tasks.shadowJar {
    archiveClassifier.set("")
    archiveFileName.set("mdevphuoc-${project.version}.jar")
    mergeServiceFiles()
    exclude(
        "META-INF/LICENSE",
        "META-INF/LICENSE.txt",
        "META-INF/LICENSE.md",
        "META-INF/NOTICE",
        "META-INF/NOTICE.txt",
        "META-INF/NOTICE.md"
    )
    manifest {
        attributes(
            "Implementation-Title" to "mdevphuoc",
            "Implementation-Version" to project.version,
            "Author" to "MYPHUOCvn"
        )
    }
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
