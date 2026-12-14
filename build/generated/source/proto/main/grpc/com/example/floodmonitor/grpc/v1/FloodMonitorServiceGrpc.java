package com.example.floodmonitor.grpc.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.68.1)",
    comments = "Source: flood_monitor.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class FloodMonitorServiceGrpc {

  private FloodMonitorServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "floodmonitor.v1.FloodMonitorService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListStationsRequest,
      com.example.floodmonitor.grpc.v1.ListStationsResponse> getListStationsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListStations",
      requestType = com.example.floodmonitor.grpc.v1.ListStationsRequest.class,
      responseType = com.example.floodmonitor.grpc.v1.ListStationsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListStationsRequest,
      com.example.floodmonitor.grpc.v1.ListStationsResponse> getListStationsMethod() {
    io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListStationsRequest, com.example.floodmonitor.grpc.v1.ListStationsResponse> getListStationsMethod;
    if ((getListStationsMethod = FloodMonitorServiceGrpc.getListStationsMethod) == null) {
      synchronized (FloodMonitorServiceGrpc.class) {
        if ((getListStationsMethod = FloodMonitorServiceGrpc.getListStationsMethod) == null) {
          FloodMonitorServiceGrpc.getListStationsMethod = getListStationsMethod =
              io.grpc.MethodDescriptor.<com.example.floodmonitor.grpc.v1.ListStationsRequest, com.example.floodmonitor.grpc.v1.ListStationsResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListStations"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.ListStationsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.ListStationsResponse.getDefaultInstance()))
              .setSchemaDescriptor(new FloodMonitorServiceMethodDescriptorSupplier("ListStations"))
              .build();
        }
      }
    }
    return getListStationsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.GetStationRequest,
      com.example.floodmonitor.grpc.v1.Station> getGetStationMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetStation",
      requestType = com.example.floodmonitor.grpc.v1.GetStationRequest.class,
      responseType = com.example.floodmonitor.grpc.v1.Station.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.GetStationRequest,
      com.example.floodmonitor.grpc.v1.Station> getGetStationMethod() {
    io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.GetStationRequest, com.example.floodmonitor.grpc.v1.Station> getGetStationMethod;
    if ((getGetStationMethod = FloodMonitorServiceGrpc.getGetStationMethod) == null) {
      synchronized (FloodMonitorServiceGrpc.class) {
        if ((getGetStationMethod = FloodMonitorServiceGrpc.getGetStationMethod) == null) {
          FloodMonitorServiceGrpc.getGetStationMethod = getGetStationMethod =
              io.grpc.MethodDescriptor.<com.example.floodmonitor.grpc.v1.GetStationRequest, com.example.floodmonitor.grpc.v1.Station>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetStation"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.GetStationRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.Station.getDefaultInstance()))
              .setSchemaDescriptor(new FloodMonitorServiceMethodDescriptorSupplier("GetStation"))
              .build();
        }
      }
    }
    return getGetStationMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest,
      com.example.floodmonitor.grpc.v1.Measurement> getGetLatestMeasurementMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetLatestMeasurement",
      requestType = com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest.class,
      responseType = com.example.floodmonitor.grpc.v1.Measurement.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest,
      com.example.floodmonitor.grpc.v1.Measurement> getGetLatestMeasurementMethod() {
    io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest, com.example.floodmonitor.grpc.v1.Measurement> getGetLatestMeasurementMethod;
    if ((getGetLatestMeasurementMethod = FloodMonitorServiceGrpc.getGetLatestMeasurementMethod) == null) {
      synchronized (FloodMonitorServiceGrpc.class) {
        if ((getGetLatestMeasurementMethod = FloodMonitorServiceGrpc.getGetLatestMeasurementMethod) == null) {
          FloodMonitorServiceGrpc.getGetLatestMeasurementMethod = getGetLatestMeasurementMethod =
              io.grpc.MethodDescriptor.<com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest, com.example.floodmonitor.grpc.v1.Measurement>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetLatestMeasurement"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.Measurement.getDefaultInstance()))
              .setSchemaDescriptor(new FloodMonitorServiceMethodDescriptorSupplier("GetLatestMeasurement"))
              .build();
        }
      }
    }
    return getGetLatestMeasurementMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListMeasurementsRequest,
      com.example.floodmonitor.grpc.v1.ListMeasurementsResponse> getListMeasurementsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListMeasurements",
      requestType = com.example.floodmonitor.grpc.v1.ListMeasurementsRequest.class,
      responseType = com.example.floodmonitor.grpc.v1.ListMeasurementsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListMeasurementsRequest,
      com.example.floodmonitor.grpc.v1.ListMeasurementsResponse> getListMeasurementsMethod() {
    io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListMeasurementsRequest, com.example.floodmonitor.grpc.v1.ListMeasurementsResponse> getListMeasurementsMethod;
    if ((getListMeasurementsMethod = FloodMonitorServiceGrpc.getListMeasurementsMethod) == null) {
      synchronized (FloodMonitorServiceGrpc.class) {
        if ((getListMeasurementsMethod = FloodMonitorServiceGrpc.getListMeasurementsMethod) == null) {
          FloodMonitorServiceGrpc.getListMeasurementsMethod = getListMeasurementsMethod =
              io.grpc.MethodDescriptor.<com.example.floodmonitor.grpc.v1.ListMeasurementsRequest, com.example.floodmonitor.grpc.v1.ListMeasurementsResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListMeasurements"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.ListMeasurementsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.ListMeasurementsResponse.getDefaultInstance()))
              .setSchemaDescriptor(new FloodMonitorServiceMethodDescriptorSupplier("ListMeasurements"))
              .build();
        }
      }
    }
    return getListMeasurementsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListAlertsRequest,
      com.example.floodmonitor.grpc.v1.ListAlertsResponse> getListAlertsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListAlerts",
      requestType = com.example.floodmonitor.grpc.v1.ListAlertsRequest.class,
      responseType = com.example.floodmonitor.grpc.v1.ListAlertsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListAlertsRequest,
      com.example.floodmonitor.grpc.v1.ListAlertsResponse> getListAlertsMethod() {
    io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.ListAlertsRequest, com.example.floodmonitor.grpc.v1.ListAlertsResponse> getListAlertsMethod;
    if ((getListAlertsMethod = FloodMonitorServiceGrpc.getListAlertsMethod) == null) {
      synchronized (FloodMonitorServiceGrpc.class) {
        if ((getListAlertsMethod = FloodMonitorServiceGrpc.getListAlertsMethod) == null) {
          FloodMonitorServiceGrpc.getListAlertsMethod = getListAlertsMethod =
              io.grpc.MethodDescriptor.<com.example.floodmonitor.grpc.v1.ListAlertsRequest, com.example.floodmonitor.grpc.v1.ListAlertsResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListAlerts"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.ListAlertsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.ListAlertsResponse.getDefaultInstance()))
              .setSchemaDescriptor(new FloodMonitorServiceMethodDescriptorSupplier("ListAlerts"))
              .build();
        }
      }
    }
    return getListAlertsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest,
      com.example.floodmonitor.grpc.v1.Measurement> getSubscribeMeasurementsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SubscribeMeasurements",
      requestType = com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest.class,
      responseType = com.example.floodmonitor.grpc.v1.Measurement.class,
      methodType = io.grpc.MethodDescriptor.MethodType.SERVER_STREAMING)
  public static io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest,
      com.example.floodmonitor.grpc.v1.Measurement> getSubscribeMeasurementsMethod() {
    io.grpc.MethodDescriptor<com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest, com.example.floodmonitor.grpc.v1.Measurement> getSubscribeMeasurementsMethod;
    if ((getSubscribeMeasurementsMethod = FloodMonitorServiceGrpc.getSubscribeMeasurementsMethod) == null) {
      synchronized (FloodMonitorServiceGrpc.class) {
        if ((getSubscribeMeasurementsMethod = FloodMonitorServiceGrpc.getSubscribeMeasurementsMethod) == null) {
          FloodMonitorServiceGrpc.getSubscribeMeasurementsMethod = getSubscribeMeasurementsMethod =
              io.grpc.MethodDescriptor.<com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest, com.example.floodmonitor.grpc.v1.Measurement>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.SERVER_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SubscribeMeasurements"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.example.floodmonitor.grpc.v1.Measurement.getDefaultInstance()))
              .setSchemaDescriptor(new FloodMonitorServiceMethodDescriptorSupplier("SubscribeMeasurements"))
              .build();
        }
      }
    }
    return getSubscribeMeasurementsMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static FloodMonitorServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<FloodMonitorServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<FloodMonitorServiceStub>() {
        @java.lang.Override
        public FloodMonitorServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new FloodMonitorServiceStub(channel, callOptions);
        }
      };
    return FloodMonitorServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static FloodMonitorServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<FloodMonitorServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<FloodMonitorServiceBlockingStub>() {
        @java.lang.Override
        public FloodMonitorServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new FloodMonitorServiceBlockingStub(channel, callOptions);
        }
      };
    return FloodMonitorServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static FloodMonitorServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<FloodMonitorServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<FloodMonitorServiceFutureStub>() {
        @java.lang.Override
        public FloodMonitorServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new FloodMonitorServiceFutureStub(channel, callOptions);
        }
      };
    return FloodMonitorServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void listStations(com.example.floodmonitor.grpc.v1.ListStationsRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListStationsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListStationsMethod(), responseObserver);
    }

    /**
     */
    default void getStation(com.example.floodmonitor.grpc.v1.GetStationRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Station> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetStationMethod(), responseObserver);
    }

    /**
     */
    default void getLatestMeasurement(com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Measurement> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetLatestMeasurementMethod(), responseObserver);
    }

    /**
     */
    default void listMeasurements(com.example.floodmonitor.grpc.v1.ListMeasurementsRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListMeasurementsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListMeasurementsMethod(), responseObserver);
    }

    /**
     */
    default void listAlerts(com.example.floodmonitor.grpc.v1.ListAlertsRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListAlertsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListAlertsMethod(), responseObserver);
    }

    /**
     */
    default void subscribeMeasurements(com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Measurement> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSubscribeMeasurementsMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service FloodMonitorService.
   */
  public static abstract class FloodMonitorServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return FloodMonitorServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service FloodMonitorService.
   */
  public static final class FloodMonitorServiceStub
      extends io.grpc.stub.AbstractAsyncStub<FloodMonitorServiceStub> {
    private FloodMonitorServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected FloodMonitorServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new FloodMonitorServiceStub(channel, callOptions);
    }

    /**
     */
    public void listStations(com.example.floodmonitor.grpc.v1.ListStationsRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListStationsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListStationsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getStation(com.example.floodmonitor.grpc.v1.GetStationRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Station> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetStationMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getLatestMeasurement(com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Measurement> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetLatestMeasurementMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void listMeasurements(com.example.floodmonitor.grpc.v1.ListMeasurementsRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListMeasurementsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListMeasurementsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void listAlerts(com.example.floodmonitor.grpc.v1.ListAlertsRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListAlertsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListAlertsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void subscribeMeasurements(com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest request,
        io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Measurement> responseObserver) {
      io.grpc.stub.ClientCalls.asyncServerStreamingCall(
          getChannel().newCall(getSubscribeMeasurementsMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service FloodMonitorService.
   */
  public static final class FloodMonitorServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<FloodMonitorServiceBlockingStub> {
    private FloodMonitorServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected FloodMonitorServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new FloodMonitorServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.example.floodmonitor.grpc.v1.ListStationsResponse listStations(com.example.floodmonitor.grpc.v1.ListStationsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListStationsMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.example.floodmonitor.grpc.v1.Station getStation(com.example.floodmonitor.grpc.v1.GetStationRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetStationMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.example.floodmonitor.grpc.v1.Measurement getLatestMeasurement(com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetLatestMeasurementMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.example.floodmonitor.grpc.v1.ListMeasurementsResponse listMeasurements(com.example.floodmonitor.grpc.v1.ListMeasurementsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListMeasurementsMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.example.floodmonitor.grpc.v1.ListAlertsResponse listAlerts(com.example.floodmonitor.grpc.v1.ListAlertsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListAlertsMethod(), getCallOptions(), request);
    }

    /**
     */
    public java.util.Iterator<com.example.floodmonitor.grpc.v1.Measurement> subscribeMeasurements(
        com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest request) {
      return io.grpc.stub.ClientCalls.blockingServerStreamingCall(
          getChannel(), getSubscribeMeasurementsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service FloodMonitorService.
   */
  public static final class FloodMonitorServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<FloodMonitorServiceFutureStub> {
    private FloodMonitorServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected FloodMonitorServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new FloodMonitorServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.example.floodmonitor.grpc.v1.ListStationsResponse> listStations(
        com.example.floodmonitor.grpc.v1.ListStationsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListStationsMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.example.floodmonitor.grpc.v1.Station> getStation(
        com.example.floodmonitor.grpc.v1.GetStationRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetStationMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.example.floodmonitor.grpc.v1.Measurement> getLatestMeasurement(
        com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetLatestMeasurementMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.example.floodmonitor.grpc.v1.ListMeasurementsResponse> listMeasurements(
        com.example.floodmonitor.grpc.v1.ListMeasurementsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListMeasurementsMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.example.floodmonitor.grpc.v1.ListAlertsResponse> listAlerts(
        com.example.floodmonitor.grpc.v1.ListAlertsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListAlertsMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_LIST_STATIONS = 0;
  private static final int METHODID_GET_STATION = 1;
  private static final int METHODID_GET_LATEST_MEASUREMENT = 2;
  private static final int METHODID_LIST_MEASUREMENTS = 3;
  private static final int METHODID_LIST_ALERTS = 4;
  private static final int METHODID_SUBSCRIBE_MEASUREMENTS = 5;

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
        case METHODID_LIST_STATIONS:
          serviceImpl.listStations((com.example.floodmonitor.grpc.v1.ListStationsRequest) request,
              (io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListStationsResponse>) responseObserver);
          break;
        case METHODID_GET_STATION:
          serviceImpl.getStation((com.example.floodmonitor.grpc.v1.GetStationRequest) request,
              (io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Station>) responseObserver);
          break;
        case METHODID_GET_LATEST_MEASUREMENT:
          serviceImpl.getLatestMeasurement((com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest) request,
              (io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Measurement>) responseObserver);
          break;
        case METHODID_LIST_MEASUREMENTS:
          serviceImpl.listMeasurements((com.example.floodmonitor.grpc.v1.ListMeasurementsRequest) request,
              (io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListMeasurementsResponse>) responseObserver);
          break;
        case METHODID_LIST_ALERTS:
          serviceImpl.listAlerts((com.example.floodmonitor.grpc.v1.ListAlertsRequest) request,
              (io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.ListAlertsResponse>) responseObserver);
          break;
        case METHODID_SUBSCRIBE_MEASUREMENTS:
          serviceImpl.subscribeMeasurements((com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest) request,
              (io.grpc.stub.StreamObserver<com.example.floodmonitor.grpc.v1.Measurement>) responseObserver);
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
          getListStationsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.example.floodmonitor.grpc.v1.ListStationsRequest,
              com.example.floodmonitor.grpc.v1.ListStationsResponse>(
                service, METHODID_LIST_STATIONS)))
        .addMethod(
          getGetStationMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.example.floodmonitor.grpc.v1.GetStationRequest,
              com.example.floodmonitor.grpc.v1.Station>(
                service, METHODID_GET_STATION)))
        .addMethod(
          getGetLatestMeasurementMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.example.floodmonitor.grpc.v1.GetLatestMeasurementRequest,
              com.example.floodmonitor.grpc.v1.Measurement>(
                service, METHODID_GET_LATEST_MEASUREMENT)))
        .addMethod(
          getListMeasurementsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.example.floodmonitor.grpc.v1.ListMeasurementsRequest,
              com.example.floodmonitor.grpc.v1.ListMeasurementsResponse>(
                service, METHODID_LIST_MEASUREMENTS)))
        .addMethod(
          getListAlertsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.example.floodmonitor.grpc.v1.ListAlertsRequest,
              com.example.floodmonitor.grpc.v1.ListAlertsResponse>(
                service, METHODID_LIST_ALERTS)))
        .addMethod(
          getSubscribeMeasurementsMethod(),
          io.grpc.stub.ServerCalls.asyncServerStreamingCall(
            new MethodHandlers<
              com.example.floodmonitor.grpc.v1.SubscribeMeasurementsRequest,
              com.example.floodmonitor.grpc.v1.Measurement>(
                service, METHODID_SUBSCRIBE_MEASUREMENTS)))
        .build();
  }

  private static abstract class FloodMonitorServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    FloodMonitorServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.example.floodmonitor.grpc.v1.FloodMonitorProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("FloodMonitorService");
    }
  }

  private static final class FloodMonitorServiceFileDescriptorSupplier
      extends FloodMonitorServiceBaseDescriptorSupplier {
    FloodMonitorServiceFileDescriptorSupplier() {}
  }

  private static final class FloodMonitorServiceMethodDescriptorSupplier
      extends FloodMonitorServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    FloodMonitorServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (FloodMonitorServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new FloodMonitorServiceFileDescriptorSupplier())
              .addMethod(getListStationsMethod())
              .addMethod(getGetStationMethod())
              .addMethod(getGetLatestMeasurementMethod())
              .addMethod(getListMeasurementsMethod())
              .addMethod(getListAlertsMethod())
              .addMethod(getSubscribeMeasurementsMethod())
              .build();
        }
      }
    }
    return result;
  }
}
