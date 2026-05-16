const express = require('express');
const fetch = require('node-fetch');
const path = require('path');
const fs = require('fs');
require('dotenv').config();
const { S3Client, PutObjectCommand } = require('@aws-sdk/client-s3');
const { getSignedUrl } = require('@aws-sdk/s3-request-presigner');

const app = express();
const PORT = process.env.PORT || 5000;
const R2_BUCKET = process.env.R2_BUCKET;
const R2_PUBLIC_BASE_URL = process.env.R2_PUBLIC_BASE_URL?.replace(/\/$/, '');
const ALLOWED_DOWNLOAD_HOSTS = new Set(
  [R2_PUBLIC_BASE_URL, process.env.ALLOWED_DOWNLOAD_BASE_URL]
    .filter(Boolean)
    .map((value) => new URL(value).host)
);

const r2 = new S3Client({
  region: 'auto',
  endpoint: `https://${process.env.R2_ACCOUNT_ID}.r2.cloudflarestorage.com`,
  credentials: {
    accessKeyId: process.env.R2_ACCESS_KEY_ID || '',
    secretAccessKey: process.env.R2_SECRET_ACCESS_KEY || ''
  }
});

app.use(express.json());

app.post('/api/r2/presign-upload', async (req, res) => {
  const { key, contentType } = req.body || {};
  if (!key || !contentType) {
    return res.status(400).json({ error: 'key and contentType are required' });
  }
  if (!R2_BUCKET || !R2_PUBLIC_BASE_URL || !process.env.R2_ACCOUNT_ID ||
      !process.env.R2_ACCESS_KEY_ID || !process.env.R2_SECRET_ACCESS_KEY) {
    return res.status(500).json({ error: 'R2 is not configured' });
  }
  if (!/^[a-zA-Z0-9/_\-.]+$/.test(key)) {
    return res.status(400).json({ error: 'invalid key' });
  }
  try {
    const command = new PutObjectCommand({
      Bucket: R2_BUCKET,
      Key: key,
      ContentType: contentType
    });
    const uploadUrl = await getSignedUrl(r2, command, { expiresIn: 300 });
    res.json({
      uploadUrl,
      publicUrl: `${R2_PUBLIC_BASE_URL}/${key}`
    });
  } catch (e) {
    console.error('R2 presign error:', e.message);
    res.status(500).json({ error: 'Failed to create upload URL' });
  }
});

// Serve panel at root and /panel
app.get('/', (req, res) => res.sendFile(path.join(__dirname, 'index.html')));
app.get('/panel', (req, res) => res.sendFile(path.join(__dirname, 'index.html')));

// Serve APK download — always serve the latest APK from root
app.get('/panel/phoneset.apk', (req, res) => {
  const apkPath = path.join(__dirname, 'phoneset.apk');
  if (!fs.existsSync(apkPath)) {
    return res.status(404).json({ error: 'APK not found. Build in progress.' });
  }
  res.download(apkPath, 'PhoneSet.apk');
});

// Proxy download endpoint — avoids CORS on Firebase Storage URLs
app.get('/api/download', async (req, res) => {
  const { url, filename } = req.query;
  if (!url) return res.status(400).json({ error: 'url param required' });

  try {
    const targetUrl = new URL(decodeURIComponent(url));
    if (!['https:', 'http:'].includes(targetUrl.protocol) ||
        !ALLOWED_DOWNLOAD_HOSTS.has(targetUrl.host)) {
      return res.status(400).json({ error: 'download host is not allowed' });
    }

    const response = await fetch(targetUrl.toString());
    if (!response.ok) {
      return res.status(response.status).json({ error: 'Upstream fetch failed' });
    }

    const contentType = response.headers.get('content-type') || 'application/octet-stream';
    const safeFilename = (filename || 'download').replace(/[^\w.\-]/g, '_');

    res.setHeader('Content-Type', contentType);
    res.setHeader('Content-Disposition', `attachment; filename="${safeFilename}"`);

    const cl = response.headers.get('content-length');
    if (cl) res.setHeader('Content-Length', cl);

    response.body.pipe(res);
  } catch (e) {
    console.error('Proxy download error:', e.message);
    res.status(500).json({ error: 'Download failed: ' + e.message });
  }
});

// Favicon — prevent 404 noise
app.get('/favicon.ico', (req, res) => res.status(204).end());

// Health check
app.get('/api/health', (req, res) => res.json({ status: 'ok', ts: Date.now() }));

app.listen(PORT, '0.0.0.0', () => {
  console.log(`PhoneSet panel server running on port ${PORT}`);
});
