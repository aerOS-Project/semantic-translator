package eu.aeros_project.semtrans
package rest.routes

import com.typesafe.scalalogging.LazyLogging
import eu.aeros_project.semtrans.datamodel.{FullVersionResponse, InfoResponse, VersionResponse}
import eu.aeros_project.semtrans.rest.{JsonSupport, XMLSupport}
import org.apache.pekko.http.scaladsl.marshallers.sprayjson.SprayJsonSupport.*
import org.apache.pekko.http.scaladsl.model.StatusCodes
import org.apache.pekko.http.scaladsl.server.Directives.*
import org.apache.pekko.http.scaladsl.server.Route

trait InfoRoutes extends JsonSupport with XMLSupport with LazyLogging {

  def infoRoutes: Route = {
    path("version" ~ Slash.?) {
      get {
        getVersionRoute
      }
    } ~
    path("info" ~ Slash.?) {
      get {
        getInfoRoute
      }
    } ~
    path("health" ~ Slash.?) {
      get {
        getHealthRoute
      }
    }
  }

  private def getInfoRoute: Route = pathEndOrSingleSlash {
    complete(
      StatusCodes.OK,
      FullVersionResponse("SemTrans", BuildInfo.version)
    )
  }

  private def getVersionRoute: Route = pathEndOrSingleSlash {
    complete(
      StatusCodes.OK,
      VersionResponse(BuildInfo.version)
    )
  }

  private def getHealthRoute: Route = pathEndOrSingleSlash {
    complete(
      StatusCodes.OK,
      InfoResponse("healthStatus", "Still alive…")
    )
  }

}
