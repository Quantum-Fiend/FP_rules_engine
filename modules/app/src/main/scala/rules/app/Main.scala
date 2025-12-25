package rules.app

import cats.effect.{ExitCode, IO, IOApp}
import com.comcast.ip4s._
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.implicits._
import rules.core.engine.RuleEngine
import rules.core.interpreter.{InMemoryRuleRepository, RuleEvaluatorInterpreter}
import rules.core.language.{EnglishLanguage, SpanishLanguage}
import rules.core.syntax.RuleDsl._
import rules.infra.http.RuleRoutes
import rules.infra.logging.ConsoleLogger

object Main extends IOApp {
  override def run(args: List[String]): IO[ExitCode] = {
    val logger = ConsoleLogger[IO]

    // 1. Interpreter & Repository
    val repository = new InMemoryRuleRepository[IO]
    val evaluator = new RuleEvaluatorInterpreter[IO]
    val engine = new RuleEngine[IO](evaluator, repository)

    // 2. Define some seed rules
    val rule1 = rule("adult-check") {
      when("age" > 18 && "country" === "US") -> allow("Legal adult in US")
    }
    
    val rule2 = rule("vip-access") {
       when("status" === "VIP" || "balance" > 1000) -> allow("VIP Access granted")
    }

    // 3. Program
    for {
      _ <- logger.info("Starting PureFP Rules Engine...")
      
      // Save rules
      _ <- repository.save(rule1)
      _ <- repository.save(rule2)
      _ <- logger.info("Rules loaded into memory.")

      // Demonstrate Language Capabilities
      _ <- logger.info("--- Rules in English ---")
      _ <- logger.info(EnglishLanguage.renderRule(rule1))
      _ <- logger.info(EnglishLanguage.renderRule(rule2))

      _ <- logger.info("--- Reglas en Español ---")
      _ <- logger.info(SpanishLanguage.renderRule(rule1))
      _ <- logger.info(SpanishLanguage.renderRule(rule2))

      // Start Server
      _ <- logger.info("Starting HTTP Server on port 8080...")
      _ <- EmberServerBuilder.default[IO]
        .withHost(ipv4"0.0.0.0")
        .withPort(port"8080")
        .withHttpApp(RuleRoutes.routes(engine).orNotFound)
        .build
        .use(_ => IO.never)

    } yield ExitCode.Success
  }
}
