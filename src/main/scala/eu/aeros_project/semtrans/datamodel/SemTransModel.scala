package eu.aeros_project.semtrans.datamodel

import io.getquill.*

import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration.DurationInt
import scala.concurrent.{Await, Future}

object SemTransModel {
  type DbContext =  SqliteJdbcContext[CamelCase.type]
  lazy val ctx: DbContext = new SqliteJdbcContext(CamelCase,"semtrans.db-sqlite")

  def createDbConnection: Future[DbContext] = {
    val result = Future { ctx }
    Await.ready(result, 10.seconds)
  }
}
