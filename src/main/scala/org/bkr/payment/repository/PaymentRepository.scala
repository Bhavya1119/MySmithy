package org.bkr.payment.repository

import scala.collection.concurrent.TrieMap
import org.bkr.payment.*
import smithy4s.Timestamp

import java.time.Instant
import java.util.UUID

/**
 * Author - Bhavya Joshi
 * Date - 10/09/2025
 */
class PaymentRepository {
  private val payments = TrieMap.empty[String,PaymentResponse]
  private val MAX_LIMIT = 100

  /**
   * Method to create a Payment
   * @param request Incoming Payment Request
   * @return Payment Error or Payment Response
   */
  def createPayment(request : PaymentRequest) : Either[PaymentResponse, PaymentError] = {
    if(request.amount <= BigDecimal(0)){
      return Right(PaymentError("Amount must be positive", Some("INVALID_AMOUNT")))
    }
    val cardLength = request.cardNumber.length

    if(cardLength != 16){ //use Kuhn's algorithm for validation
      return Right(PaymentError("Invalid Card Number" , Some("INVALID_CARD")))
    }

    val paymentID = UUID.randomUUID().toString
    val now = Timestamp.fromEpochMilli(System.currentTimeMillis())

    val payment = PaymentResponse(
      paymentId = paymentID,
      amount = request.amount,
      currency =  request.currency,
      status = PaymentStatus.COMPLETED,
      created = now,
      description = request.description
    )

    payments.put(paymentID,payment)
    Left(payment)
  }

  /**
   * Method to get particular payment By ID
   * @param paymentID
   * @return
   */
  def getPayment(paymentID : String) : Either[PaymentResponse,NotFoundError] = {
    payments.get(paymentID).toLeft(NotFoundError(s"Payment ${paymentID} not found"))
  }

  /**
   * Method to initiate Refund Payment
   * @param paymentId
   * @param amount
   * @return
   */
  def refundPayment(paymentId : String, amount : Option[BigDecimal]) : Either[PaymentResponse,NotFoundError] = {
    payments.get(paymentId) match {
      case Some(existing) =>
        val refundPayment = existing.copy(
          status = PaymentStatus.REFUND,
          updated = Option(Timestamp.fromEpochMilli(System.currentTimeMillis()))
        )
        payments.put(paymentId,refundPayment)
        Left(refundPayment)
      case None =>
        Right(NotFoundError(s"paymentId - ${paymentId} not found"))
    }
  }


  /**
   * Method to list all Payments done through service
   * @param limit
   * @param nextToken
   * @return
   */
  def listPayments(limit : Option[Int] , nextToken : Option[String]) : ListResponse = {
    given Ordering[Timestamp] = Ordering.by[Timestamp, Instant](_.toInstant)
    val actualLimit = Math.min(limit.getOrElse(20),MAX_LIMIT)
    val allPayments = payments.values.toList.sortBy(_.created).reverse
    val start = nextToken.flatMap(_.toIntOption).getOrElse(0)
    val paginated = allPayments.slice(start,start+actualLimit)

    val newNextToken = if(start + actualLimit < allPayments.size){
      Some((start + actualLimit).toString)
    }else None

    ListResponse(Option(paginated),newNextToken)

  }


}
