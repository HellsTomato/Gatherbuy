package com.gatherbuy.proto.purchases.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.60.0)",
    comments = "Source: purchases/v1/purchases.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class PurchaseServiceGrpc {

  private PurchaseServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "gatherbuy.purchases.v1.PurchaseService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest,
      com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse> getCreatePurchaseMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreatePurchase",
      requestType = com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest,
      com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse> getCreatePurchaseMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest, com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse> getCreatePurchaseMethod;
    if ((getCreatePurchaseMethod = PurchaseServiceGrpc.getCreatePurchaseMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getCreatePurchaseMethod = PurchaseServiceGrpc.getCreatePurchaseMethod) == null) {
          PurchaseServiceGrpc.getCreatePurchaseMethod = getCreatePurchaseMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest, com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreatePurchase"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("CreatePurchase"))
              .build();
        }
      }
    }
    return getCreatePurchaseMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.GetPurchaseRequest,
      com.gatherbuy.proto.purchases.v1.GetPurchaseResponse> getGetPurchaseMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetPurchase",
      requestType = com.gatherbuy.proto.purchases.v1.GetPurchaseRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.GetPurchaseResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.GetPurchaseRequest,
      com.gatherbuy.proto.purchases.v1.GetPurchaseResponse> getGetPurchaseMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.GetPurchaseRequest, com.gatherbuy.proto.purchases.v1.GetPurchaseResponse> getGetPurchaseMethod;
    if ((getGetPurchaseMethod = PurchaseServiceGrpc.getGetPurchaseMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getGetPurchaseMethod = PurchaseServiceGrpc.getGetPurchaseMethod) == null) {
          PurchaseServiceGrpc.getGetPurchaseMethod = getGetPurchaseMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.GetPurchaseRequest, com.gatherbuy.proto.purchases.v1.GetPurchaseResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetPurchase"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.GetPurchaseRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.GetPurchaseResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("GetPurchase"))
              .build();
        }
      }
    }
    return getGetPurchaseMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.ListPurchasesRequest,
      com.gatherbuy.proto.purchases.v1.ListPurchasesResponse> getListPurchasesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListPurchases",
      requestType = com.gatherbuy.proto.purchases.v1.ListPurchasesRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.ListPurchasesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.ListPurchasesRequest,
      com.gatherbuy.proto.purchases.v1.ListPurchasesResponse> getListPurchasesMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.ListPurchasesRequest, com.gatherbuy.proto.purchases.v1.ListPurchasesResponse> getListPurchasesMethod;
    if ((getListPurchasesMethod = PurchaseServiceGrpc.getListPurchasesMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getListPurchasesMethod = PurchaseServiceGrpc.getListPurchasesMethod) == null) {
          PurchaseServiceGrpc.getListPurchasesMethod = getListPurchasesMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.ListPurchasesRequest, com.gatherbuy.proto.purchases.v1.ListPurchasesResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListPurchases"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.ListPurchasesRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.ListPurchasesResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("ListPurchases"))
              .build();
        }
      }
    }
    return getListPurchasesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest,
      com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse> getUpdatePurchaseMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdatePurchase",
      requestType = com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest,
      com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse> getUpdatePurchaseMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest, com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse> getUpdatePurchaseMethod;
    if ((getUpdatePurchaseMethod = PurchaseServiceGrpc.getUpdatePurchaseMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getUpdatePurchaseMethod = PurchaseServiceGrpc.getUpdatePurchaseMethod) == null) {
          PurchaseServiceGrpc.getUpdatePurchaseMethod = getUpdatePurchaseMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest, com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdatePurchase"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("UpdatePurchase"))
              .build();
        }
      }
    }
    return getUpdatePurchaseMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest,
      com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse> getJoinPurchaseMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "JoinPurchase",
      requestType = com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest,
      com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse> getJoinPurchaseMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest, com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse> getJoinPurchaseMethod;
    if ((getJoinPurchaseMethod = PurchaseServiceGrpc.getJoinPurchaseMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getJoinPurchaseMethod = PurchaseServiceGrpc.getJoinPurchaseMethod) == null) {
          PurchaseServiceGrpc.getJoinPurchaseMethod = getJoinPurchaseMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest, com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "JoinPurchase"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("JoinPurchase"))
              .build();
        }
      }
    }
    return getJoinPurchaseMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest,
      com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse> getLeavePurchaseMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "LeavePurchase",
      requestType = com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest,
      com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse> getLeavePurchaseMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest, com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse> getLeavePurchaseMethod;
    if ((getLeavePurchaseMethod = PurchaseServiceGrpc.getLeavePurchaseMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getLeavePurchaseMethod = PurchaseServiceGrpc.getLeavePurchaseMethod) == null) {
          PurchaseServiceGrpc.getLeavePurchaseMethod = getLeavePurchaseMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest, com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "LeavePurchase"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("LeavePurchase"))
              .build();
        }
      }
    }
    return getLeavePurchaseMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest,
      com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse> getCancelPurchaseMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CancelPurchase",
      requestType = com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest,
      com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse> getCancelPurchaseMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest, com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse> getCancelPurchaseMethod;
    if ((getCancelPurchaseMethod = PurchaseServiceGrpc.getCancelPurchaseMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getCancelPurchaseMethod = PurchaseServiceGrpc.getCancelPurchaseMethod) == null) {
          PurchaseServiceGrpc.getCancelPurchaseMethod = getCancelPurchaseMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest, com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CancelPurchase"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("CancelPurchase"))
              .build();
        }
      }
    }
    return getCancelPurchaseMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest,
      com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse> getCompletePurchaseMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CompletePurchase",
      requestType = com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest,
      com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse> getCompletePurchaseMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest, com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse> getCompletePurchaseMethod;
    if ((getCompletePurchaseMethod = PurchaseServiceGrpc.getCompletePurchaseMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getCompletePurchaseMethod = PurchaseServiceGrpc.getCompletePurchaseMethod) == null) {
          PurchaseServiceGrpc.getCompletePurchaseMethod = getCompletePurchaseMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest, com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CompletePurchase"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("CompletePurchase"))
              .build();
        }
      }
    }
    return getCompletePurchaseMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.GetParticipantsRequest,
      com.gatherbuy.proto.purchases.v1.GetParticipantsResponse> getGetParticipantsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetParticipants",
      requestType = com.gatherbuy.proto.purchases.v1.GetParticipantsRequest.class,
      responseType = com.gatherbuy.proto.purchases.v1.GetParticipantsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.GetParticipantsRequest,
      com.gatherbuy.proto.purchases.v1.GetParticipantsResponse> getGetParticipantsMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.purchases.v1.GetParticipantsRequest, com.gatherbuy.proto.purchases.v1.GetParticipantsResponse> getGetParticipantsMethod;
    if ((getGetParticipantsMethod = PurchaseServiceGrpc.getGetParticipantsMethod) == null) {
      synchronized (PurchaseServiceGrpc.class) {
        if ((getGetParticipantsMethod = PurchaseServiceGrpc.getGetParticipantsMethod) == null) {
          PurchaseServiceGrpc.getGetParticipantsMethod = getGetParticipantsMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.purchases.v1.GetParticipantsRequest, com.gatherbuy.proto.purchases.v1.GetParticipantsResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetParticipants"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.GetParticipantsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.purchases.v1.GetParticipantsResponse.getDefaultInstance()))
              .setSchemaDescriptor(new PurchaseServiceMethodDescriptorSupplier("GetParticipants"))
              .build();
        }
      }
    }
    return getGetParticipantsMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static PurchaseServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<PurchaseServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<PurchaseServiceStub>() {
        @java.lang.Override
        public PurchaseServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new PurchaseServiceStub(channel, callOptions);
        }
      };
    return PurchaseServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static PurchaseServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<PurchaseServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<PurchaseServiceBlockingStub>() {
        @java.lang.Override
        public PurchaseServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new PurchaseServiceBlockingStub(channel, callOptions);
        }
      };
    return PurchaseServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static PurchaseServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<PurchaseServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<PurchaseServiceFutureStub>() {
        @java.lang.Override
        public PurchaseServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new PurchaseServiceFutureStub(channel, callOptions);
        }
      };
    return PurchaseServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void createPurchase(com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getCreatePurchaseMethod(), responseObserver);
    }

    /**
     */
    default void getPurchase(com.gatherbuy.proto.purchases.v1.GetPurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.GetPurchaseResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetPurchaseMethod(), responseObserver);
    }

    /**
     */
    default void listPurchases(com.gatherbuy.proto.purchases.v1.ListPurchasesRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.ListPurchasesResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListPurchasesMethod(), responseObserver);
    }

    /**
     */
    default void updatePurchase(com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getUpdatePurchaseMethod(), responseObserver);
    }

    /**
     */
    default void joinPurchase(com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getJoinPurchaseMethod(), responseObserver);
    }

    /**
     */
    default void leavePurchase(com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getLeavePurchaseMethod(), responseObserver);
    }

    /**
     */
    default void cancelPurchase(com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getCancelPurchaseMethod(), responseObserver);
    }

    /**
     */
    default void completePurchase(com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getCompletePurchaseMethod(), responseObserver);
    }

    /**
     */
    default void getParticipants(com.gatherbuy.proto.purchases.v1.GetParticipantsRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.GetParticipantsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetParticipantsMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service PurchaseService.
   */
  public static abstract class PurchaseServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return PurchaseServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service PurchaseService.
   */
  public static final class PurchaseServiceStub
      extends io.grpc.stub.AbstractAsyncStub<PurchaseServiceStub> {
    private PurchaseServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected PurchaseServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new PurchaseServiceStub(channel, callOptions);
    }

    /**
     */
    public void createPurchase(com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreatePurchaseMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getPurchase(com.gatherbuy.proto.purchases.v1.GetPurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.GetPurchaseResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetPurchaseMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void listPurchases(com.gatherbuy.proto.purchases.v1.ListPurchasesRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.ListPurchasesResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListPurchasesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void updatePurchase(com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdatePurchaseMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void joinPurchase(com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getJoinPurchaseMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void leavePurchase(com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getLeavePurchaseMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void cancelPurchase(com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCancelPurchaseMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void completePurchase(com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCompletePurchaseMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getParticipants(com.gatherbuy.proto.purchases.v1.GetParticipantsRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.GetParticipantsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetParticipantsMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service PurchaseService.
   */
  public static final class PurchaseServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<PurchaseServiceBlockingStub> {
    private PurchaseServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected PurchaseServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new PurchaseServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse createPurchase(com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreatePurchaseMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.GetPurchaseResponse getPurchase(com.gatherbuy.proto.purchases.v1.GetPurchaseRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetPurchaseMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.ListPurchasesResponse listPurchases(com.gatherbuy.proto.purchases.v1.ListPurchasesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListPurchasesMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse updatePurchase(com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdatePurchaseMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse joinPurchase(com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getJoinPurchaseMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse leavePurchase(com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getLeavePurchaseMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse cancelPurchase(com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCancelPurchaseMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse completePurchase(com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCompletePurchaseMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.purchases.v1.GetParticipantsResponse getParticipants(com.gatherbuy.proto.purchases.v1.GetParticipantsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetParticipantsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service PurchaseService.
   */
  public static final class PurchaseServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<PurchaseServiceFutureStub> {
    private PurchaseServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected PurchaseServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new PurchaseServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse> createPurchase(
        com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreatePurchaseMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.GetPurchaseResponse> getPurchase(
        com.gatherbuy.proto.purchases.v1.GetPurchaseRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetPurchaseMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.ListPurchasesResponse> listPurchases(
        com.gatherbuy.proto.purchases.v1.ListPurchasesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListPurchasesMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse> updatePurchase(
        com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdatePurchaseMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse> joinPurchase(
        com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getJoinPurchaseMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse> leavePurchase(
        com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getLeavePurchaseMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse> cancelPurchase(
        com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCancelPurchaseMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse> completePurchase(
        com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCompletePurchaseMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.purchases.v1.GetParticipantsResponse> getParticipants(
        com.gatherbuy.proto.purchases.v1.GetParticipantsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetParticipantsMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_CREATE_PURCHASE = 0;
  private static final int METHODID_GET_PURCHASE = 1;
  private static final int METHODID_LIST_PURCHASES = 2;
  private static final int METHODID_UPDATE_PURCHASE = 3;
  private static final int METHODID_JOIN_PURCHASE = 4;
  private static final int METHODID_LEAVE_PURCHASE = 5;
  private static final int METHODID_CANCEL_PURCHASE = 6;
  private static final int METHODID_COMPLETE_PURCHASE = 7;
  private static final int METHODID_GET_PARTICIPANTS = 8;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_CREATE_PURCHASE:
          serviceImpl.createPurchase((com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse>) responseObserver);
          break;
        case METHODID_GET_PURCHASE:
          serviceImpl.getPurchase((com.gatherbuy.proto.purchases.v1.GetPurchaseRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.GetPurchaseResponse>) responseObserver);
          break;
        case METHODID_LIST_PURCHASES:
          serviceImpl.listPurchases((com.gatherbuy.proto.purchases.v1.ListPurchasesRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.ListPurchasesResponse>) responseObserver);
          break;
        case METHODID_UPDATE_PURCHASE:
          serviceImpl.updatePurchase((com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse>) responseObserver);
          break;
        case METHODID_JOIN_PURCHASE:
          serviceImpl.joinPurchase((com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse>) responseObserver);
          break;
        case METHODID_LEAVE_PURCHASE:
          serviceImpl.leavePurchase((com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse>) responseObserver);
          break;
        case METHODID_CANCEL_PURCHASE:
          serviceImpl.cancelPurchase((com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse>) responseObserver);
          break;
        case METHODID_COMPLETE_PURCHASE:
          serviceImpl.completePurchase((com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse>) responseObserver);
          break;
        case METHODID_GET_PARTICIPANTS:
          serviceImpl.getParticipants((com.gatherbuy.proto.purchases.v1.GetParticipantsRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.purchases.v1.GetParticipantsResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getCreatePurchaseMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.CreatePurchaseRequest,
              com.gatherbuy.proto.purchases.v1.CreatePurchaseResponse>(
                service, METHODID_CREATE_PURCHASE)))
        .addMethod(
          getGetPurchaseMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.GetPurchaseRequest,
              com.gatherbuy.proto.purchases.v1.GetPurchaseResponse>(
                service, METHODID_GET_PURCHASE)))
        .addMethod(
          getListPurchasesMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.ListPurchasesRequest,
              com.gatherbuy.proto.purchases.v1.ListPurchasesResponse>(
                service, METHODID_LIST_PURCHASES)))
        .addMethod(
          getUpdatePurchaseMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.UpdatePurchaseRequest,
              com.gatherbuy.proto.purchases.v1.UpdatePurchaseResponse>(
                service, METHODID_UPDATE_PURCHASE)))
        .addMethod(
          getJoinPurchaseMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.JoinPurchaseRequest,
              com.gatherbuy.proto.purchases.v1.JoinPurchaseResponse>(
                service, METHODID_JOIN_PURCHASE)))
        .addMethod(
          getLeavePurchaseMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.LeavePurchaseRequest,
              com.gatherbuy.proto.purchases.v1.LeavePurchaseResponse>(
                service, METHODID_LEAVE_PURCHASE)))
        .addMethod(
          getCancelPurchaseMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.CancelPurchaseRequest,
              com.gatherbuy.proto.purchases.v1.CancelPurchaseResponse>(
                service, METHODID_CANCEL_PURCHASE)))
        .addMethod(
          getCompletePurchaseMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.CompletePurchaseRequest,
              com.gatherbuy.proto.purchases.v1.CompletePurchaseResponse>(
                service, METHODID_COMPLETE_PURCHASE)))
        .addMethod(
          getGetParticipantsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.purchases.v1.GetParticipantsRequest,
              com.gatherbuy.proto.purchases.v1.GetParticipantsResponse>(
                service, METHODID_GET_PARTICIPANTS)))
        .build();
  }

  private static abstract class PurchaseServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    PurchaseServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.gatherbuy.proto.purchases.v1.PurchasesProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("PurchaseService");
    }
  }

  private static final class PurchaseServiceFileDescriptorSupplier
      extends PurchaseServiceBaseDescriptorSupplier {
    PurchaseServiceFileDescriptorSupplier() {}
  }

  private static final class PurchaseServiceMethodDescriptorSupplier
      extends PurchaseServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    PurchaseServiceMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (PurchaseServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new PurchaseServiceFileDescriptorSupplier())
              .addMethod(getCreatePurchaseMethod())
              .addMethod(getGetPurchaseMethod())
              .addMethod(getListPurchasesMethod())
              .addMethod(getUpdatePurchaseMethod())
              .addMethod(getJoinPurchaseMethod())
              .addMethod(getLeavePurchaseMethod())
              .addMethod(getCancelPurchaseMethod())
              .addMethod(getCompletePurchaseMethod())
              .addMethod(getGetParticipantsMethod())
              .build();
        }
      }
    }
    return result;
  }
}
