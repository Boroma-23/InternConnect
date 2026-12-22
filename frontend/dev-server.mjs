// Zero-dependency static server for frontend/ that proxies /api/* and /actuator/* to Spring Boot,
// so the browser talks to a single origin (no CORS, works behind tunnels and preview URLs).
// Usage: node frontend/dev-server.mjs   (PORT=3000, API_TARGET=http://127.0.0.1:8080)
import http from 'node:http';
import { createReadStream, promises as fs } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.dirname(fileURLToPath(import.meta.url));
const PORT = Number(process.env.PORT || 3000);
const API_TARGET = new URL(process.env.API_TARGET || 'http://127.0.0.1:8080');

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.mjs': 'text/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.webp': 'image/webp',
  '.ico': 'image/x-icon',
  '.woff2': 'font/woff2'
};

function proxy(req, res) {
  const upstream = http.request(
    {
      hostname: API_TARGET.hostname,
      port: API_TARGET.port,
      path: req.url,
      method: req.method,
      headers: {
        ...req.headers,
        host: API_TARGET.host,
        'x-forwarded-for': req.socket.remoteAddress || '',
        'x-forwarded-host': req.headers.host || ''
      }
    },
    (up) => {
      res.writeHead(up.statusCode || 502, up.headers);
      up.pipe(res);
    }
  );
  upstream.on('error', () => {
    if (!res.headersSent) {
      res.writeHead(503, { 'Content-Type': 'application/json' });
    }
    res.end(JSON.stringify({ success: false, errorCode: 'BACKEND_UNAVAILABLE', message: 'The API server is not reachable. Start the Spring Boot backend on ' + API_TARGET.origin + '.' }));
  });
  req.pipe(upstream);
}

async function serveStatic(req, res) {
  const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
  let filePath = path.normalize(path.join(ROOT, urlPath));
  if (!filePath.startsWith(ROOT) || path.basename(filePath) === 'dev-server.mjs') {
    res.writeHead(403).end('Forbidden');
    return;
  }
  try {
    let stat = await fs.stat(filePath);
    if (stat.isDirectory()) {
      filePath = path.join(filePath, 'index.html');
      stat = await fs.stat(filePath);
    }
    res.writeHead(200, {
      'Content-Type': MIME[path.extname(filePath).toLowerCase()] || 'application/octet-stream',
      'Content-Length': stat.size,
      'Cache-Control': 'no-cache',
      'X-Content-Type-Options': 'nosniff',
      'Referrer-Policy': 'strict-origin-when-cross-origin'
    });
    createReadStream(filePath).pipe(res);
  } catch {
    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' }).end('Not found');
  }
}

http
  .createServer((req, res) => {
    if (req.url.startsWith('/api/') || req.url.startsWith('/actuator/')) return proxy(req, res);
    return serveStatic(req, res);
  })
  .listen(PORT, '0.0.0.0', () => {
    console.log(`[internconnect] frontend on http://localhost:${PORT} -> API ${API_TARGET.origin}`);
  });
