package org.bkr.payment

import cats.effect.{ExitCode, IO, IOApp}
import org.bkr.payment.repository.PaymentRepository
import org.bkr.payment.service.routes.PaymentServiceRoutes
import org.http4s.server.middleware.Logger 
import org.http4s.implicits._
import com.comcast.ip4s._
import org.http4s.ember.server.EmberServerBuilder

/**
 * Author - Bhavya Joshi
 * Date - 10/09/2025
 */
object Driver extends IOApp{

  def run(args : List[String]) : IO[ExitCode] = {
    val repo = new PaymentRepository()
    val paymentRoutes = PaymentServiceRoutes(repo)

    val httpApp = paymentRoutes.orNotFound
    val httpAppWithLogging = Logger.httpApp(logHeaders = true, logBody = true)(httpApp)

    EmberServerBuilder.default[IO]
      .withHost(ipv4"0.0.0.0")
      .withPort(port"8080")
      .withHttpApp(httpAppWithLogging)
      .build
      .use { server =>
        IO.println(s"Payment Service started at http://localhost:${server.address.getPort}") >>
          IO.println("Available endpoints:") >>
          IO.println("  POST /payments - Process a payment") >>
          IO.println("  GET /payment/{paymentId} - Get payment status") >>
          IO.println("  POST /payment/{paymentId}/refund - Refund a payment") >>
          IO.println("  GET /payments - List all payments") >>
          IO.never
      }
      .as(ExitCode.Success)
  }
}