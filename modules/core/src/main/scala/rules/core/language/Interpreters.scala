package rules.core.language

import rules.domain.language.RuleLanguage
import rules.domain.model._

object EnglishLanguage extends RuleLanguage {
  override def renderCondition(cond: Condition): String = cond match {
    case Condition.Equals(f, v) => s"$f is equal to $v"
    case Condition.GreaterThan(f, v) => s"$f is greater than $v"
    case Condition.LessThan(f, v) => s"$f is less than $v"
    case Condition.And(l, r) => s"(${renderCondition(l)} AND ${renderCondition(r)})"
    case Condition.Or(l, r) => s"(${renderCondition(l)} OR ${renderCondition(r)})"
  }

  override def renderAction(action: Action): String = action match {
    case Action.Allow(reason) => s"ALLOW because $reason"
    case Action.Reject(reason) => s"REJECT because $reason"
  }

  override def renderRule(rule: Rule): String =
    s"Rule '${rule.name}': IF ${renderCondition(rule.condition)} THEN ${renderAction(rule.action)}"
}

object SpanishLanguage extends RuleLanguage {
  override def renderCondition(cond: Condition): String = cond match {
    case Condition.Equals(f, v) => s"$f es igual a $v"
    case Condition.GreaterThan(f, v) => s"$f es mayor que $v"
    case Condition.LessThan(f, v) => s"$f es menor que $v"
    case Condition.And(l, r) => s"(${renderCondition(l)} Y ${renderCondition(r)})"
    case Condition.Or(l, r) => s"(${renderCondition(l)} O ${renderCondition(r)})"
  }

  override def renderAction(action: Action): String = action match {
    case Action.Allow(reason) => s"PERMITIR porque $reason"
    case Action.Reject(reason) => s"RECHAZAR porque $reason"
  }

  override def renderRule(rule: Rule): String =
    s"Regla '${rule.name}': SI ${renderCondition(rule.condition)} ENTONCES ${renderAction(rule.action)}"
}
