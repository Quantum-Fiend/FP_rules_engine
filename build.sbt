val scala3Version = "3.3.1"

lazy val commonSettings = Seq(
  version := "0.1.0-SNAPSHOT",
  scalaVersion := scala3Version,
  scalacOptions ++= Seq(
    "-Ykind-projector:underscores",
    "-source", "future"
  ),
  libraryDependencies ++= Seq(
    "org.typelevel" %% "cats-core" % "2.10.0",
    "org.typelevel" %% "cats-effect" % "3.5.2",
    "org.scalameta" %% "munit" % "0.7.29" % Test,
    "org.typelevel" %% "munit-cats-effect-3" % "1.0.7" % Test
  )
)

lazy val root = (project in file("."))
  .settings(
    name := "purefp-rules-engine"
  )
  .aggregate(domain, core, infrastructure, app)

lazy val domain = (project in file("modules/domain"))
  .settings(
    name := "purefp-rules-engine-domain",
    commonSettings
  )

lazy val core = (project in file("modules/core"))
  .settings(
    name := "purefp-rules-engine-core",
    commonSettings,
    libraryDependencies ++= Seq(
       "io.circe" %% "circe-core" % "0.14.6",
       "io.circe" %% "circe-generic" % "0.14.6",
       "io.circe" %% "circe-parser" % "0.14.6"
    )
  )
  .dependsOn(domain)

lazy val infrastructure = (project in file("modules/infrastructure"))
  .settings(
    name := "purefp-rules-engine-infrastructure",
    commonSettings,
    libraryDependencies ++= Seq(
      "org.tpolecat" %% "doobie-core" % "1.0.0-RC4",
      "org.tpolecat" %% "doobie-postgres" % "1.0.0-RC4",
      "org.tpolecat" %% "doobie-hikari" % "1.0.0-RC4",
      "org.http4s" %% "http4s-ember-server" % "0.23.23",
      "org.http4s" %% "http4s-ember-client" % "0.23.23",
      "org.http4s" %% "http4s-circe" % "0.23.23",
      "org.http4s" %% "http4s-dsl" % "0.23.23",
      "ch.qos.logback" % "logback-classic" % "1.4.11",
      "org.typelevel" %% "log4cats-slf4j"   % "2.6.0"
    )
  )
  .dependsOn(core)

lazy val app = (project in file("modules/app"))
  .settings(
    name := "purefp-rules-engine-app",
    commonSettings
  )
  .dependsOn(infrastructure)
