package org.bkr.payment.service.impl

import cats.effect.IO
import org.bkr.payment.repository.PaymentRepository
import org.bkr.payment.*

/**
 * Author - Bhavya Joshi
 * Date - 10/09/2025
 */
class PaymentServiceImpl (repository: PaymentRepository) extends PaymentService[IO]{

  /** HTTP POST /payments */
  override def processPayment(amount: BigDecimal, currency: Currency,
                              cardNumber: String, cardHolder: String,
                              expiryDate: String, cvv: String,
                              description: Option[String]): IO[PaymentResponse] = IO{ //if above 100ms
    val request = PaymentRequest(amount,currency,cardNumber,cardHolder,expiryDate,cvv,description) //regenerate request
    repository.createPayment(request) match {
      case Left(response) => response
      case Right(error)  => throw new RuntimeException(s"Payment Failed : ${error.getMessage()}")
    }
  }

  /** HTTP GET /payments */
  override def listPayments(limit: Int, nextToken: Option[String]): IO[ListResponse] = IO {
    repository.listPayments(Some(limit),nextToken)
  }

  /** HTTP GET /payment/{paymentId} */
  override def getPayment(paymentId: String): IO[PaymentResponse] = IO {
    repository.getPayment(paymentId) match {
      case Left(response) => response
      case Right(error)   => throw RuntimeException(s"Payment not found : ${error.getMessage()}")
    }
  }

  /** HTTP POST /payment/{paymentId}/refund */
  override def refundPayment(paymentId: String): IO[PaymentResponse] = IO {
    repository.refundPayment(paymentId,None) match {
      case Left(response)  => response
      case Right(error)    => throw new RuntimeException(s"Refund Failed : ${error.getMessage()}")
    }
  }
}
