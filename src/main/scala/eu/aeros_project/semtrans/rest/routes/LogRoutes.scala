package eu.aeros_project.semtrans.rest.routes

import ch.qos.logback.classic.LoggerContext
import com.typesafe.scalalogging.LazyLogging
import eu.aeros_project.semtrans.datamodel.*
import eu.aeros_project.semtrans.rest.{JsonSupport, XMLSupport}
import org.apache.pekko.http.scaladsl.marshallers.sprayjson.SprayJsonSupport.*
import org.apache.pekko.http.scaladsl.model.StatusCodes
import org.apache.pekko.http.scaladsl.server.Directives.*
import org.apache.pekko.http.scaladsl.server.Route
import org.slf4j.LoggerFactory

trait LogRoutes extends JsonSupport with XMLSupport with LazyLogging {

  def loggingRoutes: Route = {
    path("logging" / Segment) { level =>
      post {
        setLoggingLevel(level)
      }
    } ~
      path("logging") {
        get {
          getLoggingLevel
        }
      }
  }

  private def getLoggingLevel: Route = pathEndOrSingleSlash {
    val loggerContext = LoggerFactory.getILoggerFactory.asInstanceOf[LoggerContext]
    val level = loggerContext.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME).getEffectiveLevel
    complete(StatusCodes.OK, LoggingResponse(
      "SemTrans root logging level retrieved",
      s"$level"
    ))
  }

  private def setLoggingLevel(level: String): Route = {
    import ch.qos.logback.classic.{Level, LoggerContext}
    import org.slf4j.LoggerFactory
    val loggerContext = LoggerFactory.getILoggerFactory.asInstanceOf[LoggerContext]
    val newLevel = level.toLowerCase match {
      case "all" | "trace" => Level.TRACE // Level.ALL has been deprecated
      case "debug" => Level.DEBUG
      case "info" => Level.INFO
      case "warn" => Level.WARN
      case "error" => Level.ERROR
      case _ => Level.OFF
    }
    val rootLogger = loggerContext.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME)
    rootLogger.setLevel(newLevel)
    complete(StatusCodes.OK, LoggingResponse(
      "SemTrans root logging level set",
      s"${rootLogger.getEffectiveLevel}"
    ))
  }

}
