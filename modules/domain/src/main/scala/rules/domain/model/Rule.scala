package rules.domain.model

import java.util.UUID

final case class RuleId(value: UUID) extends AnyVal

// --- Condition AST ---
sealed trait Condition
object Condition {
  final case class Equals(field: String, value: String) extends Condition
  final case class GreaterThan(field: String, value: Int) extends Condition
  final case class LessThan(field: String, value: Int) extends Condition
  final case class And(left: Condition, right: Condition) extends Condition
  final case class Or(left: Condition, right: Condition) extends Condition
}

// --- Action AST ---
sealed trait Action
object Action {
  final case class Allow(reason: String) extends Action
  final case class Reject(reason: String) extends Action
}

// --- Rule Model ---
final case class Rule(
  id: RuleId,
  name: String,
  condition: Condition,
  action: Action
)

// --- Evaluation ---
final case class Facts(data: Map[String, Any])

sealed trait EvaluationResult
object EvaluationResult {
  final case class Allowed(ruleId: RuleId, reason: String) extends EvaluationResult
  final case class Rejected(ruleId: RuleId, reason: String) extends EvaluationResult
  final case class Skipped(ruleId: RuleId) extends EvaluationResult // When condition doesn't match
}
