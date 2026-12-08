import Dependencies.*

ThisBuild / scalaVersion := "3.9.0"
ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalacOptions := Seq(
  "-encoding",
  "UTF-8",
  "-no-indent",
  "-deprecation",
  "-feature",
  "-unchecked",
  // "-Werror",
  // "-Wunused:all",
  "-Wvalue-discard",
  "-Wnonunit-statement",
  "-language:strictEquality",
  "-Xcheck-macros",
  "-Xmax-inlines:64"
)

Global / onChangedBuildSource := ReloadOnSourceChanges

val generatedScalacOptions = Seq(
  "-encoding",
  "UTF-8",
  "-java-output-version:17",
  "-Xmax-inlines:64"
)

val commonSettings = Seq(
  // Generated code is not held to our lint flags: it uses indentation syntax
  // (trips -no-indent) and is full of unused/discarded values. Resetting to
  // empty rather than subtracting individual flags means this can't drift out
  // of sync with the ThisBuild list above.
  scalacOptions := generatedScalacOptions,
  openApiModelNamePrefix := "",
  openApiModelNameSuffix := "",
  openApiGenerateMetadata := SettingDisabled,
  // Module-local config.json, shared with the openapi-generator CLI so the two
  // stay in sync. It owns the spec path, package layout, and -- importantly --
  // globalProperties.supportingFiles.
  openApiConfigFile := (baseDirectory.value / "config.json").getPath,
  // Single shared ignore file at modules/, one level above each module dir
  openApiIgnoreFileOverride := (baseDirectory.value.getParentFile / ".openapi-generator-ignore").getPath,
  openApiOutputDir := (baseDirectory.value / "src/main/scala").getAbsolutePath,
  openApiGenerateModelTests := SettingDisabled,
  openApiGenerateApiTests := SettingDisabled,
  // Fail fast on bad specs -- the hcloud spec passes the validator
  openApiValidateSpec := Some(true),
  // openApiGenerate only returns the files it rewrote this run (unchanged files
  // are skipped), so list the whole output dir instead.
  generate := Def.uncached {
    val _ = openApiGenerate.value
    (file(openApiOutputDir.value) ** "*.scala").get()
  },

  // The generated sources are checked in and compiled as ordinary sources: compiling
  // (or an IDE build import) never regenerates them. Regenerate on purpose with
  // `sbt hcloud-codegen/generate` or the openapi-generator CLI with config.json.
  Compile / unmanagedSourceDirectories := Seq(baseDirectory.value / "src/main/scala"),
  libraryDependencies ++= Seq(http.sttp.jsoniter, json.jsoniter.circe) ++ json.jsoniter.core
)

/** Defines a codegen module `<id>-codegen` generating into `modules/<id>-codegen`. The spec path and package layout
  * come from that module's config.json.
  */
def codegenModule(id: String): Project =
  Project(s"$id-codegen", file(s"modules/$id-codegen"))
    .enablePlugins(OpenApiGeneratorPlugin)
    .settings(commonSettings *)
    .settings(name := s"$id-codegen")

lazy val hcloud = codegenModule("hcloud")

lazy val modules: Seq[Project] = Seq(hcloud)

lazy val root = (project in file("."))
  .settings(
    semanticdbEnabled := true,
    name := "hetzner-cloud",
    libraryDependencies ++= Seq(
      http.sttp.core,
      http.sttp.jsoniter,
      http.sttp.backends.http4s,
      core.fs2,
      domain.chimney,
      core.catsEffect,
      Dependencies.config.pureconfig.core,
      Dependencies.config.pureconfig.generic,
      logging.slf4j,
      logging.logback,
      logging.scribe.core,
      logging.scribe.slf4j,
      logging.scribe.cats,
      json.jsoniter.circe,
      Dependencies.testing.munit,
      Dependencies.testing.munitCatsEffect
    ) ++ http.http4s.core ++ json.jsoniter.core,
    buildInfoKeys := Seq[BuildInfoKey](name, version, scalaVersion, sbtVersion),
    buildInfoPackage := "hcloud.generated",
    buildInfoObject := "HCloudBuildInfo"
  )
  .enablePlugins(BuildInfoPlugin)
  .dependsOn(modules.map(_ % "compile->compile") *)
  .aggregate(modules.map(m => LocalProject(m.id)) *)

lazy val populateTestDB =
  taskKey[Unit]("Run PopulateTestDatabase main class from the test folder")

populateTestDB := Def.uncached {
  val log = streams.value.log
  (Test / runMain).toTask(s"utils.PopulateTestDatabase").value
}
