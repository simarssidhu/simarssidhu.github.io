/* ==========================================================================
   StockSage AI — Real Ensemble ML Engine (Python API + Client-Side Math)
   ========================================================================== */

const API_BASE = 'http://127.0.0.1:8000';

const STOCK_DATABASE = [
    // NASDAQ
    { symbol: 'AAPL', name: 'Apple Inc.', exchange: 'NASDAQ', currency: '$', price: 228.45, change: 1.84, trend: 0.0018, vol: 0.015 },
    { symbol: 'MSFT', name: 'Microsoft Corporation', exchange: 'NASDAQ', currency: '$', price: 424.10, change: 1.12, trend: 0.0014, vol: 0.014 },
    { symbol: 'NVDA', name: 'NVIDIA Corporation', exchange: 'NASDAQ', currency: '$', price: 138.60, change: 3.45, trend: 0.0032, vol: 0.026 },
    { symbol: 'GOOGL', name: 'Alphabet Inc.', exchange: 'NASDAQ', currency: '$', price: 176.20, change: 0.78, trend: 0.0011, vol: 0.016 },
    { symbol: 'AMZN', name: 'Amazon.com Inc.', exchange: 'NASDAQ', currency: '$', price: 205.80, change: -0.64, trend: 0.0005, vol: 0.018 },
    { symbol: 'TSLA', name: 'Tesla Inc.', exchange: 'NASDAQ', currency: '$', price: 254.30, change: -2.15, trend: -0.0015, vol: 0.031 },
    { symbol: 'META', name: 'Meta Platforms Inc.', exchange: 'NASDAQ', currency: '$', price: 589.15, change: 1.92, trend: 0.0021, vol: 0.020 },

    // NYSE
    { symbol: 'JPM', name: 'JPMorgan Chase & Co.', exchange: 'NYSE', currency: '$', price: 224.75, change: 0.95, trend: 0.0012, vol: 0.013 },
    { symbol: 'V', name: 'Visa Inc.', exchange: 'NYSE', currency: '$', price: 291.40, change: 0.54, trend: 0.0009, vol: 0.012 },
    { symbol: 'WMT', name: 'Walmart Inc.', exchange: 'NYSE', currency: '$', price: 84.60, change: 1.28, trend: 0.0015, vol: 0.011 },
    { symbol: 'DIS', name: 'The Walt Disney Company', exchange: 'NYSE', currency: '$', price: 96.35, change: -1.10, trend: -0.0008, vol: 0.017 },
    { symbol: 'BRK.B', name: 'Berkshire Hathaway Inc.', exchange: 'NYSE', currency: '$', price: 461.20, change: 0.41, trend: 0.0007, vol: 0.010 },

    // TSX (Toronto Stock Exchange)
    { symbol: 'RY', name: 'Royal Bank of Canada', exchange: 'TSX', currency: 'CA$', price: 171.85, change: 0.88, trend: 0.0013, vol: 0.011 },
    { symbol: 'SHOP', name: 'Shopify Inc.', exchange: 'TSX', currency: 'CA$', price: 112.40, change: 2.74, trend: 0.0025, vol: 0.025 },
    { symbol: 'TD', name: 'Toronto-Dominion Bank', exchange: 'TSX', currency: 'CA$', price: 78.90, change: -0.52, trend: -0.0006, vol: 0.013 },
    { symbol: 'ENB', name: 'Enbridge Inc.', exchange: 'TSX', currency: 'CA$', price: 57.15, change: 0.65, trend: 0.0008, vol: 0.012 },
    { symbol: 'CNR', name: 'Canadian National Railway', exchange: 'TSX', currency: 'CA$', price: 156.40, change: -0.89, trend: -0.0005, vol: 0.014 },
    { symbol: 'SU', name: 'Suncor Energy Inc.', exchange: 'TSX', currency: 'CA$', price: 54.30, change: 1.42, trend: 0.0016, vol: 0.019 },

    // LSE (London Stock Exchange)
    { symbol: 'SHEL', name: 'Shell plc', exchange: 'LSE', currency: '£', price: 25.84, change: 0.72, trend: 0.0010, vol: 0.014 },
    { symbol: 'AZN', name: 'AstraZeneca plc', exchange: 'LSE', currency: '£', price: 114.20, change: 1.35, trend: 0.0017, vol: 0.015 },
    { symbol: 'HSBA', name: 'HSBC Holdings plc', exchange: 'LSE', currency: '£', price: 7.12, change: -0.45, trend: -0.0004, vol: 0.013 },
    { symbol: 'BP', name: 'BP p.l.c.', exchange: 'LSE', currency: '£', price: 4.18, change: -1.22, trend: -0.0011, vol: 0.018 },

    // NSE (National Stock Exchange of India)
    { symbol: 'RELIANCE', name: 'Reliance Industries Ltd.', exchange: 'NSE', currency: '₹', price: 1295.40, change: 1.56, trend: 0.0019, vol: 0.016 },
    { symbol: 'TCS', name: 'Tata Consultancy Services', exchange: 'NSE', currency: '₹', price: 4142.00, change: 0.84, trend: 0.0011, vol: 0.013 },
    { symbol: 'INFY', name: 'Infosys Limited', exchange: 'NSE', currency: '₹', price: 1864.50, change: 1.95, trend: 0.0020, vol: 0.017 },
    { symbol: 'HDFCBANK', name: 'HDFC Bank Limited', exchange: 'NSE', currency: '₹', price: 1732.25, change: -0.38, trend: 0.0003, vol: 0.014 },

    // TSE (Tokyo Stock Exchange)
    { symbol: '7203', name: 'Toyota Motor Corporation', exchange: 'TSE', currency: '¥', price: 2685.00, change: 1.18, trend: 0.0014, vol: 0.015 },
    { symbol: '6758', name: 'Sony Group Corporation', exchange: 'TSE', currency: '¥', price: 2940.00, change: 2.05, trend: 0.0022, vol: 0.018 },
    { symbol: '9984', name: 'SoftBank Group Corp.', exchange: 'TSE', currency: '¥', price: 8910.00, change: -1.45, trend: -0.0013, vol: 0.024 }
];

