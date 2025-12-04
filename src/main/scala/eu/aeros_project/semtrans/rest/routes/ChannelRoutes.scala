package eu.aeros_project.semtrans.rest.routes

import com.typesafe.scalalogging.LazyLogging
import eu.aeros_project.semtrans.channels.ChannelManager
import eu.aeros_project.semtrans.datamodel.*
import eu.aeros_project.semtrans.rest.{JsonSupport, XMLSupport}
import org.apache.pekko.actor.ActorSystem
import org.apache.pekko.http.scaladsl.marshallers.sprayjson.SprayJsonSupport.*
import org.apache.pekko.http.scaladsl.model.StatusCodes
import org.apache.pekko.http.scaladsl.server.Directives.*
import org.apache.pekko.http.scaladsl.server.Route
import org.apache.pekko.stream.Materializer

import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}


trait ChannelRoutes extends JsonSupport with XMLSupport with LazyLogging {

  private def uuid(): String = {
    java.util.UUID.randomUUID.toString
  }

  implicit val system: ActorSystem
  implicit val executionContext: ExecutionContext

  def channelRoutes: Route = {
    path("channels") {
      get {
        listChannels()
      } ~
        post {
          entity(as[ChannelConfig]) { conf =>
            createChannel(conf)
          }
        }
    } ~
      path("channels" / IntNumber) { id =>
        delete {
          deleteChannel(id)
        }
      }
  }

  private def createChannel(chanConf: ChannelConfig): Route = {

    //TODO: do we really need to impose the restriction below?
    if (ChannelManager.checkIfExists(chanConf.sink)) {
      complete(StatusCodes.BadRequest, ErrorResponse(
        s"Channel with output ID=“${chanConf.sink}” already exists."
      ))
    }

    // For KK-type channels, if not provided the Kafka consumer group for the channel gets initialized to a fresh UUID
    val conf = if (chanConf.chanType == "KK") {
      if (chanConf.optConsumerGroup.isEmpty) {
        chanConf.copy(optConsumerGroup = Some(uuid()))
      } else {
        chanConf
      }
    } else {
      chanConf.copy(optConsumerGroup = None)
    }

    val chanUUID = uuid()

    val saved: Future[Materializer] = ChannelManager.materializeChannel(chanUUID, conf, system)

    onComplete(saved) {
      case Success(done) =>
        val chan = ChannelManager.createChannel(done, conf, chanUUID)
        complete(
          StatusCodes.Created,
          ChannelCreationResponse(
            "Channel created successfully.",
            chan.toChannelInfo
          )
        )
      case Failure(exc) =>
        complete(
          StatusCodes.InternalServerError,
          ErrorResponse(s"Channel creation failed: ${exc.getMessage}")
        )
    }
  }

  private def deleteChannel(id: Int): Route = ChannelManager.channels.get(id) match {
    case Some((_, _)) =>
      val res = ChannelManager.deleteChannel(id)
      if (res) {
        complete(
          StatusCodes.NoContent,
          SuccessResponse(s"Channel $id successfully closed.")
        )
      } else {
        complete(
          StatusCodes.InternalServerError,
          ErrorResponse(s"Closing channel “$id” FAILED.")
        )
      }
    case None =>
      complete(
        StatusCodes.BadRequest,
        ErrorResponse(s"Channel with identifier “$id” not found, already deleted?")
      )
  }

  private def listChannels(): Route = {
    complete(
      StatusCodes.OK,
      for (p <- ChannelManager.channels.toList) yield {
        val tc = p._2._2
        ChannelInfo(
          p._1,
          tc.chanType,
          tc.source,
          tc.inpAlignmentName,
          tc.inpAlignmentVersion,
          tc.outAlignmentName,
          tc.outAlignmentVersion,
          tc.sink,
          tc.consumerGroup,
          tc.parallelism,
          tc.uuid,
          tc.descrId
        )
      }
    )
  }

}
