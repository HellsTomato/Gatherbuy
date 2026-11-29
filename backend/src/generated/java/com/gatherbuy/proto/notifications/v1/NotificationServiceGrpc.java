package com.gatherbuy.proto.notifications.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.60.0)",
    comments = "Source: notifications/v1/notifications.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class NotificationServiceGrpc {

  private NotificationServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "gatherbuy.notifications.v1.NotificationService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.ListNotificationsRequest,
      com.gatherbuy.proto.notifications.v1.ListNotificationsResponse> getListNotificationsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListNotifications",
      requestType = com.gatherbuy.proto.notifications.v1.ListNotificationsRequest.class,
      responseType = com.gatherbuy.proto.notifications.v1.ListNotificationsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.ListNotificationsRequest,
      com.gatherbuy.proto.notifications.v1.ListNotificationsResponse> getListNotificationsMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.ListNotificationsRequest, com.gatherbuy.proto.notifications.v1.ListNotificationsResponse> getListNotificationsMethod;
    if ((getListNotificationsMethod = NotificationServiceGrpc.getListNotificationsMethod) == null) {
      synchronized (NotificationServiceGrpc.class) {
        if ((getListNotificationsMethod = NotificationServiceGrpc.getListNotificationsMethod) == null) {
          NotificationServiceGrpc.getListNotificationsMethod = getListNotificationsMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.notifications.v1.ListNotificationsRequest, com.gatherbuy.proto.notifications.v1.ListNotificationsResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListNotifications"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.notifications.v1.ListNotificationsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.notifications.v1.ListNotificationsResponse.getDefaultInstance()))
              .setSchemaDescriptor(new NotificationServiceMethodDescriptorSupplier("ListNotifications"))
              .build();
        }
      }
    }
    return getListNotificationsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest,
      com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse> getMarkNotificationReadMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "MarkNotificationRead",
      requestType = com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest.class,
      responseType = com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest,
      com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse> getMarkNotificationReadMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest, com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse> getMarkNotificationReadMethod;
    if ((getMarkNotificationReadMethod = NotificationServiceGrpc.getMarkNotificationReadMethod) == null) {
      synchronized (NotificationServiceGrpc.class) {
        if ((getMarkNotificationReadMethod = NotificationServiceGrpc.getMarkNotificationReadMethod) == null) {
          NotificationServiceGrpc.getMarkNotificationReadMethod = getMarkNotificationReadMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest, com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "MarkNotificationRead"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse.getDefaultInstance()))
              .setSchemaDescriptor(new NotificationServiceMethodDescriptorSupplier("MarkNotificationRead"))
              .build();
        }
      }
    }
    return getMarkNotificationReadMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest,
      com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse> getMarkAllNotificationsReadMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "MarkAllNotificationsRead",
      requestType = com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest.class,
      responseType = com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest,
      com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse> getMarkAllNotificationsReadMethod() {
    io.grpc.MethodDescriptor<com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest, com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse> getMarkAllNotificationsReadMethod;
    if ((getMarkAllNotificationsReadMethod = NotificationServiceGrpc.getMarkAllNotificationsReadMethod) == null) {
      synchronized (NotificationServiceGrpc.class) {
        if ((getMarkAllNotificationsReadMethod = NotificationServiceGrpc.getMarkAllNotificationsReadMethod) == null) {
          NotificationServiceGrpc.getMarkAllNotificationsReadMethod = getMarkAllNotificationsReadMethod =
              io.grpc.MethodDescriptor.<com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest, com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "MarkAllNotificationsRead"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse.getDefaultInstance()))
              .setSchemaDescriptor(new NotificationServiceMethodDescriptorSupplier("MarkAllNotificationsRead"))
              .build();
        }
      }
    }
    return getMarkAllNotificationsReadMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static NotificationServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<NotificationServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<NotificationServiceStub>() {
        @java.lang.Override
        public NotificationServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new NotificationServiceStub(channel, callOptions);
        }
      };
    return NotificationServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static NotificationServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<NotificationServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<NotificationServiceBlockingStub>() {
        @java.lang.Override
        public NotificationServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new NotificationServiceBlockingStub(channel, callOptions);
        }
      };
    return NotificationServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static NotificationServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<NotificationServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<NotificationServiceFutureStub>() {
        @java.lang.Override
        public NotificationServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new NotificationServiceFutureStub(channel, callOptions);
        }
      };
    return NotificationServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void listNotifications(com.gatherbuy.proto.notifications.v1.ListNotificationsRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.ListNotificationsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListNotificationsMethod(), responseObserver);
    }

    /**
     */
    default void markNotificationRead(com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getMarkNotificationReadMethod(), responseObserver);
    }

    /**
     */
    default void markAllNotificationsRead(com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getMarkAllNotificationsReadMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service NotificationService.
   */
  public static abstract class NotificationServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return NotificationServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service NotificationService.
   */
  public static final class NotificationServiceStub
      extends io.grpc.stub.AbstractAsyncStub<NotificationServiceStub> {
    private NotificationServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected NotificationServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new NotificationServiceStub(channel, callOptions);
    }

    /**
     */
    public void listNotifications(com.gatherbuy.proto.notifications.v1.ListNotificationsRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.ListNotificationsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListNotificationsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void markNotificationRead(com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getMarkNotificationReadMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void markAllNotificationsRead(com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest request,
        io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getMarkAllNotificationsReadMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service NotificationService.
   */
  public static final class NotificationServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<NotificationServiceBlockingStub> {
    private NotificationServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected NotificationServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new NotificationServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.gatherbuy.proto.notifications.v1.ListNotificationsResponse listNotifications(com.gatherbuy.proto.notifications.v1.ListNotificationsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListNotificationsMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse markNotificationRead(com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getMarkNotificationReadMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse markAllNotificationsRead(com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getMarkAllNotificationsReadMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service NotificationService.
   */
  public static final class NotificationServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<NotificationServiceFutureStub> {
    private NotificationServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected NotificationServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new NotificationServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.notifications.v1.ListNotificationsResponse> listNotifications(
        com.gatherbuy.proto.notifications.v1.ListNotificationsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListNotificationsMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse> markNotificationRead(
        com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getMarkNotificationReadMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse> markAllNotificationsRead(
        com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getMarkAllNotificationsReadMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_LIST_NOTIFICATIONS = 0;
  private static final int METHODID_MARK_NOTIFICATION_READ = 1;
  private static final int METHODID_MARK_ALL_NOTIFICATIONS_READ = 2;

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
        case METHODID_LIST_NOTIFICATIONS:
          serviceImpl.listNotifications((com.gatherbuy.proto.notifications.v1.ListNotificationsRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.ListNotificationsResponse>) responseObserver);
          break;
        case METHODID_MARK_NOTIFICATION_READ:
          serviceImpl.markNotificationRead((com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse>) responseObserver);
          break;
        case METHODID_MARK_ALL_NOTIFICATIONS_READ:
          serviceImpl.markAllNotificationsRead((com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest) request,
              (io.grpc.stub.StreamObserver<com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse>) responseObserver);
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
          getListNotificationsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.notifications.v1.ListNotificationsRequest,
              com.gatherbuy.proto.notifications.v1.ListNotificationsResponse>(
                service, METHODID_LIST_NOTIFICATIONS)))
        .addMethod(
          getMarkNotificationReadMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.notifications.v1.MarkNotificationReadRequest,
              com.gatherbuy.proto.notifications.v1.MarkNotificationReadResponse>(
                service, METHODID_MARK_NOTIFICATION_READ)))
        .addMethod(
          getMarkAllNotificationsReadMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadRequest,
              com.gatherbuy.proto.notifications.v1.MarkAllNotificationsReadResponse>(
                service, METHODID_MARK_ALL_NOTIFICATIONS_READ)))
        .build();
  }

  private static abstract class NotificationServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    NotificationServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.gatherbuy.proto.notifications.v1.NotificationsProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("NotificationService");
    }
  }

  private static final class NotificationServiceFileDescriptorSupplier
      extends NotificationServiceBaseDescriptorSupplier {
    NotificationServiceFileDescriptorSupplier() {}
  }

  private static final class NotificationServiceMethodDescriptorSupplier
      extends NotificationServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    NotificationServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (NotificationServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new NotificationServiceFileDescriptorSupplier())
              .addMethod(getListNotificationsMethod())
              .addMethod(getMarkNotificationReadMethod())
              .addMethod(getMarkAllNotificationsReadMethod())
              .build();
        }
      }
    }
    return result;
  }
}