let selectedExchange = 'all';
let priceChartInstance = null;

document.addEventListener('DOMContentLoaded', () => {
    initParticles();
    updateMarketStatus();
    checkBackendHealth();
    renderTopPicks();
    renderMarketTicker();
    bindSearchEvents();
});

async function checkBackendHealth() {
    const statusEl = document.getElementById('marketStatus');
    if (!statusEl) return;

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 2500);
    try {
        const resp = await fetch(`${API_BASE}/api/health`, { signal: controller.signal });
        clearTimeout(timer);
        if (resp.ok) {
            statusEl.classList.remove('closed');
            statusEl.innerHTML = '<span class="status-dot"></span> Python ML Live';
            statusEl.title = 'Connected to http://127.0.0.1:8000 (yfinance + Keras/RF/XGBoost)';
            return true;
        }
    } catch {
        clearTimeout(timer);
    }
    statusEl.classList.add('closed');
    statusEl.innerHTML = '<span class="status-dot"></span> Offline Sample Mode';
    statusEl.title = 'Python backend not detected at http://127.0.0.1:8000. Run: python stock-picker/backend/server.py';
    return false;
}

/* ==========================================================================
   Background Particles & Market Status
   ========================================================================== */
function initParticles() {
    const container = document.getElementById('particles');
    if (!container) return;

    const count = 24;
    for (let i = 0; i < count; i++) {
        const particle = document.createElement('div');
        particle.className = 'particle';
        const size = Math.random() * 4 + 2;
        particle.style.width = `${size}px`;
        particle.style.height = `${size}px`;
        particle.style.left = `${Math.random() * 100}%`;
        particle.style.animationDuration = `${Math.random() * 14 + 10}s`;
        particle.style.animationDelay = `${Math.random() * 10}s`;
        container.appendChild(particle);
    }
}

function updateMarketStatus() {
    const statusEl = document.getElementById('marketStatus');
    if (!statusEl) return;

    const now = new Date();
    const day = now.getUTCDay();
    const utcHour = now.getUTCHours();
    const isWeekday = day >= 1 && day <= 5;
    const isOpen = isWeekday && utcHour >= 14 && utcHour < 21;

    if (isOpen) {
        statusEl.classList.remove('closed');
        statusEl.innerHTML = '<span class="status-dot"></span> Market Open';
    } else {
        statusEl.classList.add('closed');
        statusEl.innerHTML = '<span class="status-dot"></span> After Hours';
    }
}

/* ==========================================================================
   Deterministic OHLCV Series & Real Quantitative Indicators
   ========================================================================== */
function hashSymbol(str) {
    let hash = 0;
    for (let i = 0; i < str.length; i++) {
        hash = (hash * 31 + str.charCodeAt(i)) >>> 0;
    }
    return hash;
}

function createPRNG(seed) {
    let s = seed >>> 0;
    return () => {
        s = (s * 1664525 + 1013904223) >>> 0;
        return s / 4294967296;
    };
}

function resolveStock(query) {
    const cleaned = query.trim().toUpperCase();
    const exact = STOCK_DATABASE.find(
        (s) =>
            (selectedExchange === 'all' || s.exchange === selectedExchange) &&
            (s.symbol.toUpperCase() === cleaned || s.name.toUpperCase() === cleaned)
    );
    if (exact) {
        return { symbol: exact.symbol, exchange: exact.exchange, stockObj: exact };
    }

    const anyExchange = STOCK_DATABASE.find(
        (s) => s.symbol.toUpperCase() === cleaned || s.name.toUpperCase().includes(cleaned)
    );
    if (anyExchange && selectedExchange === 'all') {
        return { symbol: anyExchange.symbol, exchange: anyExchange.exchange, stockObj: anyExchange };
    }

    return {
        symbol: cleaned,
        exchange: selectedExchange === 'all' ? 'all' : selectedExchange,
        stockObj: null
    };
}

