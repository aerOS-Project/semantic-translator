package eu.aeros_project.semtrans.config

import com.typesafe.config.{Config, ConfigFactory}
import com.typesafe.scalalogging.LazyLogging

import scala.jdk.CollectionConverters.*
import scala.util.{Failure, Success, Try}

object MainConfig extends LazyLogging {
  private val config: Config = ConfigFactory.load()

  // Supported SemTrans broker types
  private val channelTypesTry: Try[Set[String]] =
    Try(config.getStringList("semtrans.supported-channel-types").asScala.toSet)
  // SemTrans REST interface configuratopn
  private val httpHostTry: Try[String] = Try(config.getString("semtrans.http.host"))
  private val httpPortTry: Try[Int] = Try(config.getInt("semtrans.http.port"))
  // MQTT broker(s) configuration
  private val mqttMessageSizeLimitInKBTry: Try[Int] = Try(config.getInt("semtrans.mqtt.messageSizeLimitInKB"))
  private val mqttSrcHostTry: Try[String] = Try(config.getString("semtrans.mqtt.source.host"))
  private val mqttSrcPortTry: Try[Int] = Try(config.getInt("semtrans.mqtt.source.port"))
  private val mqttTrgHostTry: Try[String] = Try(config.getString("semtrans.mqtt.target.host"))
  private val mqttTrgPortTry: Try[Int] = Try(config.getInt("semtrans.mqtt.target.port"))
  // Kafka configuration
  private val kafkaHostTry: Try[String] = Try(config.getString("semtrans.kafka.host"))
  private val kafkaPortTry: Try[Int] = Try(config.getInt("semtrans.kafka.port"))

  private def verifyHostPortData(hostTry: Try[String], portTry: Try[Int], msg: String): Boolean = {
    val spec = hostTry.isSuccess && portTry.isSuccess
    if (!spec) {
      logger.error(s"HOST/PORT data $msg not specified.")
    }
    spec
  }

  logger.info(s"mqttSrcHostTry = $mqttSrcHostTry; mqttSrcPortTry = $mqttSrcPortTry;")
  logger.info(s"mqttTrgHostTry = $mqttTrgHostTry; mqttTrgPortTry = $mqttTrgPortTry")

  def valid(): Boolean = {
    val typesAndBrokerHostsDataOk = channelTypesTry match {
      case Success(types) =>
        if types.nonEmpty then {
          logger.info(s"Allowed channel types: $types")
          val tests = for {
            chT <- types.toList
          } yield chT match {
            case "MM" =>
              verifyHostPortData(mqttSrcHostTry, mqttSrcPortTry, "for the MQTT source broker") &&
                verifyHostPortData(mqttTrgHostTry, mqttTrgPortTry, "for the MQTT target broker")
            case "KK" =>
              verifyHostPortData(kafkaHostTry, kafkaPortTry, "KK")
            case _ =>
              logger.error(s"Unhandled broker type “$chT” specified.")
              false
          }
          tests.forall(identity)
        } else {
          logger.error(s"The set of allowed channel types cannot be empty.")
          false
        }
      case Failure(exc) =>
        logger.error(s"Allowed channel types not specified in the configuration: ${exc.getMessage}")
        false
    }
    typesAndBrokerHostsDataOk &&
      verifyHostPortData(httpHostTry, httpPortTry, "for the SemTrans REST service")
  }

  lazy val channelTypes: Set[String] = channelTypesTry.getOrElse(Set.empty)
  lazy val httpHost: String = httpHostTry.getOrElse("")
  lazy val httpPort: Int = httpPortTry.getOrElse(-1)
  lazy val mqttSrcHost: String = mqttSrcHostTry.getOrElse("")
  lazy val mqttSrcPort: Int = mqttSrcPortTry.getOrElse(-1)
  lazy val mqttTrgHost: String = mqttTrgHostTry.getOrElse("")
  lazy val mqttTrgPort: Int = mqttTrgPortTry.getOrElse(-1)
  lazy val kafkaHost: String = kafkaHostTry.getOrElse("")
  lazy val kafkaPort: Int = kafkaPortTry.getOrElse(-1)
  lazy val mqttMessageSizeLimitInKB: Int = mqttMessageSizeLimitInKBTry.getOrElse(256)

}
