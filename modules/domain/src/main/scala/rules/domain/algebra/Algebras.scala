package rules.domain.algebra

import rules.domain.model._

trait RuleEvaluator[F[_]] {
  def evaluate(rule: Rule, facts: Facts): F[EvaluationResult]
}

trait RuleRepository[F[_]] {
  def save(rule: Rule): F[Unit]
  def loadRules: F[List[Rule]]
  def findRule(id: RuleId): F[Option[Rule]]
}