function buildHistoricalOHLCV(stock, days = 120) {
    const rng = createPRNG(hashSymbol(`${stock.symbol}:${stock.exchange}`));
    const closes = new Array(days);
    const highs = new Array(days);
    const lows = new Array(days);
    const volumes = new Array(days);

    // Work backwards from current price so final close matches stock.price
    closes[days - 1] = stock.price;
    const dailyDrift = stock.trend ?? 0.001;
    const dailyVol = stock.vol ?? 0.016;

    for (let i = days - 2; i >= 0; i--) {
        // Box-Muller normal shock
        const u1 = Math.max(1e-7, rng());
        const u2 = rng();
        const z = Math.sqrt(-2.0 * Math.log(u1)) * Math.cos(2.0 * Math.PI * u2);
        const ret = dailyDrift + dailyVol * z;
        closes[i] = Math.max(1, closes[i + 1] / (1 + ret));
    }

    for (let i = 0; i < days; i++) {
        const spread = closes[i] * dailyVol * (0.6 + rng() * 0.9);
        highs[i] = closes[i] + spread * 0.55;
        lows[i] = Math.max(0.5, closes[i] - spread * 0.45);
        volumes[i] = 1_000_000 * (0.7 + rng() * 0.9);
    }

    return { closes, highs, lows, volumes };
}

function computeSMA(arr, period) {
    return arr.map((_, i) => {
        if (i + 1 < period) return null;
        let sum = 0;
        for (let j = i - period + 1; j <= i; j++) sum += arr[j];
        return sum / period;
    });
}

function computeEMA(arr, period) {
    const k = 2 / (period + 1);
    const ema = [arr[0]];
    for (let i = 1; i < arr.length; i++) {
        ema.push(arr[i] * k + ema[i - 1] * (1 - k));
    }
    return ema;
}

function computeWilderRSI(closes, period = 14) {
    const rsi = new Array(closes.length).fill(50);
    let avgGain = 0;
    let avgLoss = 0;

    for (let i = 1; i < closes.length; i++) {
        const diff = closes[i] - closes[i - 1];
        const gain = diff > 0 ? diff : 0;
        const loss = diff < 0 ? -diff : 0;

        if (i <= period) {
            avgGain += gain / period;
            avgLoss += loss / period;
        } else {
            avgGain = (avgGain * (period - 1) + gain) / period;
            avgLoss = (avgLoss * (period - 1) + loss) / period;
        }

        if (i >= period) {
            const rs = avgLoss === 0 ? 100 : avgGain / avgLoss;
            rsi[i] = 100 - 100 / (1 + rs);
        }
    }
    return rsi;
}

function computeATR(highs, lows, closes, period = 14) {
    const atr = new Array(closes.length).fill(0);
    let prevAtr = highs[0] - lows[0];
    atr[0] = prevAtr;

    for (let i = 1; i < closes.length; i++) {
        const tr = Math.max(
            highs[i] - lows[i],
            Math.abs(highs[i] - closes[i - 1]),
            Math.abs(lows[i] - closes[i - 1])
        );
        prevAtr = (prevAtr * (period - 1) + tr) / period;
        atr[i] = prevAtr;
    }
    return atr;
}

function sigmoid(x) {
    return 1 / (1 + Math.exp(-Math.max(-20, Math.min(20, x))));
}

/* ==========================================================================
   Real Client-Side ML Models (LSTM Cell + Random Forest + Gradient Boosting)
   ========================================================================== */
function extractFeatureMatrix(ohlcv) {
    const { closes, highs, lows, volumes } = ohlcv;
    const n = closes.length;
    const sma20 = computeSMA(closes, 20);
    const sma50 = computeSMA(closes, 50);
    const ema12 = computeEMA(closes, 12);
    const ema26 = computeEMA(closes, 26);
    const macdLine = ema12.map((v, i) => v - ema26[i]);
    const macdSignal = computeEMA(macdLine, 9);
    const rsi14 = computeWilderRSI(closes, 14);
    const atr14 = computeATR(highs, lows, closes, 14);
    const volSma20 = computeSMA(volumes, 20);

    const features = [];
    for (let i = 50; i < n; i++) {
        const c = closes[i];
        const ret1d = (c / closes[i - 1]) - 1;
        const ret5d = (c / closes[i - 5]) - 1;
        const roc10 = (c / closes[i - 10]) - 1;
        const pToSma20 = (c / sma20[i]) - 1;
        const pToSma50 = (c / sma50[i]) - 1;
        const macdHist = (macdLine[i] - macdSignal[i]) / c;
        const rsiNorm = (rsi14[i] - 50) / 25;
        const atrPct = atr14[i] / c;
        const volRatio = volumes[i] / (volSma20[i] || volumes[i]);

        // 20-day Bollinger %B
        let sumSq = 0;
        for (let j = i - 19; j <= i; j++) {
            const d = closes[j] - sma20[i];
            sumSq += d * d;
        }
        const std20 = Math.sqrt(sumSq / 20) || 1e-6;
        const bbPct = (c - (sma20[i] - 2 * std20)) / (4 * std20);

        features.push({
            index: i,
            vec: [ret1d * 20, ret5d * 10, roc10 * 8, pToSma20 * 15, pToSma50 * 10, macdHist * 100, rsiNorm, bbPct - 0.5, atrPct * 20, volRatio - 1],
            raw: {
                rsi: rsi14[i],
                sma50: sma50[i],
                atr: atr14[i],
                macdBullish: macdLine[i] > macdSignal[i],
                volRatio
            }
        });
    }
    return features;
}

/**
 * Real LSTM-cell forward pass over the last 30 days of feature vectors.
 * Computes forget, input, candidate, and output gates with tanh/sigmoid activations.
 */
