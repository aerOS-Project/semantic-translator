package eu.aeros_project.semtrans.rest.routes

import com.typesafe.scalalogging.LazyLogging
import eu.aeros_project.semtrans.Reaper.AllDone
import eu.aeros_project.semtrans.datamodel.*
import eu.aeros_project.semtrans.rest.{JsonSupport, XMLSupport}
import org.apache.pekko.actor.ActorSystem
import org.apache.pekko.http.scaladsl.marshallers.sprayjson.SprayJsonSupport.*
import org.apache.pekko.http.scaladsl.model.StatusCodes
import org.apache.pekko.http.scaladsl.server.Directives.*
import org.apache.pekko.http.scaladsl.server.Route
import org.apache.pekko.util.Timeout

import scala.concurrent.ExecutionContext
import scala.concurrent.duration.*

trait AdminRoutes extends JsonSupport with XMLSupport with LazyLogging {
  implicit val system: ActorSystem
  implicit val executionContext: ExecutionContext
  implicit val timeout: Timeout = Timeout(10.seconds)

  def adminRoutes: Route = {
    path("terminate") {
      for (reaper <- system.actorSelection("/user/reaper").resolveOne()) {
        reaper ! AllDone
      }
      logger.info("Initiating SemTrans shutdown procedure")
      complete(StatusCodes.OK, SuccessResponse("SemTrans is shutting down"))
    }
  }

}
