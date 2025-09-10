$version: "2"

namespace org.bkr.payment

use alloy#simpleRestJson
use smithy.api#input

//Enums
enum Currency {
    USD = "USD"
    INR = "INR"
}

enum PaymentStatus{
    PENDING = "PENDING"
    COMPLETED = "COMPLETED"
    FAILED = "FAILED"
    REFUND = "REFUND"
}

//Errors

@error("client")
@httpError(400)
structure PaymentError {
    @required
    message : String,
    code : String
}

@error("client")
@httpError(400)
structure NotFoundError {
    @required
    message : String
}

//Case Classes -> For Process Payment Operation
structure PaymentRequest{
    @required
    amount : BigDecimal,
    @required
    currency : Currency,
    @required
    cardNumber : String,
    @required
    cardHolder : String,
    @required
    expiryDate : String,
    @required
    cvv : String,
    description : String

}

structure PaymentResponse {
    @required
    paymentId : String,
    @required
    amount : BigDecimal,
    @required
    currency : Currency,
    @required
    status : PaymentStatus,
    @required
    created : Timestamp,
    updated : Timestamp,
    description : String
}

//case classes - Get Payment Operation
structure GetPaymentRequest {
    @required
    @httpLabel
    paymentId : String

}

//case classes - Refund Payment Operation
structure RefundRequest{
    @required
    @httpLabel
    paymentId : String
}

//case classes - List Payment Operation
structure ListRequest {
    @httpQuery("limit")
    limit : Integer = 20,
    @httpQuery("nextToken")
    nextToken : String
}

structure ListResponse {
    payments : PaymentList,
    nextToken : String
}

list PaymentList{
    member : PaymentResponse
}

//Main Service
@simpleRestJson
service PaymentService{
    version : "1.0.0",
    operations : [ProcessPayment, GetPayment, RefundPayment, ListPayments]
}

//Operations
@http(method : "POST", uri : "/payments", code : 201)
operation ProcessPayment{
    input : PaymentRequest,
    output : PaymentResponse,
    errors : [PaymentError]
}

@http(method : "GET" , uri : "/payment/{paymentId}", code : 200 )
@readonly
operation GetPayment{
    input : GetPaymentRequest,
    output : PaymentResponse,
    errors : [PaymentError,NotFoundError]
}

@http(method : "POST" , uri : "/payment/{paymentId}/refund", code : 200)
operation RefundPayment{
    input : RefundRequest,
    output : PaymentResponse,
    errors : [PaymentError,NotFoundError]
}

@http(method : "GET" , uri : "/payments", code : 200)
@readonly
operation ListPayments{
    input : ListRequest,
    output : ListResponse
}