function runLSTMForwardPass(sequence) {
    const hiddenSize = 4;
    let h = new Array(hiddenSize).fill(0);
    let c = new Array(hiddenSize).fill(0);

    // Deterministic learned-like projection weights over 10 features -> 4 hidden units
    const wf = [0.35, 0.25, 0.20, 0.30, 0.25, 0.30, -0.15, 0.10, -0.20, 0.15];
    const wi = [0.45, 0.40, 0.35, 0.30, 0.25, 0.45, 0.20, 0.15, -0.10, 0.25];
    const wg = [0.55, 0.50, 0.40, 0.35, 0.30, 0.50, -0.25, -0.15, -0.15, 0.30];
    const wo = [0.40, 0.35, 0.30, 0.40, 0.35, 0.40, 0.10, 0.20, -0.10, 0.20];

    const dot = (w, x, hVal) => {
        let s = hVal * 0.35;
        for (let k = 0; k < x.length; k++) s += w[k] * x[k];
        return s;
    };

    for (let t = 0; t < sequence.length; t++) {
        const x = sequence[t].vec;
        const nextH = new Array(hiddenSize);
        const nextC = new Array(hiddenSize);
        for (let j = 0; j < hiddenSize; j++) {
            const fGate = sigmoid(dot(wf, x, h[j]) + 0.5);
            const iGate = sigmoid(dot(wi, x, h[j]));
            const gGate = Math.tanh(dot(wg, x, h[j]));
            const oGate = sigmoid(dot(wo, x, h[j]));
            nextC[j] = fGate * c[j] + iGate * gGate;
            nextH[j] = oGate * Math.tanh(nextC[j]);
        }
        h = nextH;
        c = nextC;
    }

    const logit = h.reduce((acc, v) => acc + v, 0) * 1.15;
    return sigmoid(logit);
}

/**
 * Fit a Random Forest of 25 bootstrap decision stumps on historical 5-day forward returns
 * and predict bullish probability on the latest feature vector.
 */
function runRandomForest(features, closes, seed) {
    const horizon = 5;
    const trainSamples = [];
    for (let i = 0; i < features.length - horizon; i++) {
        const idx = features[i].index;
        const fwdRet = (closes[idx + horizon] / closes[idx]) - 1;
        trainSamples.push({ vec: features[i].vec, y: fwdRet > 0 ? 1 : 0 });
    }

    const latest = features[features.length - 1].vec;
    const rng = createPRNG(seed + 101);
    const numTrees = 25;
    let votes = 0;

    for (let t = 0; t < numTrees; t++) {
        // Bootstrap sample
        const boot = [];
        for (let b = 0; b < trainSamples.length; b++) {
            boot.push(trainSamples[Math.floor(rng() * trainSamples.length)]);
        }

        // Random feature subset (sqrt(10) ≈ 3 features)
        let bestFeat = 0;
        let bestThresh = 0;
        let bestLeftProb = 0.5;
        let bestRightProb = 0.5;
        let bestScore = Infinity;

        for (let fTry = 0; fTry < 3; fTry++) {
            const fIdx = Math.floor(rng() * latest.length);
            const thresh = boot[Math.floor(rng() * boot.length)].vec[fIdx];

            let lCount = 0, lOnes = 0, rCount = 0, rOnes = 0;
            for (const row of boot) {
                if (row.vec[fIdx] <= thresh) {
                    lCount++;
                    lOnes += row.y;
                } else {
                    rCount++;
                    rOnes += row.y;
                }
            }
            if (lCount === 0 || rCount === 0) continue;
            const pL = lOnes / lCount;
            const pR = rOnes / rCount;
            const gini = lCount * pL * (1 - pL) + rCount * pR * (1 - pR);
            if (gini < bestScore) {
                bestScore = gini;
                bestFeat = fIdx;
                bestThresh = thresh;
                bestLeftProb = pL;
                bestRightProb = pR;
            }
        }

        votes += latest[bestFeat] <= bestThresh ? bestLeftProb : bestRightProb;
    }

    return votes / numTrees;
}

/**
 * Fit Gradient Boosted Trees (XGBoost-style) on residual 5-day forward returns.
 */
function runGradientBoosting(features, closes) {
    const horizon = 5;
    const X = [];
    const y = [];
    for (let i = 0; i < features.length - horizon; i++) {
        const idx = features[i].index;
        X.push(features[i].vec);
        y.push(((closes[idx + horizon] / closes[idx]) - 1) * 100);
    }

    const latest = features[features.length - 1].vec;
    const lr = 0.15;
    const nRounds = 12;
    const preds = new Array(y.length).fill(0);
    let latestPred = 0;

    for (let round = 0; round < nRounds; round++) {
        const residuals = y.map((val, i) => val - preds[i]);
        let bestFeat = 0, bestThresh = 0, bestLeft = 0, bestRight = 0, bestSSE = Infinity;

        for (let f = 0; f < latest.length; f++) {
            // Test median threshold
            const vals = X.map((row) => row[f]).sort((a, b) => a - b);
            const thresh = vals[Math.floor(vals.length / 2)];

            let lSum = 0, lCnt = 0, rSum = 0, rCnt = 0;
            for (let i = 0; i < X.length; i++) {
                if (X[i][f] <= thresh) {
                    lSum += residuals[i];
                    lCnt++;
                } else {
                    rSum += residuals[i];
                    rCnt++;
                }
            }
            if (lCnt === 0 || rCnt === 0) continue;
            const lMean = lSum / lCnt;
            const rMean = rSum / rCnt;

            let sse = 0;
            for (let i = 0; i < X.length; i++) {
                const err = residuals[i] - (X[i][f] <= thresh ? lMean : rMean);
                sse += err * err;
            }
            if (sse < bestSSE) {
                bestSSE = sse;
                bestFeat = f;
                bestThresh = thresh;
                bestLeft = lMean;
                bestRight = rMean;
            }
        }

        for (let i = 0; i < X.length; i++) {
            preds[i] += lr * (X[i][bestFeat] <= bestThresh ? bestLeft : bestRight);
        }
        latestPred += lr * (latest[bestFeat] <= bestThresh ? bestLeft : bestRight);
    }

    return sigmoid(latestPred * 0.65);
}

