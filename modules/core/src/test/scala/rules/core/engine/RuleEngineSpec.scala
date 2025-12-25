package rules.core.engine

import cats.Id
import munit.FunSuite
import rules.domain.algebra.{RuleEvaluator, RuleRepository}
import rules.domain.model._
import java.util.UUID

class RuleEngineSpec extends FunSuite {

  // Mocks
  val mockEvaluator = new RuleEvaluator[Id] {
    def evaluate(rule: Rule, facts: Facts): Id[EvaluationResult] = 
      EvaluationResult.Allowed(rule.id, "Mock allowed")
  }

  val mockRepo = new RuleRepository[Id] {
    def save(rule: Rule): Id[Unit] = ()
    def loadRules: Id[List[Rule]] = List(
      Rule(RuleId(UUID.randomUUID()), "test-rule", Condition.Equals("a", "b"), Action.Allow("ok"))
    )
    def findRule(id: RuleId): Id[Option[Rule]] = None
  }

  test("RuleEngine runs rules against facts") {
    val engine = new RuleEngine[Id](mockEvaluator, mockRepo)
    val results = engine.run(Facts(Map("a" -> "b")))
    
    assertEquals(results.size, 1)
    results.head match {
      case EvaluationResult.Allowed(_, reason) => assertEquals(reason, "Mock allowed")
      case _ => fail("Expected allowed result")
    }
  }
}
