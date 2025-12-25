package rules.core.syntax

import munit.FunSuite
import rules.core.language.EnglishLanguage
import rules.domain.model._
import rules.core.syntax.RuleDsl._

class RuleDslSpec extends FunSuite {
  
  test("DSL creates correct Rule structure") {
    val r = rule("test") {
      when("age" > 18) -> allow("adult")
    }
    
    assertEquals(r.name, "test")
    assert(r.condition.isInstanceOf[Condition.GreaterThan])
    assert(r.action.isInstanceOf[Action.Allow])
  }

  test("Language interpreter renders correctly") {
     val r = rule("test") {
      when("age" > 18) -> allow("adult")
    }
    
    val english = EnglishLanguage.renderRule(r)
    assert(english.contains("age is greater than 18"))
    assert(english.contains("ALLOW because adult"))
  }
}
