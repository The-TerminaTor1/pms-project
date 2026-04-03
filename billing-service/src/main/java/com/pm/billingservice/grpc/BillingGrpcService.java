package com.pm.billingservice.grpc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import billing.BillingResponse;
import billing.BillingServiceGrpc.BillingServiceImplBase;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class BillingGrpcService extends BillingServiceImplBase {

        private static final Logger log = LoggerFactory.getLogger(
                        BillingGrpcService.class);

        @Override
        public void createBillingAccount(billing.BillingRequest request,
                        StreamObserver<billing.BillingResponse> responseObserver) {
                // real-time billing logic here as streamobserver can handle multiple requests
                // and responses asynchronously
                log.info("createBillingAccount() request has been received {}", request.toString());

                // Business logic to save to database and do the calculations

                BillingResponse response = BillingResponse.newBuilder()
                                .setAccountId("12345")
                                .setStatus("ACTIVE")
                                .build();

                responseObserver.onNext(response); // grpc to our t=other service to client
                responseObserver.onCompleted(); // marks the completion of the request
        }
}
