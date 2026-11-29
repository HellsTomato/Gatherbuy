package com.gatherbuy.proto.users.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.60.0)",
    comments = "Source: users/v1/users.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class UserServiceGrpc {

  private UserServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "gatherbuy.users.v1.UserService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetCurrentUserRequest,
      com.gatherbuy.proto.users.v1.GetCurrentUserResponse> getGetCurrentUserMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetCurrentUser",
      requestType = com.gatherbuy.proto.users.v1.GetCurrentUserRequest.class,
      responseType = com.gatherbuy.proto.users.v1.GetCurrentUserResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetCurrentUserRequest,
      com.gatherbuy.proto.users.v1.GetCurrentUserResponse> getGetCurrentUserMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetCurrentUserRequest, com.gatherbuy.proto.users.v1.GetCurrentUserResponse> getGetCurrentUserMethod;
    if ((getGetCurrentUserMethod = UserServiceGrpc.getGetCurrentUserMethod) == null) {
      synchronized (UserServiceGrpc.class) {
        if ((getGetCurrentUserMethod = UserServiceGrpc.getGetCurrentUserMethod) == null) {
          UserServiceGrpc.getGetCurrentUserMethod = getGetCurrentUserMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.users.v1.GetCurrentUserRequest, com.gatherbuy.proto.users.v1.GetCurrentUserResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetCurrentUser"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.users.v1.GetCurrentUserRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.users.v1.GetCurrentUserResponse.getDefaultInstance()))
              .setSchemaDescriptor(new UserServiceMethodDescriptorSupplier("GetCurrentUser"))
              .build();
        }
      }
    }
    return getGetCurrentUserMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.UpdateProfileRequest,
      com.gatherbuy.proto.users.v1.UpdateProfileResponse> getUpdateProfileMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateProfile",
      requestType = com.gatherbuy.proto.users.v1.UpdateProfileRequest.class,
      responseType = com.gatherbuy.proto.users.v1.UpdateProfileResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.UpdateProfileRequest,
      com.gatherbuy.proto.users.v1.UpdateProfileResponse> getUpdateProfileMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.UpdateProfileRequest, com.gatherbuy.proto.users.v1.UpdateProfileResponse> getUpdateProfileMethod;
    if ((getUpdateProfileMethod = UserServiceGrpc.getUpdateProfileMethod) == null) {
      synchronized (UserServiceGrpc.class) {
        if ((getUpdateProfileMethod = UserServiceGrpc.getUpdateProfileMethod) == null) {
          UserServiceGrpc.getUpdateProfileMethod = getUpdateProfileMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.users.v1.UpdateProfileRequest, com.gatherbuy.proto.users.v1.UpdateProfileResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateProfile"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.users.v1.UpdateProfileRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.users.v1.UpdateProfileResponse.getDefaultInstance()))
              .setSchemaDescriptor(new UserServiceMethodDescriptorSupplier("UpdateProfile"))
              .build();
        }
      }
    }
    return getUpdateProfileMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest,
      com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse> getGetCreatedPurchasesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetCreatedPurchases",
      requestType = com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest.class,
      responseType = com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest,
      com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse> getGetCreatedPurchasesMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest, com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse> getGetCreatedPurchasesMethod;
    if ((getGetCreatedPurchasesMethod = UserServiceGrpc.getGetCreatedPurchasesMethod) == null) {
      synchronized (UserServiceGrpc.class) {
        if ((getGetCreatedPurchasesMethod = UserServiceGrpc.getGetCreatedPurchasesMethod) == null) {
          UserServiceGrpc.getGetCreatedPurchasesMethod = getGetCreatedPurchasesMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest, com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetCreatedPurchases"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse.getDefaultInstance()))
              .setSchemaDescriptor(new UserServiceMethodDescriptorSupplier("GetCreatedPurchases"))
              .build();
        }
      }
    }
    return getGetCreatedPurchasesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest,
      com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse> getGetJoinedPurchasesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetJoinedPurchases",
      requestType = com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest.class,
      responseType = com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest,
      com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse> getGetJoinedPurchasesMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest, com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse> getGetJoinedPurchasesMethod;
    if ((getGetJoinedPurchasesMethod = UserServiceGrpc.getGetJoinedPurchasesMethod) == null) {
      synchronized (UserServiceGrpc.class) {
        if ((getGetJoinedPurchasesMethod = UserServiceGrpc.getGetJoinedPurchasesMethod) == null) {
          UserServiceGrpc.getGetJoinedPurchasesMethod = getGetJoinedPurchasesMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest, com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetJoinedPurchases"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse.getDefaultInstance()))
              .setSchemaDescriptor(new UserServiceMethodDescriptorSupplier("GetJoinedPurchases"))
              .build();
        }
      }
    }
    return getGetJoinedPurchasesMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static UserServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UserServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<UserServiceStub>() {
        @java.lang.Override
        public UserServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new UserServiceStub(channel, callOptions);
        }
      };
    return UserServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static UserServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UserServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<UserServiceBlockingStub>() {
        @java.lang.Override
        public UserServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new UserServiceBlockingStub(channel, callOptions);
        }
      };
    return UserServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static UserServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<UserServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<UserServiceFutureStub>() {
        @java.lang.Override
        public UserServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new UserServiceFutureStub(channel, callOptions);
        }
      };
    return UserServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void getCurrentUser(com.gatherbuy.proto.users.v1.GetCurrentUserRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetCurrentUserResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetCurrentUserMethod(), responseObserver);
    }

    /**
     */
    default void updateProfile(com.gatherbuy.proto.users.v1.UpdateProfileRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.UpdateProfileResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getUpdateProfileMethod(), responseObserver);
    }

    /**
     */
    default void getCreatedPurchases(com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetCreatedPurchasesMethod(), responseObserver);
    }

    /**
     */
    default void getJoinedPurchases(com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetJoinedPurchasesMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service UserService.
   */
  public static abstract class UserServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return UserServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service UserService.
   */
  public static final class UserServiceStub
      extends io.grpc.stub.AbstractAsyncStub<UserServiceStub> {
    private UserServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UserServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UserServiceStub(channel, callOptions);
    }

    /**
     */
    public void getCurrentUser(com.gatherbuy.proto.users.v1.GetCurrentUserRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetCurrentUserResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetCurrentUserMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void updateProfile(com.gatherbuy.proto.users.v1.UpdateProfileRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.UpdateProfileResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateProfileMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getCreatedPurchases(com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetCreatedPurchasesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getJoinedPurchases(com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetJoinedPurchasesMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service UserService.
   */
  public static final class UserServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<UserServiceBlockingStub> {
    private UserServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UserServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UserServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.gatherbuy.proto.users.v1.GetCurrentUserResponse getCurrentUser(com.gatherbuy.proto.users.v1.GetCurrentUserRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetCurrentUserMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.users.v1.UpdateProfileResponse updateProfile(com.gatherbuy.proto.users.v1.UpdateProfileRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateProfileMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse getCreatedPurchases(com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetCreatedPurchasesMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse getJoinedPurchases(com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetJoinedPurchasesMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service UserService.
   */
  public static final class UserServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<UserServiceFutureStub> {
    private UserServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected UserServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new UserServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.users.v1.GetCurrentUserResponse> getCurrentUser(
        com.gatherbuy.proto.users.v1.GetCurrentUserRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetCurrentUserMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.users.v1.UpdateProfileResponse> updateProfile(
        com.gatherbuy.proto.users.v1.UpdateProfileRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateProfileMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse> getCreatedPurchases(
        com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetCreatedPurchasesMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse> getJoinedPurchases(
        com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetJoinedPurchasesMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_CURRENT_USER = 0;
  private static final int METHODID_UPDATE_PROFILE = 1;
  private static final int METHODID_GET_CREATED_PURCHASES = 2;
  private static final int METHODID_GET_JOINED_PURCHASES = 3;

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
        case METHODID_GET_CURRENT_USER:
          serviceImpl.getCurrentUser((com.gatherbuy.proto.users.v1.GetCurrentUserRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetCurrentUserResponse>) responseObserver);
          break;
        case METHODID_UPDATE_PROFILE:
          serviceImpl.updateProfile((com.gatherbuy.proto.users.v1.UpdateProfileRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.UpdateProfileResponse>) responseObserver);
          break;
        case METHODID_GET_CREATED_PURCHASES:
          serviceImpl.getCreatedPurchases((com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse>) responseObserver);
          break;
        case METHODID_GET_JOINED_PURCHASES:
          serviceImpl.getJoinedPurchases((com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse>) responseObserver);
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
          getGetCurrentUserMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.users.v1.GetCurrentUserRequest,
              com.gatherbuy.proto.users.v1.GetCurrentUserResponse>(
                service, METHODID_GET_CURRENT_USER)))
        .addMethod(
          getUpdateProfileMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.users.v1.UpdateProfileRequest,
              com.gatherbuy.proto.users.v1.UpdateProfileResponse>(
                service, METHODID_UPDATE_PROFILE)))
        .addMethod(
          getGetCreatedPurchasesMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.users.v1.GetCreatedPurchasesRequest,
              com.gatherbuy.proto.users.v1.GetCreatedPurchasesResponse>(
                service, METHODID_GET_CREATED_PURCHASES)))
        .addMethod(
          getGetJoinedPurchasesMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.users.v1.GetJoinedPurchasesRequest,
              com.gatherbuy.proto.users.v1.GetJoinedPurchasesResponse>(
                service, METHODID_GET_JOINED_PURCHASES)))
        .build();
  }

  private static abstract class UserServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    UserServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.gatherbuy.proto.users.v1.UsersProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("UserService");
    }
  }

  private static final class UserServiceFileDescriptorSupplier
      extends UserServiceBaseDescriptorSupplier {
    UserServiceFileDescriptorSupplier() {}
  }

  private static final class UserServiceMethodDescriptorSupplier
      extends UserServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    UserServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (UserServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new UserServiceFileDescriptorSupplier())
              .addMethod(getGetCurrentUserMethod())
              .addMethod(getUpdateProfileMethod())
              .addMethod(getGetCreatedPurchasesMethod())
              .addMethod(getGetJoinedPurchasesMethod())
              .build();
        }
      }
    }
    return result;
  }
}
