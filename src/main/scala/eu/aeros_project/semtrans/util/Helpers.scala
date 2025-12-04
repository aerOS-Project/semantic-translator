package eu.aeros_project.semtrans.util

// "Solution" taken from: https://github-wiki-see.page/m/scala/scala-xml/wiki/Safer-parser-defaults
// WARNING! This is NOT a real "solution" as it opens SemTrans for possible DoS-type attacks.
import javax.xml.parsers.{SAXParser, SAXParserFactory}
import scala.xml.Elem
import scala.xml.factory.XMLLoader

object DosProneXmlLoader extends XMLLoader[Elem] {
  override def parser: SAXParser = {
    val factory = SAXParserFactory.newInstance()
    factory.setFeature("http://xml.org/sax/features/external-general-entities", false)
    factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false)
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false)
    factory.newSAXParser()
  }
}

def md5Hash(text: String): String = {
  import java.security.MessageDigest
  val md5 = MessageDigest.getInstance("MD5")
  md5.digest(text.getBytes())
    .map(0xFF & _)
    .map {
      "%02x".format(_)
    }
    .foldLeft("") {
      _ + _
    }
}

