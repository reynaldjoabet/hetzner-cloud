package clients

import java.net.URI
import java.time.{LocalDate, LocalDateTime}

import scala.util.Try

import cats.implicits.catsSyntaxEither

import com.github.plokhotnyuk.jsoniter_scala.core.*
import com.github.plokhotnyuk.jsoniter_scala.macros.CodecMakerConfig
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker

given stringCodec: JsonValueCodec[String] =
  JsonCodecMaker.make(codecMakerConfig)

given unitCodec: JsonValueCodec[Unit] = new JsonValueCodec[Unit] {
  override def decodeValue(in: JsonReader, default: Unit): Unit =
    decode(in, 1024) // Max depth is 1024

  override def encodeValue(x: Unit, out: JsonWriter): Unit = ()

  override def nullValue: Unit = ()

  private def decode(in: JsonReader, depth: Int): Unit = {
    val b = in.nextToken()
    if (b == '"') {
      in.rollbackToken()
      val _ = in.readStringAsCharBuf()
    } else if (b == 'f' || b == 't') {
      in.rollbackToken()
      val _ = in.readBoolean()
    } else if ((b >= '0' && b <= '9') || b == '-') {
      in.rollbackToken()
      val _ = in.readFloat()
    } else if (b == '[') {
      val depthM1 = depth - 1
      if (depthM1 < 0) in.decodeError("depth limit exceeded")
      if (!in.isNextToken(']')) {
        in.rollbackToken()
        while ({
          decode(in, depthM1)
          in.isNextToken(',')
        }) ()
        if (!in.isCurrentToken(']')) in.arrayEndOrCommaError()
      }
    } else if (b == '{') {
      val depthM1 = depth - 1
      if (depthM1 < 0) in.decodeError("depth limit exceeded")
      if (!in.isNextToken('}')) {
        in.rollbackToken()
        while ({
          val _ = in.readKeyAsCharBuf()
          decode(in, depthM1)
          in.isNextToken(',')
        }) ()
        if (!in.isCurrentToken('}')) in.objectEndOrCommaError()
      }
    } else in.readNullOrError(nullValue, "expected JSON value")
  }
}

given listCodec: [A: JsonValueCodec] => JsonValueCodec[List[A]] =
  JsonCodecMaker.make(codecMakerConfig)

given mapStringStringCodec: JsonValueCodec[Map[String, String]] =
  JsonCodecMaker.make(codecMakerConfig)

given localDateCodec: JsonValueCodec[LocalDate] =
  JsonCodecMaker.make(codecMakerConfig)

given localDateTimeCodec: JsonValueCodec[LocalDateTime] =
  JsonCodecMaker.make(codecMakerConfig)

given uriCodec: JsonValueCodec[URI] = new JsonValueCodec[URI] {
  override def decodeValue(in: JsonReader, default: URI): URI =
    URI.create(in.readString(null))
  override def encodeValue(x: URI, out: JsonWriter): Unit =
    out.writeVal(x.toString)
  override def nullValue: URI = null
}

inline given codecMakerConfig: CodecMakerConfig =
  CodecMakerConfig
    .withAllowRecursiveTypes(true)
    .withDiscriminatorFieldName(None)
    .withIsStringified(true)
    // .withAdtLeafClassNameMapper(
    //   JsonCodecMaker.simpleClassName.andThen(JsonCodecMaker.enforce_snake_case)
    // )
    .withAdtLeafClassNameMapper(
      JsonCodecMaker.simpleClassName(
        _
      ) // JsonCodecMaker.enforce_snake_case//.andThen(_.toUpperCase())
    )
    .withRequireDiscriminatorFirst(false)
    .withMapAsArray(true)
    .withFieldNameMapper(JsonCodecMaker.enforceCamelCase)

/** A wrapper for JSON parsing errors.
  */
opaque type ParsingError <: String = String
object ParsingError {

  def apply(throwable: Throwable): ParsingError =
    s"JSON parsing error due to $throwable"

}

trait JsoniterSyntaticSugar {

  extension (payload: String) {

    /** Deserializes `A` from the provided JSON string.
      */
    def fromJson[A](using JsonValueCodec[A]): Either[ParsingError, A] =
      Try(readFromString[A](payload)).toEither.leftMap(ParsingError.apply)

  }

  extension [A](obj: A) {

    /** Serializes `A` to a JSON string.
      */
    def toJson(using JsonValueCodec[A]): String = writeToString[A](obj)
  }

}

object JsoniterSyntaticSugar extends JsoniterSyntaticSugar
