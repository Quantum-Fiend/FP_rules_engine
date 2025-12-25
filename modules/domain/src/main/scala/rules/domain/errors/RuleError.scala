package rules.domain.errors

abstract class RuleError(message: String, cause: Option[Throwable] = None)
  extends Exception(message, cause.orNull)

object RuleError {
  final case class RuleNotFound(id: String) extends RuleError(s"Rule not found: $id")
  final case class EvaluationError(reason: String) extends RuleError(s"Evaluation failed: $reason")
  final case class RepositoryError(cause: Throwable) extends RuleError("Repository failure", Some(cause))
}
