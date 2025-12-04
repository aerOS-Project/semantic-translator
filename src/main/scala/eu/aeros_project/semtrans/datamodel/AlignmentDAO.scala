package eu.aeros_project.semtrans.datamodel

import eu.aeros_project.semtrans.util.md5Hash
import io.getquill.*

case class AlignmentID(name: String, version: String) {
  def toIndex: String = {
    md5Hash(s"${md5Hash(name)}:${md5Hash(version)}")
  }
}
object AlignmentID {
  val identityAlignmentID: AlignmentID = AlignmentID("","")
}
//noinspection DuplicatedCode
object AlignmentDAO {
  import SemTransModel.ctx.*

  def findAlignmentById(id: AlignmentID) : Option[AlignmentData] = {
    inline def q = quote {
      query[AlignmentData]
        .filter{ algn => {algn.name == lift(id).name && algn.version == lift(id).version} }
    }
    run(q).headOption
  }

  def deleteAlignmentById(id: AlignmentID) : Boolean = {
    inline def q = quote {
      query[AlignmentData]
        .filter{ algn => {algn.name == lift(id).name && algn.version == lift(id).version} }
        .delete
    }
    run(q) match {
      case n if n > 0 => true
      case _ => false
    }
  }

  def addAlignment(alignData: AlignmentData): AlignmentData = {
    inline def q = quote {
      query[AlignmentData].insertValue(lift(alignData)).returningGenerated(_.id)
    }
    alignData.copy(id = run(q))
  }

  def getAlignments: Seq[AlignmentData] = {
    inline def q = quote {
      query[AlignmentData]
    }
    run(q)
  }

}
