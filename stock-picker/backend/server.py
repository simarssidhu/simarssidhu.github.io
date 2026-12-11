"""
StockSage AI — Local REST API Server
Runs on http://127.0.0.1:8000 using Python's built-in ThreadingHTTPServer.
Usage: python server.py
"""

from __future__ import annotations

import json
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse

from ml_pipeline import analyze_ticker

CACHE: dict[str, tuple[float, dict]] = {}
CACHE_TTL_SECONDS = 300  # 5 minutes


class StockAPIHandler(BaseHTTPRequestHandler):
    def _send_json(self, status: int, payload: dict) -> None:
        body = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Methods", "GET, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", "Content-Type")
        self.end_headers()
        self.wfile.write(body)

    def do_OPTIONS(self) -> None:
        self.send_response(204)
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Methods", "GET, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", "Content-Type")
        self.end_headers()

    def do_GET(self) -> None:
        parsed = urlparse(self.path)
        if parsed.path == "/api/health":
            self._send_json(200, {"status": "ok", "engine": "StockSage Python ML Backend"})
            return

        if parsed.path == "/api/analyze":
            params = parse_qs(parsed.query)
            symbol = (params.get("symbol", [""])[0]).strip().upper()
            exchange = (params.get("exchange", ["all"])[0]).strip().upper()

            if not symbol:
                self._send_json(400, {"error": "Missing 'symbol' query parameter."})
                return

            cache_key = f"{symbol}:{exchange}"
            now = time.time()
            if cache_key in CACHE:
                ts, cached_result = CACHE[cache_key]
                if now - ts < CACHE_TTL_SECONDS:
                    self._send_json(200, cached_result)
                    return

            try:
                result = analyze_ticker(symbol, exchange)
                CACHE[cache_key] = (now, result)
                self._send_json(200, result)
            except Exception as exc:
                self._send_json(500, {"error": str(exc)})
            return

        self._send_json(404, {"error": "Not found"})

    def log_message(self, format: str, *args) -> None:
        print(f"[StockSage API] {self.address_string()} - {format % args}")


def main() -> None:
    host, port = "127.0.0.1", 8000
    server = ThreadingHTTPServer((host, port), StockAPIHandler)
    print(f"StockSage AI ML Server listening on http://{host}:{port}")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nShutting down server...")
        server.server_close()


if __name__ == "__main__":
    main()
