import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

fun configureWebTargets(kotlin: KotlinMultiplatformExtension) {
    kotlin.js {
        browser()
        binaries.executable()
    }

    kotlin.wasmJs {
        browser()
        binaries.executable()
    }
}

// В check входят только jvmTest, detekt и lint. Остальные тестовые задачи исключаются
// из зависимостей вместе с их компиляцией и линковкой (disabled-задача их зависимости
// всё равно запускает). iOS-тесты вручную — ./gradlew :module:iosSimulatorArm64Test.
// allTests исключается тоже: его отчёт агрегирует результаты остальных тестовых задач.
fun excludeTestsFromCheck(project: Project, vararg testTasks: String) {
    project.gradle.projectsEvaluated {
        project.tasks.named("check") {
            setDependsOn(
                dependsOn.filterNot { dependency ->
                    val name = when (dependency) {
                        is Task -> dependency.name
                        is Provider<*> -> (dependency.orNull as? Task)?.name
                        is String -> dependency
                        else -> null
                    }
                    name != null && name in testTasks
                },
            )
        }
    }
}
