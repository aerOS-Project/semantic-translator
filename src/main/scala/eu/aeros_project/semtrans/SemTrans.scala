package eu.aeros_project.semtrans

import com.typesafe.scalalogging.LazyLogging
import eu.aeros_project.semtrans.alignments.AlignmentsManager
import eu.aeros_project.semtrans.channels.ChannelManager
import eu.aeros_project.semtrans.config.MainConfig
import eu.aeros_project.semtrans.datamodel.SemTransModel
import eu.aeros_project.semtrans.rest.RestApi
import org.apache.pekko.actor.{Actor, ActorSystem, Props}
import org.apache.pekko.http.scaladsl.Http
import org.apache.pekko.http.scaladsl.Http.ServerBinding
import org.apache.pekko.stream.Materializer

import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.ExecutionContextExecutor
import scala.util.{Failure, Success}

trait STActorSystem {
  implicit val system: ActorSystem = ActorSystem("system")
  implicit val materializer: Materializer = Materializer(system)
  implicit val executionContext: ExecutionContextExecutor = system.dispatcher
}
object SemTrans extends App with STActorSystem with RestApi with LazyLogging {

  if (!MainConfig.valid()) {
    logger.error("Shutting down SemTrans")
    system.terminate()
  } else {
    SemTransModel.createDbConnection onComplete {
      case Success(dbCtx) =>
        logger.info(s"Database connection successful: $dbCtx")
        ChannelManager.loadPredefChannels(system)
        AlignmentsManager.loadPredefAlignments()
        Http().newServerAt(interface = MainConfig.httpHost, port = MainConfig.httpPort).bind(api) onComplete {
          case Success(binding) =>
            logger.info(s"REST interface bound to http:/${binding.localAddress}")
            system.actorOf(Props(Reaper(SemTransModel.ctx, binding)), name = "reaper")
          case Failure(exc) =>
            logger.error(s"REST interface could not bind to ${MainConfig.httpHost}:${MainConfig.httpPort} -> ${exc.getMessage}")
            logger.error("Shutting down SemTrans")
            system.terminate()
        }
      case Failure(ex) =>
        logger.error(s"Configuration database connection failed: ${ex.getMessage}")
        logger.error("Shutting down SemTrans")
        system.terminate()
    }
  }

}


private object Reaper {
  case object AllDone
}
private class Reaper(ctx: SemTransModel.DbContext, binding: ServerBinding) extends Actor with LazyLogging {

  import Reaper.*

  def receive: Receive = {
    case AllDone =>
      Thread.sleep(5000L)
      logger.info(s"Shutting down SemTrans HTTP interface")
      binding
        .unbind()
        .onComplete {
          case Success(_) =>
            context.system.terminate() onComplete  {
              case Success(_) =>
                logger.info(s"SemTrans shutdown procedure completed successfully")
              case Failure(exc) =>
                logger.error(s"Problem while shutting down SemTrans: ${exc.getMessage}")
            }
          case Failure(exc) =>
            logger.error(s"Problem while shutting down SemTrans: ${exc.getMessage}")
        }
  }

}
