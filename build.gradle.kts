plugins {
    java
    id("org.pumpkinmc.plugin.java") version "0.2.0"
}

repositories {
    mavenCentral()
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(17)
}

pumpkin {
    apiVersion.set("0.2.0")
    pluginClass.set("servermenu.ServerMenuPlugin")
}
