package rules.core.interpreter

import cats.Applicative
import cats.syntax.all._
import rules.domain.algebra.RuleRepository
import rules.domain.model.{Rule, RuleId}
import scala.collection.concurrent.TrieMap

class InMemoryRuleRepository[F[_]: Applicative] extends RuleRepository[F] {
  private val store = TrieMap.empty[RuleId, Rule]

  override def save(rule: Rule): F[Unit] = {
    store.put(rule.id, rule)
    Applicative[F].unit
  }

  override def loadRules: F[List[Rule]] =
    store.values.toList.pure[F]

  override def findRule(id: RuleId): F[Option[Rule]] =
    store.get(id).pure[F]
}
