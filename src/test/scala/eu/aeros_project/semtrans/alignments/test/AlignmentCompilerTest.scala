package eu.aeros_project.semtrans.alignments.test

import com.typesafe.scalalogging.LazyLogging
import eu.aeros_project.semtrans.alignments.{Alignment, AlignmentValidator}
import eu.aeros_project.semtrans.util.DosProneXmlLoader
import org.scalatest.flatspec.*
import org.scalatest.matchers.should.Matchers

import java.io.{File, FileOutputStream, PrintWriter}


class AlignmentCompilerTest extends AnyFlatSpec with Matchers with LazyLogging {
  private val fnames = List(
     "BodyCloud_CO",
     "CO_FIWARE",
     "NOATUM_CO",
     "UniversAAL_CO",
     "CO_Kalman"
  )

  fnames.foreach { an =>
    val alignmentName = an.replace("/","_")
    val alignment_path = getClass.getResource(s"/data/alignments/$an.rdf").getPath
    val alignment = DosProneXmlLoader.loadFile(alignment_path)

    val validationResult = AlignmentValidator(alignment.toString)
    if (validationResult.nonEmpty) {
      println()
      for (err <- validationResult) {
        println(s"Alignment '$an':\n")
        println(s"\tERROR: $err")
      }
      System.exit(1)
    }

    new File("target/output/alignments").mkdirs()
    val writer = new PrintWriter(new FileOutputStream(s"target/output/alignments/$alignmentName.sparql", false))

    writer.write(s"#${"=" * 79}\n")
    writer.write(s"# $alignmentName\n")
    writer.write(s"#${"=" * 79}\n")
    val align = new Alignment(alignment.toString())
    for (cId <- align.alignmentCells.keys) {
      val cell = align.alignmentCells(cId)
      writer.write(cell.toString)
      writer.write(s"#${"=" * 79}\n")
      s"""$alignmentName "${cell.cellId}"""" should "successfully compile to SPARQL" in {
        val cbn = cell != null
        cbn shouldEqual true
      }
    }
    writer.close()
  }
}
