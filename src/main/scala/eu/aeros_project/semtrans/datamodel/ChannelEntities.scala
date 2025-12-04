package eu.aeros_project.semtrans.datamodel

import eu.aeros_project.semtrans.channels.ChannelType

final case class ChannelConfig(
  chanType: ChannelType,
  source: String,
  inpAlignmentName: String,
  inpAlignmentVersion: String,
  outAlignmentName: String,
  outAlignmentVersion: String,
  sink: String,
  optConsumerGroup: Option[String] = None,
  optParallelism: Option[Int] = None
) {
  def inpAlignmentId: AlignmentID = AlignmentID(inpAlignmentName, inpAlignmentVersion)
  def outAlignmentId: AlignmentID = AlignmentID(outAlignmentName, outAlignmentVersion)
}

final case class Channel( // ChannelData
  id: Int,
  chanType: ChannelType,
  source: String,
  inpAlignmentName: String,
  inpAlignmentVersion: String,
  outAlignmentName: String,
  outAlignmentVersion: String,
  sink: String,
  consumerGroup: String,
  parallelism: Int,
  uuid: String
)

implicit class Channel2ChannelInfo(cc: Channel) {
  def descrId: String = {
    val inpAlName = cc.inpAlignmentName
    val inpAlSpec = if (inpAlName.isEmpty) "{identity}" else s"{$inpAlName}:${cc.inpAlignmentVersion}"
    val outAlName = cc.outAlignmentName
    val outAlSpec = if (outAlName.isEmpty) "{identity}" else s"{$outAlName}:${cc.outAlignmentVersion}"
    s"${cc.source} ⇛ ⟪ $inpAlSpec ⇒ $outAlSpec ⟫ ⇛ ${cc.sink}"
  }

  def toChannelInfo: ChannelInfo =
    ChannelInfo(
      cc.id,
      cc.chanType,
      cc.source,
      cc.inpAlignmentName,
      cc.inpAlignmentVersion,
      cc.outAlignmentName,
      cc.outAlignmentVersion,
      cc.sink,
      cc.consumerGroup,
      cc.parallelism,
      cc.uuid,
      descrId
    )
}

final case class ChannelInfo(
  id: Int,
  chanType: ChannelType,
  source: String,
  inpAlignmentName: String,
  inpAlignmentVersion: String,
  outAlignmentName: String,
  outAlignmentVersion: String,
  sink: String,
  consumerGroup: String,
  parallelism: Int,
  uuid: String,
  descId: String
)

final case class SuccessResponse(message: String)

final case class ChannelCreationResponse(message: String, info: ChannelInfo)
final case class AlignmentCreationResponse(message: String, info: AlignmentID)
final case class ErrorResponse(message: String)
final case class LoggingResponse(message: String, level: String)
final case class InfoResponse(info: String, value: String)
final case class FullVersionResponse(name: String, version: String)
final case class VersionResponse(version: String)

final case class TranslationData(alignIDs: List[AlignmentID], graphStr: String)
final case class TranslationResponse(message: String, graphStr: String)
