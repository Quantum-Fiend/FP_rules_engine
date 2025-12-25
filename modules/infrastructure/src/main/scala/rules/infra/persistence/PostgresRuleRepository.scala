package rules.infra.persistence

import cats.effect.MonadCancelThrow
import cats.syntax.all._
import doobie._
import doobie.implicits._
import rules.domain.algebra.RuleRepository
import rules.domain.model.{Rule, RuleId}

class PostgresRuleRepository[F[_]: MonadCancelThrow](xa: Transactor[F]) extends RuleRepository[F] {

  // SQL schemas would look like:
  // CREATE TABLE rules (id UUID PRIMARY KEY, name TEXT, condition_json JSONB, action_json JSONB);

  override def save(rule: Rule): F[Unit] = {
    // In a real app, we would serialize Condition/Action to JSON
    // sql"INSERT INTO rules (id, name, rule_data) VALUES (${rule.id.value}, ${rule.name}, ...)"
    MonadCancelThrow[F].unit
  }

  override def loadRules: F[List[Rule]] = {
    // sql"SELECT * FROM rules".query[Rule].to[List].transact(xa)
    List.empty[Rule].pure[F]
  }

  override def findRule(id: RuleId): F[Option[Rule]] = {
    // sql"SELECT * FROM rules WHERE id = ${id.value}".query[Rule].option.transact(xa)
    Option.empty[Rule].pure[F]
  }
}
