package rules.core.interpreter

import cats.Applicative
import cats.syntax.all._
import rules.domain.algebra.RuleEvaluator
import rules.domain.model._

class RuleEvaluatorInterpreter[F[_]: Applicative] extends RuleEvaluator[F] {

  override def evaluate(rule: Rule, facts: Facts): F[EvaluationResult] = {
    val result = evaluateCondition(rule.condition, facts)
    val evaluation = if (result) {
      rule.action match {
        case Action.Allow(reason) => EvaluationResult.Allowed(rule.id, reason)
        case Action.Reject(reason) => EvaluationResult.Rejected(rule.id, reason)
      }
    } else {
      EvaluationResult.Skipped(rule.id)
    }
    evaluation.pure[F]
  }

  private def evaluateCondition(condition: Condition, facts: Facts): Boolean = condition match {
    case Condition.Equals(field, value) =>
      facts.data.get(field).contains(value)

    case Condition.GreaterThan(field, value) =>
      facts.data.get(field).collect { case v: Int => v > value }.getOrElse(false)

    case Condition.LessThan(field, value) =>
      facts.data.get(field).collect { case v: Int => v < value }.getOrElse(false)

    case Condition.And(left, right) =>
      evaluateCondition(left, facts) && evaluateCondition(right, facts)

    case Condition.Or(left, right) =>
      evaluateCondition(left, facts) || evaluateCondition(right, facts)
  }
}