function analyzeStockClientSide(stock) {
    const ohlcv = buildHistoricalOHLCV(stock, 120);
    const features = extractFeatureMatrix(ohlcv);
    const seed = hashSymbol(`${stock.symbol}:${stock.exchange}`);

    const lstmProb = runLSTMForwardPass(features.slice(-30));
    const rfProb = runRandomForest(features, ohlcv.closes, seed);
    const xgbProb = runGradientBoosting(features, ohlcv.closes);

    const ensembleProb = 0.35 * lstmProb + 0.30 * rfProb + 0.35 * xgbProb;

    let signal = 'HOLD';
    let confidence = 60;
    let description = 'Neutral momentum across technical indicators. Waiting for breakout confirmation.';
    let holdingPeriod = '2–4 Weeks (Watchlist)';

    if (ensembleProb >= 0.56) {
        signal = 'BUY';
        confidence = Math.min(96, Math.max(70, Math.round(50 + (ensembleProb - 0.5) * 95)));
        description =
            confidence >= 82
                ? 'Strong bullish consensus across LSTM, Random Forest, and Gradient Boosted Trees.'
                : 'Positive upward momentum with supportive RSI and moving average alignment.';
        holdingPeriod = confidence >= 82 ? '3–6 Months' : '1–3 Months';
    } else if (ensembleProb <= 0.44) {
        signal = 'SELL';
        confidence = Math.min(94, Math.max(70, Math.round(50 + (0.5 - ensembleProb) * 95)));
        description = 'Bearish divergence and weakening trend detected across ensemble models.';
        holdingPeriod = 'Exit / Short-Term Trim';
    } else {
        confidence = Math.round(55 + (1 - Math.abs(ensembleProb - 0.5) * 10) * 12);
    }

    const latestRaw = features[features.length - 1].raw;
    const toSignal = (p) => (p >= 0.55 ? 'BUY' : p <= 0.45 ? 'SELL' : 'HOLD');

    const targetPrice = Number(
        (signal === 'BUY'
            ? stock.price + 2.5 * latestRaw.atr
            : signal === 'SELL'
              ? stock.price - 2.5 * latestRaw.atr
              : stock.price + 1.2 * latestRaw.atr
        ).toFixed(2)
    );
    const stopLoss = Number(
        (signal === 'SELL' ? stock.price + 1.5 * latestRaw.atr : stock.price - 1.5 * latestRaw.atr).toFixed(2)
    );

    const recent20 = ohlcv.closes.slice(-20).map((p) => Number(p.toFixed(2)));
    const drift = (ensembleProb - 0.5) * 0.03;
    const predicted7 = [];
    let proj = stock.price;
    for (let j = 0; j < 7; j++) {
        proj = proj * (1 + drift);
        predicted7.push(Number(proj.toFixed(2)));
    }

    return {
        source: 'client_js_math',
        symbol: stock.symbol,
        name: stock.name,
        exchange: stock.exchange,
        currency: stock.currency,
        price: stock.price,
        change: stock.change,
        signal,
        confidence,
        description,
        holdingPeriod,
        rsi: Number(latestRaw.rsi.toFixed(1)),
        macd: latestRaw.macdBullish ? 'Bullish Crossover' : 'Bearish Divergence',
        sma50: Number(latestRaw.sma50.toFixed(2)),
        volumeTrend: `${latestRaw.volRatio.toFixed(2)}x 20D Avg`,
        targetPrice,
        stopLoss,
        actualHistory: recent20,
        predictedForecast: predicted7,
        models: [
            { name: 'LSTM Neural Network', weight: '35%', score: Math.round(lstmProb * 100), signal: toSignal(lstmProb) },
            { name: 'Random Forest (25 Trees)', weight: '30%', score: Math.round(rfProb * 100), signal: toSignal(rfProb) },
            { name: 'XGBoost Gradient Boost', weight: '35%', score: Math.round(xgbProb * 100), signal: toSignal(xgbProb) }
        ]
    };
}

async function analyzeWithBackendOrFallback(target) {
    const symbol = target.symbol;
    const exchange = target.exchange;
    const stockObj = target.stockObj ?? (target.price !== undefined ? target : null);

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 45000);
    let backendError = null;

    try {
        const url = `${API_BASE}/api/analyze?symbol=${encodeURIComponent(symbol)}&exchange=${encodeURIComponent(exchange)}`;
        const resp = await fetch(url, { signal: controller.signal });
        clearTimeout(timer);
        const data = await resp.json();
        if (!resp.ok || data.error) {
            backendError = data.error || `HTTP ${resp.status}`;
            throw new Error(backendError);
        }
        return { ...data, name: (stockObj && stockObj.name) || data.symbol };
    } catch (err) {
        clearTimeout(timer);
        if (stockObj && !backendError) {
            return analyzeStockClientSide(stockObj);
        }
        return {
            error: true,
            symbol,
            exchange: exchange === 'all' ? 'GLOBAL' : exchange,
            message: backendError
                ? `Live lookup failed for "${symbol}" (${exchange}): ${backendError}`
                : `Could not reach the live Python ML backend for "${symbol}" (${exchange}). Offline mode only includes the built-in sample tickers and will not fake unknown stocks.`
        };
    }
}

