Global / onChangedBuildSource := ReloadOnSourceChanges
Global / excludeLintKeys += buildInfoKeys
Global / excludeLintKeys += buildInfoObject
Global / excludeLintKeys += buildInfoPackage

lazy val commonSettings = Seq(
  scalaVersion := "3.3.7",
  name := "semantic-translator",
  version := "2.1.0",
  scalacOptions := Seq(
    "-unchecked",
    "-deprecation",
    "-feature",
    "-encoding",
    "utf8"
  ),
  fork := true,
  reStart / javaOptions += "-Dfile.encoding=utf8",
  javaOptions += "-Dconfig.resource=nossl.conf",
  libraryDependencies ++= {

    lazy val CommonsIoVersion = "2.21.0"
    lazy val Dom4jVersion = "2.2.0"
    lazy val JacksonDataformatsTextVersion = "2.20.1"
    lazy val JaxenVersion = "2.0.0"
    lazy val JenaVersion = "4.10.0"
    lazy val JsonLdJavaVersion = "0.13.6"
    lazy val KafkaClientsVersion = "3.9.1"
    lazy val Log4sVersion = "1.10.0"
    lazy val LogbackClassicVersion = "1.5.21"
    lazy val MqttWrapVersion = "4.0.0"
    lazy val PekkoVersion = "1.3.0"
    lazy val PekkoHttpVersion = "1.3.0"
    lazy val PekkoHttpMetricsVersion = "1.1.0"
    lazy val PekkoConnectorsKafkaVersion = "1.1.0"
    lazy val PekkoConnectorsMqttStreamingVersion = "1.1.0"
    lazy val QuillJdbcVersion = "4.8.6"
    lazy val ScalaConfigVersion = "1.4.5"
    lazy val ScalaTestVersion = "3.2.19"
    lazy val ScalaXmlVersion = "2.4.0"
    lazy val ScallopVersion = "5.2.0"
    lazy val ShaclVersion = "1.4.4"
    lazy val SprayJsonVersion = "1.3.6"
    lazy val SqliteJdbcVersion = "3.51.1.0"

    Seq(
      "org.rogach" %% "scallop" % ScallopVersion,
      "commons-io" % "commons-io" % CommonsIoVersion,
      "com.github.jsonld-java" % "jsonld-java" % JsonLdJavaVersion,
      "com.typesafe" % "config" % ScalaConfigVersion,
      "io.getquill" %% "quill-jdbc" % QuillJdbcVersion,
      "org.xerial" % "sqlite-jdbc" % SqliteJdbcVersion,
      "org.apache.kafka" % "kafka-clients" % KafkaClientsVersion,
      "org.apache.jena" % "jena-base" % JenaVersion,
      "org.apache.jena" % "jena-core" % JenaVersion,
      "org.apache.jena" % "jena-arq" % JenaVersion,
      "org.topbraid" % "shacl" % ShaclVersion,
      "org.dom4j" % "dom4j" % Dom4jVersion,
      "jaxen" % "jaxen" % JaxenVersion,
      "org.scalatest" %% "scalatest" % ScalaTestVersion % "test",
      "org.scala-lang.modules" %% "scala-xml" % ScalaXmlVersion,
      "com.fasterxml.jackson.dataformat" % "jackson-dataformat-yaml" % JacksonDataformatsTextVersion,
      "ch.qos.logback" % "logback-classic" % LogbackClassicVersion,
      "org.log4s" %% "log4s" % Log4sVersion,
      "io.spray" %% "spray-json" % SprayJsonVersion,
      "org.apache.pekko" %% "pekko-slf4j" % PekkoVersion,
      "org.apache.pekko" %% "pekko-actor" % PekkoVersion,
      "org.apache.pekko" %% "pekko-stream" % PekkoVersion,
      "org.apache.pekko" %% "pekko-actor-typed" % PekkoVersion,
      "org.apache.pekko" %% "pekko-stream-typed" % PekkoVersion,
      "org.apache.pekko" %% "pekko-connectors-mqtt-streaming" % PekkoConnectorsMqttStreamingVersion,
      "io.github.assist-iot-sripas" %% "scala-mqtt-wrapper-pekko" % MqttWrapVersion,
      "org.apache.pekko" %% "pekko-connectors-kafka" % PekkoConnectorsKafkaVersion,
      "org.apache.pekko" %% "pekko-http" % PekkoHttpVersion,
      "org.apache.pekko" %% "pekko-http-core" % PekkoHttpVersion,
      "org.apache.pekko" %% "pekko-http-spray-json" % PekkoHttpVersion,
      "org.apache.pekko" %% "pekko-http-cors" % PekkoHttpVersion,
      "fr.davit" %% "pekko-http-metrics-prometheus" % PekkoHttpMetricsVersion
    )

  },
  assembly / assemblyJarName := "sem-trans-assembly.jar",
)

