package rules.infra.http

import cats.effect.Async
import cats.syntax.all._
import io.circe.generic.auto._
import io.circe.syntax._
import org.http4s._
import org.http4s.circe._
import org.http4s.dsl.Http4sDsl
import rules.core.engine.RuleEngine
import rules.domain.model.{Facts, EvaluationResult, RuleId}

object RuleRoutes {
  def routes[F[_]: Async](engine: RuleEngine[F]): HttpRoutes[F] = {
    val dsl = new Http4sDsl[F] {}
    import dsl._

    // Define codecs for JSON
    implicit val factsDecoder: EntityDecoder[F, Facts] = jsonOf[F, Facts]
    implicit val evalResultEncoder: EntityEncoder[F, List[EvaluationResult]] = jsonEncoderOf[F, List[EvaluationResult]]

    // Helper codecs if needed, but circe-generic-auto usually handles basic case classes well.
    // Specifying manual codecs might be needed if complex types exist, but sticking to auto for now.
    // Note: RuleId might need a codec if it's value class.
    import io.circe.{Decoder, Encoder}
    implicit val ruleIdEncoder: Encoder[RuleId] = Encoder.encodeString.contramap(_.value.toString)
    implicit val ruleIdDecoder: Decoder[RuleId] = Decoder.decodeString.map(s => RuleId(java.util.UUID.fromString(s)))

    // Custom Encoder for EvaluationResult to handle ADT
    implicit val resultEncoder: Encoder[EvaluationResult] = Encoder.instance {
      case EvaluationResult.Allowed(id, reason) =>
        io.circe.Json.obj("status" -> "allowed".asJson, "ruleId" -> id.asJson, "reason" -> reason.asJson)
      case EvaluationResult.Rejected(id, reason) =>
        io.circe.Json.obj("status" -> "rejected".asJson, "ruleId" -> id.asJson, "reason" -> reason.asJson)
      case EvaluationResult.Skipped(id) =>
        io.circe.Json.obj("status" -> "skipped".asJson, "ruleId" -> id.asJson)
    }

    // Decoder for Facts (incoming map)
    implicit val anyDecoder: Decoder[Any] = Decoder.decodeString.map(identity) // Simplification: assume all facts are strings or handle logic
    // Actually, "Any" is hard for Circe. Let's constrain Facts to Map[String, Json] or Map[String, String/Int].
    // For this demo, we'll accept Map[String, String] and Map[String, Int] manually or use Json.
    // Better: Change Facts to accept Map[String, String | Int] but Scala 3 union types might be tricky with generic auto.
    // Let's assume Facts input is raw Json and we parse it in the engine or map it.
    // To make it compile easily, let's redefine Facts Decoder to take JsonObject and turn into Map.
    implicit val factsJsonDecoder: Decoder[Facts] = Decoder.decodeMap[String, io.circe.Json].map { m =>
       val parsed = m.map { case (k, v) =>
         k -> (v.asString.orElse(v.asNumber.flatMap(_.toInt)).getOrElse(v.toString))
       }
       Facts(parsed)
    }

    HttpRoutes.of[F] {
      case req @ POST -> Root / "evaluate" =>
        req.as[Facts].flatMap { facts =>
          engine.run(facts).flatMap { results =>
            Ok(results)
          }
        }
    }
  }
}
