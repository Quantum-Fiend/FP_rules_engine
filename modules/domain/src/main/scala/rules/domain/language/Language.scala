package rules.domain.language

import rules.domain.model._

trait RuleLanguage {
  def renderCondition(cond: Condition): String
  def renderAction(action: Action): String
  def renderRule(rule: Rule): String
}
