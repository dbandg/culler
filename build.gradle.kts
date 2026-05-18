// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.4.0-RC" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

// Diagnostic: log when any configuration is resolved to find who triggers resolution
gradle.projectsEvaluated {
    // instrument root project configurations
    project.configurations.configureEach {
        val cfg = this
        try {
            cfg.incoming.beforeResolve {
                println("[DIAG] Configuration resolved: ${cfg.name} (project=${project.path})")
                java.lang.Exception().printStackTrace(System.out)
            }
        } catch (_: Throwable) {
            // ignore
        }
    }

    // instrument subproject configurations
    subprojects {
        configurations.configureEach {
            val cfg = this
            try {
                cfg.incoming.beforeResolve {
                    println("[DIAG] Configuration resolved: ${cfg.name} (project=${project.path})")
                    java.lang.Exception().printStackTrace(System.out)
                }
            } catch (_: Throwable) {
                // ignore
            }
        }
    }
}