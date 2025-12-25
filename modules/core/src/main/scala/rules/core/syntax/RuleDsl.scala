package rules.core.syntax

import java.util.UUID
import rules.domain.model._

object RuleDsl {

  def rule(name: String)(builder: => (Condition, Action)): Rule = {
    val (condition, action) = builder
    Rule(RuleId(UUID.randomUUID()), name, condition, action)
  }

  def when(condition: Condition): Condition = condition
  def thenDo(action: Action): Action = action

  implicit class StringOps(field: String) {
    def ===(value: String): Condition = Condition.Equals(field, value)
    def >(value: Int): Condition = Condition.GreaterThan(field, value)
    def <(value: Int): Condition = Condition.LessThan(field, value)
  }

  implicit class ConditionOps(left: Condition) {
    def &&(right: Condition): Condition = Condition.And(left, right)
    def ||(right: Condition): Condition = Condition.Or(left, right)
  }

  def allow(reason: String): Action = Action.Allow(reason)
  def reject(reason: String): Action = Action.Reject(reason)
}