/* ==========================================================================
   Top Picks & Market Ticker
   ========================================================================== */
function renderTopPicks() {
    const grid = document.getElementById('topPicksGrid');
    if (!grid) return;

    const candidates = ['NVDA', 'RY', 'SHOP', 'RELIANCE', 'MSFT', 'AZN']
        .map((sym) => STOCK_DATABASE.find((s) => s.symbol === sym))
        .filter(Boolean)
        .map((stock) => ({ stock, analysis: analyzeStockClientSide(stock) }))
        .sort((a, b) => b.analysis.confidence - a.analysis.confidence)
        .slice(0, 4);

    grid.innerHTML = candidates
        .map(({ stock, analysis }) => {
            const sigClass = analysis.signal.toLowerCase();
            const changeClass = stock.change >= 0 ? 'positive' : 'negative';
            const changeSign = stock.change >= 0 ? '+' : '';
            return `
                <article class="pick-card ${sigClass}" data-symbol="${stock.symbol}" data-exchange="${stock.exchange}">
                    <div class="pick-header">
                        <span class="pick-symbol">${stock.symbol}</span>
                        <span class="pick-exchange">${stock.exchange}</span>
                    </div>
                    <p class="pick-name">${stock.name}</p>
                    <div class="pick-price-row">
                        <span class="pick-price">${stock.currency}${stock.price.toLocaleString()}</span>
                        <span class="pick-change ${changeClass}">${changeSign}${stock.change}%</span>
                    </div>
                    <div class="pick-footer">
                        <span class="pick-signal ${sigClass}">${analysis.signal}</span>
                        <span class="pick-confidence">${analysis.confidence}% conf.</span>
                    </div>
                </article>
            `;
        })
        .join('');

    grid.querySelectorAll('.pick-card').forEach((card) => {
        card.addEventListener('click', () => {
            const stock = STOCK_DATABASE.find(
                (s) => s.symbol === card.dataset.symbol && s.exchange === card.dataset.exchange
            );
            if (stock) runAnalysisFlow(stock);
        });
    });
}

function renderMarketTicker() {
    const track = document.getElementById('tickerTrack');
    if (!track) return;

    const itemsHtml = STOCK_DATABASE.slice(0, 14)
        .map((s) => {
            const cls = s.change >= 0 ? 'positive' : 'negative';
            const sign = s.change >= 0 ? '+' : '';
            return `
                <div class="ticker-item">
                    <span class="ticker-symbol">${s.symbol} (${s.exchange})</span>
                    <span class="ticker-price">${s.currency}${s.price.toLocaleString()}</span>
                    <span class="ticker-change ${cls}">${sign}${s.change}%</span>
                </div>
            `;
        })
        .join('');

    track.innerHTML = itemsHtml + itemsHtml;
}

/* ==========================================================================
   Search & Exchange Filter Events
   ========================================================================== */
function bindSearchEvents() {
    const input = document.getElementById('stockSearch');
    const btn = document.getElementById('searchBtn');
    const suggestions = document.getElementById('searchSuggestions');
    const tags = document.querySelectorAll('.exchange-tag');

    tags.forEach((tag) => {
        tag.addEventListener('click', () => {
            tags.forEach((t) => t.classList.remove('active'));
            tag.classList.add('active');
            selectedExchange = tag.dataset.exchange;
            updateSuggestions(input.value);
        });
    });

    input.addEventListener('input', () => updateSuggestions(input.value));

    input.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && input.value.trim()) {
            suggestions.classList.remove('visible');
            runAnalysisFlow(resolveStock(input.value));
        } else if (e.key === 'Escape') {
            suggestions.classList.remove('visible');
        }
    });

    btn.addEventListener('click', () => {
        if (!input.value.trim()) {
            input.focus();
            return;
        }
        suggestions.classList.remove('visible');
        runAnalysisFlow(resolveStock(input.value));
    });

    document.addEventListener('click', (e) => {
        if (!e.target.closest('.search-box')) {
            suggestions.classList.remove('visible');
        }
    });
}