lazy val assemblySettings = sbtassembly.AssemblyPlugin.assemblySettings ++ Seq(
  assembly / assemblyMergeStrategy := {
    case PathList("version.conf") => MergeStrategy.concat
    case PathList("reference.conf") => MergeStrategy.concat
    case PathList("logback-test.xml") => MergeStrategy.discard
    case PathList("org", "apache", "commons", "logging", _*) => MergeStrategy.first
    case PathList("org", "scala-lang", "modules", "scala-xml", _*) => MergeStrategy.first
    case PathList("org", "apache", "commons", "codec", _*) => MergeStrategy.first
    case PathList("org", "apache", "http", _*) => MergeStrategy.first
    case PathList("mozilla", "public-suffix-list.txt") => MergeStrategy.first
    case PathList("io", "getquill", _*) => MergeStrategy.first
    case PathList("javax", "xml", _*) => MergeStrategy.first
    // case PathList("application.conf") => MergeStrategy.discard
    // The above would be an error, since rename below is executed before any other MergeStrategy
    case PathList("application-docker.conf") =>
      CustomMergeStrategy.rename(_ => "application.conf")
    case x if x.endsWith("module-info.class") => MergeStrategy.discard
    case x if x.endsWith("struct.proto") => MergeStrategy.last
    case x if x.endsWith("descriptor.proto") => MergeStrategy.last
    case x if x.endsWith("any.proto") => MergeStrategy.last
    case x if x.endsWith("empty.proto") => MergeStrategy.last
    case x if x.endsWith("version.conf") => MergeStrategy.last
    case x => MergeStrategy.defaultMergeStrategy(x)
  },
  assembly / mainClass := Some("eu.aeros_project.semtrans.SemTrans"),
  assembly / test := {}
)

lazy val dockerSettings = Seq(
  docker / dockerfile := {
    val artifact: File = assembly.value
    val artifactTargetPath = s"/semtrans/${artifact.name}"
    new Dockerfile {
      from("eclipse-temurin:21-jre-alpine")
      label("org.opencontainers.image.authors","Wiesiek Pawlowski <wieslaw.pawlowski@ibspan.waw.pl>")
      add(artifact, artifactTargetPath)
      run("mkdir", "-p", "/data")
      copy(baseDirectory(_ / "data" / "semtrans.sqlite" ).value,"/data/semtrans.sqlite")
      volume("/data")
      expose(8080)
      entryPoint("java", "-Dconfig.resource=nossl.conf", "-jar", artifactTargetPath)
    }
  },
  docker / imageNames := Seq(
    ImageName(s"docker.io/aeros-project/semantic_translator:${version.value}")
  ),
  docker / buildOptions := BuildOptions(cache = false)
)

lazy val buildInfoSettings = Seq(
  buildInfoKeys := Seq[BuildInfoKey](name, version, scalaVersion, sbtVersion),
  buildInfoPackage := "eu.aeros_project.semtrans",
  buildInfoObject := "BuildInfo"
//  buildInfoUsePackageAsPath := true
)

lazy val aggregatedSettings = commonSettings ++ assemblySettings ++ dockerSettings ++ buildInfoSettings
//noinspection scala2InSource3
lazy val semtrans_core = project
  .in(file("."))
  .enablePlugins(BuildInfoPlugin, DockerPlugin)
  .settings(aggregatedSettings: _*)

import sbtlicensereport.license.{LicenseInfo, DepModuleInfo}

licenseOverrides := {
  case DepModuleInfo("org.apache.commons", "commons-lang3", _) =>
    LicenseInfo(LicenseCategory.Apache, "The Apache Software License, Version 2.0", "https://opensource.org/licenses/Apache-2.0")
  case DepModuleInfo("ch.qos.logback", _, _) =>
    LicenseInfo(LicenseCategory.EPL, "Eclipse Public License 1.0", "https://opensource.org/licenses/EPL-1.0")
  case DepModuleInfo("com.typesafe.slick", _, _) =>
    LicenseInfo(LicenseCategory.BSD, "BSD 2-clause", "https://opensource.org/licenses/BSD-2-Clause")

}

licenseSelection := Seq(LicenseCategory.Apache, LicenseCategory.BSD, LicenseCategory.MIT, LicenseCategory.EPL)

//----------------------------------
// sbt-updates plugin configuration
//----------------------------------
// stop suggesting prehistoric version of the commons-io library as the newest
dependencyUpdatesFilter -=
  moduleFilter(
    organization = "commons-io",
    name = "commons-io",
    revision = "20030203.000550"
  )

