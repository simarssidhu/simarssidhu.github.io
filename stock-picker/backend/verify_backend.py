"""
StockSage AI — Backend Verification & Health Checker
Run: python stock-picker/backend/verify_backend.py
"""

import sys
import traceback

def main() -> int:
    print("1. Checking Python ML dependencies...")
    try:
        import numpy
        import pandas
        import sklearn
        import xgboost
        import yfinance
        print(f"   OK: numpy={numpy.__version__}, pandas={pandas.__version__}, xgboost={xgboost.__version__}, yfinance={yfinance.__version__}")
    except Exception as exc:
        print(f"   FAILED: {exc}")
        return 1

    print("2. Testing live yfinance + ML pipeline on NVDA (NASDAQ)...")
    try:
        from ml_pipeline import analyze_ticker
        res = analyze_ticker("NVDA", "NASDAQ")
        print(f"   OK: {res['symbol']} | Price: {res['currency']}{res['price']} | Signal: {res['signal']} ({res['confidence']}%) | RSI: {res['rsi']}")
    except Exception:
        print("   FAILED:")
        traceback.print_exc()
        return 1

    print("3. Testing live yfinance + ML pipeline on CLS (TSX -> CLS.TO)...")
    try:
        res_cls = analyze_ticker("CLS", "TSX")
        print(f"   OK: {res_cls['symbol']} | Price: {res_cls['currency']}{res_cls['price']} | Signal: {res_cls['signal']} ({res_cls['confidence']}%)")
    except Exception:
        print("   FAILED:")
        traceback.print_exc()
        return 1

    print("\nAll checks passed! Start the API server with:\n  python stock-picker/backend/server.py")
    return 0


if __name__ == "__main__":
    sys.exit(main())