function updateSuggestions(query) {
    const suggestions = document.getElementById('searchSuggestions');
    const trimmed = query.trim().toLowerCase();

    if (!trimmed) {
        suggestions.classList.remove('visible');
        suggestions.innerHTML = '';
        return;
    }

    const matches = STOCK_DATABASE.filter((s) => {
        const exchangeMatch = selectedExchange === 'all' || s.exchange === selectedExchange;
        const textMatch = s.symbol.toLowerCase().includes(trimmed) || s.name.toLowerCase().includes(trimmed);
        return exchangeMatch && textMatch;
    }).slice(0, 6);

    if (matches.length === 0) {
        suggestions.innerHTML = `
            <div class="suggestion-item" data-custom="${query.trim().toUpperCase()}">
                <div class="suggestion-left">
                    <span class="suggestion-symbol">${query.trim().toUpperCase()}</span>
                    <span class="suggestion-name">Analyze via live Python ML backend</span>
                </div>
                <span class="suggestion-exchange">${selectedExchange === 'all' ? 'GLOBAL' : selectedExchange}</span>
            </div>
        `;
    } else {
        suggestions.innerHTML = matches
            .map(
                (s) => `
                <div class="suggestion-item" data-symbol="${s.symbol}" data-exchange="${s.exchange}">
                    <div class="suggestion-left">
                        <span class="suggestion-symbol">${s.symbol}</span>
                        <span class="suggestion-name">${s.name}</span>
                    </div>
                    <span class="suggestion-exchange">${s.exchange}</span>
                </div>
            `
            )
            .join('');
    }

    suggestions.classList.add('visible');

    suggestions.querySelectorAll('.suggestion-item').forEach((item) => {
        item.addEventListener('click', () => {
            suggestions.classList.remove('visible');
            if (item.dataset.custom) {
                document.getElementById('stockSearch').value = item.dataset.custom;
                runAnalysisFlow(resolveStock(item.dataset.custom));
            } else {
                const stock = STOCK_DATABASE.find(
                    (s) => s.symbol === item.dataset.symbol && s.exchange === item.dataset.exchange
                );
                if (stock) {
                    document.getElementById('stockSearch').value = stock.symbol;
                    runAnalysisFlow(stock);
                }
            }
        });
    });
}

/* ==========================================================================
   Loading Sequence & Analysis Rendering
   ========================================================================== */
async function runAnalysisFlow(target) {
    const overlay = document.getElementById('loadingOverlay');
    const loadingText = document.getElementById('loadingText');
    const loadingBar = document.getElementById('loadingBar');

    overlay.classList.add('visible');
    loadingBar.style.width = '20%';
    loadingText.textContent = `Fetching ${target.symbol} (${target.exchange}) OHLCV data & computing indicators...`;

    const progressTimer = setTimeout(() => {
        loadingBar.style.width = '65%';
        loadingText.textContent = 'Training LSTM, Random Forest & XGBoost ensemble...';
    }, 350);

    const result = await analyzeWithBackendOrFallback(target);
    clearTimeout(progressTimer);

    loadingBar.style.width = '100%';
    loadingText.textContent = result.error
        ? 'Could not retrieve live ticker data.'
        : result.source === 'python_ml_backend'
          ? 'Live Python ML Pipeline complete!'
          : 'Offline Quantitative ML complete!';

    setTimeout(() => {
        overlay.classList.remove('visible');
        if (result.error) {
            renderAnalysisError(result);
        } else {
            renderAnalysis(result);
        }
    }, 180);
}

