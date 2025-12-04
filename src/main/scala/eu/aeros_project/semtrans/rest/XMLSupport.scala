package eu.aeros_project.semtrans.rest

import eu.aeros_project.semtrans.config.Prefixes
import eu.aeros_project.semtrans.datamodel.{AlignmentConfig, AlignmentData}
import eu.aeros_project.semtrans.util.DosProneXmlLoader
import org.apache.pekko.http.scaladsl.marshalling.*
import org.apache.pekko.http.scaladsl.model.*
import org.apache.pekko.http.scaladsl.unmarshalling.Unmarshaller

trait XMLSupport {

  implicit val um: Unmarshaller[HttpEntity, AlignmentConfig] = {
    Unmarshaller.byteStringUnmarshaller.forContentTypes(MediaTypes.`application/xml`).mapWithCharset { (data, charset) =>
      val input =
        if (charset == HttpCharsets.`UTF-8`) {
          data.utf8String
        } else {
          data.decodeString(charset.nioCharset.name)
        }
      val xml = DosProneXmlLoader.loadString(input)

      AlignmentConfig((xml \ "Alignment" \ "title").filter(_.namespace == Prefixes("dc")).text,
        (xml \ "Alignment" \ "onto1" \ "Ontology" \ ("@{" + Prefixes("rdf") + "}about")).text,
        (xml \ "Alignment" \ "onto2" \ "Ontology" \ ("@{" + Prefixes("rdf") + "}about")).text,
        (xml \ "Alignment" \ "version").filter(_.namespace == Prefixes("exmo")).text,
        (xml \ "Alignment" \ "creator").filter(_.namespace == Prefixes("dc")).text,
        (xml \ "Alignment" \ "description").filter(_.namespace == Prefixes("dc")).text, input
      )
    }
  }

  //  private val `xml` =  MediaType.applicationWithFixedCharset("xml", HttpCharsets.`UTF-8`)
  private val xml = MediaTypes.`application/xml`.withCharset(HttpCharsets.`UTF-8`)

  implicit def alignmentMarshaller: ToEntityMarshaller[AlignmentData] = Marshaller.oneOf(
    Marshaller.withFixedContentType(xml) { (align:AlignmentData) =>
      HttpEntity(xml, align.xmlSource)
    })

}
