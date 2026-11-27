import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    // trip.json and recents.json (Phase 3, DATA-03, DATA-04).
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}

// The sharp globe's relief texture (D48): tools/build_basemap.py's codes.png through TerrainSlopes into relief.png.
// `./gradlew :core:sharpRelief` (paths default to tools/input/sharp/); TextureConverter then compresses it.
tasks.register<JavaExec>("sharpRelief") {
    group = "globehop"
    description = "Writes the sharp globe's relief.png from codes.png (D48)."
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.uaybalam.globehop.core.tools.SharpReliefKt")
    maxHeapSize = "3g"
    val dir = rootProject.file("tools/input/sharp")
    args(File(dir, "codes.png").absolutePath, File(dir, "relief.png").absolutePath)
}

tasks.test {
    // The airport tests read the bundled asset (Phase 2 task 2); declaring it as an input reruns them when it changes.
    val dataDir = rootProject.file("app/src/main/assets/data")
    inputs.dir(dataDir)
    systemProperty("dataDir", dataDir.absolutePath)
    // BasemapManifestTest reads the bundled tiles' manifest (Phase 5).
    val basemapDir = rootProject.file("app/src/main/assets/basemap")
    inputs.dir(basemapDir)
    systemProperty("basemapDir", basemapDir.absolutePath)
    // OceanBundleTest checks the globe's material graph against the packed bundle and the inputs Kotlin sets (D47).
    val materialGraph = rootProject.file("tools/globe_materials/GlobeSurface.usda")
    inputs.file(materialGraph)
    systemProperty("materialGraph", materialGraph.absolutePath)
    val materialBundle = rootProject.file("app/src/main/assets/globe_materials.bundle")
    inputs.file(materialBundle)
    systemProperty("materialBundle", materialBundle.absolutePath)
    // QuotaCodecTest reads the gate's contract, the same files its own tests check its answers against (D53).
    val gateContract = rootProject.file("server/chupi-gate/contract")
    inputs.dir(gateContract)
    systemProperty("gateContract", gateContract.absolutePath)
}
