import argparse
import asyncio
import sys
import grpc

import flood_monitor_pb2 as pb2
import flood_monitor_pb2_grpc as pb2_grpc


def print_rpc_error(err: grpc.RpcError) -> None:
    code = err.code().name if hasattr(err, "code") and err.code() else "UNKNOWN"
    details = err.details() if hasattr(err, "details") else str(err)
    print(f"[gRPC Fehler {code}]: {details}", file=sys.stderr)


def format_measurement(m: pb2.Measurement) -> str:
    ts = m.timestamp.ToJsonString() if m.HasField("timestamp") else "n/a"
    return (
        f"Station={m.station_id} | Zeit={ts} | Wasser={m.water_level} cm | "
        f"Durchfluss={m.flow_rate} m³/s | Regen={m.rainfall} mm/h | "
        f"Akku={m.battery_level}% | Status={pb2.StationStatus.Name(m.status)} | "
        f"Warnstufe={pb2.WarningLevel.Name(m.warning_level)}"
    )


async def stream_measurements(target: str, station_id: str, warning_level: str | None, timeout: float | None) -> None:
    async with grpc.aio.insecure_channel(target) as async_channel:
        stub = pb2_grpc.FloodMonitorServiceStub(async_channel)
        req_kwargs = {"station_id": station_id}
        if warning_level:
            req_kwargs["warning_level"] = pb2.WarningLevel.Value(warning_level)

        request = pb2.SubscribeMeasurementsRequest(**req_kwargs)
        print(f"Live-Stream für {station_id} gestartet (Enter drücken zum Abbrechen)...")

        async def consume() -> None:
            async for m in stub.SubscribeMeasurements(request, timeout=timeout):
                print(format_measurement(m))

        consumer_task = asyncio.create_task(consume())
        loop = asyncio.get_running_loop()
        stop_task = loop.run_in_executor(None, sys.stdin.readline)

        done, pending = await asyncio.wait(
            {consumer_task, stop_task}, return_when=asyncio.FIRST_COMPLETED
        )

        if consumer_task in pending:
            consumer_task.cancel()
            try:
                await consumer_task
            except asyncio.CancelledError:
                print("Subscription sauber beendet.")
            except grpc.RpcError as err:
                print_rpc_error(err)
        elif consumer_task.exception():
            exc = consumer_task.exception()
            if isinstance(exc, grpc.RpcError):
                print_rpc_error(exc)


def main() -> None:
    parser = argparse.ArgumentParser(description="FloodMonitor gRPC CLI Client")
    parser.add_argument("--target", default="localhost:9090", help="gRPC Server Adresse (host:port)")
    parser.add_argument("--timeout", type=float, default=5.0, help="Deadline in Sekunden für Unary RPCs")

    sub = parser.add_subparsers(dest="command", required=True)
    p_list = sub.add_parser("stations")
    p_list.add_argument("--river")
    p_list.add_argument("--active", choices=["true", "false"])
    p_list.add_argument("--level")

    p_get = sub.add_parser("station")
    p_get.add_argument("station_id")

    p_latest = sub.add_parser("latest")
    p_latest.add_argument("station_id")

    p_hist = sub.add_parser("history")
    p_hist.add_argument("station_id")
    p_hist.add_argument("--limit", type=int)
    p_hist.add_argument("--level")

    p_alerts = sub.add_parser("alerts")
    p_alerts.add_argument("--river")
    p_alerts.add_argument("--level")

    p_sub = sub.add_parser("subscribe")
    p_sub.add_argument("station_id")
    p_sub.add_argument("--level")
    p_sub.add_argument("--stream-timeout", type=float)

    args = parser.parse_args()

    if args.command == "subscribe":
        asyncio.run(stream_measurements(args.target, args.station_id, args.level, args.stream_timeout))
        return

    with grpc.insecure_channel(args.target) as channel:
        stub = pb2_grpc.FloodMonitorServiceStub(channel)
        try:
            if args.command == "stations":
                kw = {}
                if args.river:
                    kw["river"] = args.river
                if args.active is not None:
                    kw["is_active"] = args.active == "true"
                if args.level:
                    kw["warning_level"] = pb2.WarningLevel.Value(args.level)
                resp = stub.ListStations(pb2.ListStationsRequest(**kw), timeout=args.timeout)
                for s in resp.stations:
                    print(f"{s.id} | {s.name} | {s.river} | active={s.is_active} | {pb2.WarningLevel.Name(s.current_warning_level)}")

            elif args.command == "station":
                s = stub.GetStation(pb2.GetStationRequest(station_id=args.station_id), timeout=args.timeout)
                print(f"{s.id}: {s.name} ({s.river}) warn={s.warning_water_level} crit={s.critical_water_level}")

            elif args.command == "latest":
                m = stub.GetLatestMeasurement(pb2.GetLatestMeasurementRequest(station_id=args.station_id), timeout=args.timeout)
                print(format_measurement(m))

            elif args.command == "history":
                kw = {"station_id": args.station_id}
                if args.limit is not None:
                    kw["limit"] = args.limit
                if args.level:
                    kw["warning_level"] = pb2.WarningLevel.Value(args.level)
                resp = stub.ListMeasurements(pb2.ListMeasurementsRequest(**kw), timeout=args.timeout)
                for m in resp.measurements:
                    print(format_measurement(m))

            elif args.command == "alerts":
                kw = {}
                if args.river:
                    kw["river"] = args.river
                if args.level:
                    kw["warning_level"] = pb2.WarningLevel.Value(args.level)
                resp = stub.ListAlerts(pb2.ListAlertsRequest(**kw), timeout=args.timeout)
                for m in resp.alerts:
                    print(format_measurement(m))

        except grpc.RpcError as err:
            print_rpc_error(err)
            sys.exit(1)


if __name__ == "__main__":
    main()