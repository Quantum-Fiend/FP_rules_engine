package rules.core.engine

import cats.Monad
import cats.syntax.all._
import rules.domain.algebra.{RuleEvaluator, RuleRepository}
import rules.domain.model.{EvaluationResult, Facts}

class RuleEngine[F[_]: Monad](
  evaluator: RuleEvaluator[F],
  repository: RuleRepository[F]
) {
  def run(facts: Facts): F[List[EvaluationResult]] =
    repository.loadRules.flatMap(_.traverse(evaluator.evaluate(_, facts)))
}
