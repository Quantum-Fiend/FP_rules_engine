package rules.infra.logging

import cats.effect.Sync
import cats.syntax.all._

trait Logger[F[_]] {
  def info(message: String): F[Unit]
  def error(message: String, t: Throwable): F[Unit]
}

object ConsoleLogger {
  def apply[F[_]: Sync]: Logger[F] = new Logger[F] {
    def info(message: String): F[Unit] = Sync[F].delay(println(s"[INFO] $message"))
    def error(message: String, t: Throwable): F[Unit] = Sync[F].delay(println(s"[ERROR] $message: ${t.getMessage}"))
  }
}