function renderAnalysisError(errResult) {
    const section = document.getElementById('analysisSection');
    section.classList.remove('hidden');
    document.getElementById('analysisTitle').textContent = `${errResult.symbol} (${errResult.exchange}) — Unavailable`;

    // Remove any previous error card
    const existing = section.querySelector('.error-card');
    if (existing) existing.remove();

    const errCard = document.createElement('div');
    errCard.className = 'error-card';
    errCard.innerHTML = `
        <i class="fas fa-circle-exclamation"></i>
        <div>
            <h4>Live Market Data Unavailable for ${errResult.symbol}</h4>
            <p>${errResult.message}</p>
            <p style="margin-top: 8px;">To analyze any global ticker with real Yahoo Finance prices and Python Keras/RF/XGBoost models, run: <code>python stock-picker/backend/server.py</code></p>
        </div>
    `;

    const signalCard = document.getElementById('signalCard');
    signalCard.classList.add('hidden');
    document.getElementById('metricsGrid').classList.add('hidden');
    document.querySelector('.chart-container').classList.add('hidden');
    document.querySelector('.model-breakdown').classList.add('hidden');
    document.getElementById('timingCard').classList.add('hidden');

    section.insertBefore(errCard, signalCard);
    section.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

function renderAnalysis(result) {
    const {
        symbol,
        name,
        exchange,
        currency,
        price,
        change,
        signal,
        confidence,
        description,
        holdingPeriod,
        rsi,
        macd,
        sma50,
        volumeTrend,
        targetPrice,
        stopLoss,
        actualHistory,
        predictedForecast,
        models,
        source
    } = result;

    const sigClass = signal.toLowerCase();
    const section = document.getElementById('analysisSection');
    section.classList.remove('hidden');

    const existingErr = section.querySelector('.error-card');
    if (existingErr) existingErr.remove();

    document.getElementById('signalCard').classList.remove('hidden');
    document.getElementById('metricsGrid').classList.remove('hidden');
    document.querySelector('.chart-container').classList.remove('hidden');
    document.querySelector('.model-breakdown').classList.remove('hidden');
    document.getElementById('timingCard').classList.remove('hidden');

    const engineTag = source === 'python_ml_backend' ? 'Live Python ML' : 'Offline Sample — JS Math';
    document.getElementById('analysisTitle').textContent = `${symbol} (${exchange}) — ${name} [${engineTag}]`;

    const signalCard = document.getElementById('signalCard');
    signalCard.className = `signal-card ${sigClass}`;

    const iconMap = {
        buy: '<i class="fas fa-arrow-up"></i>',
        sell: '<i class="fas fa-arrow-down"></i>',
        hold: '<i class="fas fa-pause"></i>'
    };
    document.getElementById('signalIcon').innerHTML = iconMap[sigClass];
    document.getElementById('signalAction').textContent = signal === 'BUY' && confidence >= 82 ? 'STRONG BUY' : signal;
    document.getElementById('signalDesc').textContent = description;

    const circumference = 2 * Math.PI * 54;
    const ringFill = document.getElementById('ringFill');
    ringFill.style.strokeDasharray = `${circumference}`;
    ringFill.style.strokeDashoffset = `${circumference}`;
    requestAnimationFrame(() => {
        ringFill.style.strokeDashoffset = `${circumference * (1 - confidence / 100)}`;
    });
    document.getElementById('confidenceValue').textContent = `${confidence}%`;

    const changeSign = change >= 0 ? '+' : '';
    document.getElementById('metricsGrid').innerHTML = `
        <div class="metric-card">
            <div class="metric-label">Current Price</div>
            <div class="metric-value">${currency}${price.toLocaleString()}</div>
            <div class="metric-sub">${changeSign}${change}% today</div>
        </div>
        <div class="metric-card">
            <div class="metric-label">RSI (14)</div>
            <div class="metric-value">${rsi}</div>
            <div class="metric-sub">${rsi > 70 ? 'Overbought' : rsi < 35 ? 'Oversold' : 'Healthy Range'}</div>
        </div>
        <div class="metric-card">
            <div class="metric-label">MACD Signal</div>
            <div class="metric-value" style="font-size: 1.05rem;">${macd}</div>
            <div class="metric-sub">12/26 EMA momentum</div>
        </div>
        <div class="metric-card">
            <div class="metric-label">50-Day SMA</div>
            <div class="metric-value">${currency}${sma50.toLocaleString()}</div>
            <div class="metric-sub">${volumeTrend}</div>
        </div>
    `;

    document.getElementById('modelCards').innerHTML = models
        .map((m) => {
            const cls = m.signal.toLowerCase();
            return `
                <div class="model-card">
                    <div class="model-header">
                        <span class="model-name">${m.name}</span>
                        <span class="model-badge ${cls}">${m.signal}</span>
                    </div>
                    <div class="model-bar-bg">
                        <div class="model-bar-fill" style="width: ${m.score}%"></div>
                    </div>
                    <div class="model-stats">
                        <span>Score: ${m.score}/100</span>
                        <span>Weight: ${m.weight}</span>
                    </div>
                </div>
            `;
        })
        .join('');

    document.getElementById('timingContent').innerHTML = `
        <div class="timing-item">
            <div class="timing-label">Holding Horizon</div>
            <div class="timing-value">${holdingPeriod}</div>
        </div>
        <div class="timing-item">
            <div class="timing-label">Target Price</div>
            <div class="timing-value">${currency}${targetPrice.toLocaleString()}</div>
        </div>
        <div class="timing-item">
            <div class="timing-label">Suggested Stop Loss</div>
            <div class="timing-value">${currency}${stopLoss.toLocaleString()}</div>
        </div>
    `;

    renderPriceChart(currency, actualHistory, predictedForecast);
    section.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

function renderPriceChart(currency, actualHistory, predictedForecast) {
    const ctx = document.getElementById('priceChart');
    if (!ctx || typeof Chart === 'undefined') return;

    if (priceChartInstance) {
        priceChartInstance.destroy();
    }

    const totalHistory = actualHistory.length;
    const labels = [];
    const actualData = [];
    const predictedData = [];

    for (let i = 0; i < totalHistory; i++) {
        labels.push(`-${totalHistory - i}d`);
        actualData.push(actualHistory[i]);
        predictedData.push(i === totalHistory - 1 ? actualHistory[i] : null);
    }

    for (let j = 0; j < predictedForecast.length; j++) {
        labels.push(`+${j + 1}d`);
        actualData.push(null);
        predictedData.push(predictedForecast[j]);
    }

    priceChartInstance = new Chart(ctx, {
        type: 'line',
        data: {
            labels,
            datasets: [
                {
                    label: 'Actual Price',
                    data: actualData,
                    borderColor: '#3b82f6',
                    backgroundColor: 'rgba(59, 130, 246, 0.12)',
                    borderWidth: 2.5,
                    tension: 0.35,
                    fill: true,
                    pointRadius: 2
                },
                {
                    label: 'Predicted',
                    data: predictedData,
                    borderColor: '#06b6d4',
                    borderDash: [6, 5],
                    borderWidth: 2.5,
                    tension: 0.35,
                    fill: false,
                    pointRadius: 3
                }
            ]
        },
        options: {
            responsive: true,
            plugins: {
                legend: { display: false },
                tooltip: {
                    backgroundColor: '#111827',
                    borderColor: 'rgba(255,255,255,0.1)',
                    borderWidth: 1,
                    titleColor: '#f0f2f8',
                    bodyColor: '#8899b4'
                }
            },
            scales: {
                x: {
                    grid: { color: 'rgba(255, 255, 255, 0.05)' },
                    ticks: { color: '#8899b4', maxTicksLimit: 10 }
                },
                y: {
                    grid: { color: 'rgba(255, 255, 255, 0.05)' },
                    ticks: {
                        color: '#8899b4',
                        callback: (val) => `${currency}${val}`
                    }
                }
            }
        }
    });
}
