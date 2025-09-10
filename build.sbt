val smithy4sVersion = "0.18.42"
val http4sVersion = "0.23.27"

val root = project
  .in(file("."))
  .settings(
    name := "MySmithy",
    scalaVersion := "3.4.2",
    libraryDependencies ++= Seq(
      "org.http4s" %% "http4s-ember-client" % http4sVersion,
      "org.http4s" %% "http4s-ember-server" % http4sVersion,
      "org.http4s" %% "http4s-dsl" % http4sVersion,
      "ch.qos.logback" % "logback-classic" % "1.4.14",
      "com.disneystreaming.smithy4s" %% "smithy4s-core" % smithy4sVersion,
      "com.disneystreaming.smithy4s" %% "smithy4s-http4s" % smithy4sVersion,
      "com.disneystreaming.smithy4s" %% "smithy4s-http4s-swagger" % smithy4sVersion,
      "com.disneystreaming.alloy" % "alloy-core" % "0.1.14" % Provided
    ),
    fork := true,
    scalacOptions += "-Wunused:imports",
  )
  .enablePlugins(Smithy4sCodegenPlugin)