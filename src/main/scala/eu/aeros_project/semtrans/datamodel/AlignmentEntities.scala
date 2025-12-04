package eu.aeros_project.semtrans.datamodel

import java.time.Instant

final case class AlignmentConfig(
  name: String,
  sourceOntologyURI: String,
  targetOntologyURI: String,
  version: String,
  creator: String,
  description: String,
  xmlSource: String
) {
  def alignmentID: AlignmentID = AlignmentID(name, version)
}

final case class AlignmentData(
  id: Int,
  date: Instant,
  name: String,
  sourceOntologyURI: String,
  targetOntologyURI: String,
  version: String,
  creator: String,
  description: String,
  xmlSource: String
) {
  def alignmentID: AlignmentID = AlignmentID(name, version)
}

final case class AlignmentInfo(
  id: Int,
  date: Instant,
  name: String,
  sourceOntologyURI: String,
  targetOntologyURI: String,
  version: String,
  creator: String,
  description: String,
  descId: String
)
