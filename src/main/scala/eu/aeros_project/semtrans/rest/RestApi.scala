package eu.aeros_project.semtrans.rest

import eu.aeros_project.semtrans.rest.routes.*
import org.apache.pekko.http.cors.scaladsl.CorsDirectives.*
import org.apache.pekko.http.cors.scaladsl.settings.CorsSettings
import org.apache.pekko.http.javadsl.model.HttpMethods.*
import org.apache.pekko.http.scaladsl.server.*
import org.apache.pekko.http.scaladsl.server.Directives.*

import scala.jdk.CollectionConverters.*
import eu.aeros_project.semtrans.STActorSystem

trait RestApi extends ApiExportRoutes
  with AlignmentRoutes
  with ChannelRoutes
  with InfoRoutes
  with LogRoutes
  with AdminRoutes
  with JsonSupport
  with XMLSupport { this: STActorSystem =>

  private val corsSettings = CorsSettings
    .default
    .withAllowCredentials(true)
    .withAllowedMethods(Seq(GET, POST, DELETE, PUT, HEAD, OPTIONS).asJava)

  val api: Route =
    cors(corsSettings) {
      pathPrefix("v1") {
        concat(
          pathPrefix("api-export") {
            apiExportRoutes
          },
          channelRoutes,
          alignmentRoutes,
          infoRoutes,
          loggingRoutes,
          adminRoutes
        )
      } ~
        infoRoutes ~
        loggingRoutes ~
        adminRoutes
    }
}
