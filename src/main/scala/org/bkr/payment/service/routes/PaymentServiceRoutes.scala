package org.bkr.payment.service.routes

import cats.effect.IO
import org.bkr.payment.repository.PaymentRepository
import org.bkr.payment.service.impl.PaymentServiceImpl
import org.http4s.HttpRoutes
import smithy4s.http4s.SimpleRestJsonBuilder

/**
 * Author - Bhavya Joshi
 * Date - 10/09/2025
 */
object PaymentServiceRoutes {
  def apply(repository : PaymentRepository) : HttpRoutes[IO] = {
    val service = new PaymentServiceImpl(repository)
    SimpleRestJsonBuilder.routes(service).make match {
      case Right(routes) => routes
      case Left(error)   => throw new RuntimeException(s"Failed to create routes : ${error}")
    }
  }

}
