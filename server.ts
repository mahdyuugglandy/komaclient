import fs from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import express from 'express';
import { createServer as createViteServer } from 'vite';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ROOT_DIR = __dirname;
const MOD_DIR = path.resolve(ROOT_DIR, 'KOMA-CLIENT');
const ZIP_FILE = path.resolve(ROOT_DIR, 'public', 'KOMA-CLIENT-SOURCE.zip');
const PORT = Number(process.env.PORT || 3000);

const app = express();

interface FileEntry {
  path: string;
  name: string;
  size: number;
  ext: string;
}

async function listModFiles(dir: string, out: FileEntry[] = []): Promise<FileEntry[]> {
  const entries = await fs.readdir(dir, { withFileTypes: true });
  for (const entry of entries) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      await listModFiles(full, out);
    } else if (entry.isFile()) {
      const stat = await fs.stat(full);
      const rel = path.relative(MOD_DIR, full).split(path.sep).join('/');
      out.push({
        path: rel,
        name: entry.name,
        size: stat.size,
        ext: path.extname(entry.name).toLowerCase(),
      });
    }
  }
  return out;
}

app.get('/api/mod/tree', async (_req, res) => {
  try {
    const files = (await listModFiles(MOD_DIR)).sort((a, b) => a.path.localeCompare(b.path));
    let zipSizeBytes = 0;
    try {
      const zipStat = await fs.stat(ZIP_FILE);
      zipSizeBytes = zipStat.size;
    } catch {
      zipSizeBytes = 0;
    }
    res.json({
      modId: 'koma',
      name: 'KOMA CLIENT',
      version: '1.0.0',
      minecraftVersion: '1.8.9',
      forgeVersion: '11.15.1.2318',
      javaVersion: 'Java 8',
      totalFiles: files.length,
      javaFiles: files.filter((f) => f.ext === '.java').length,
      zipSizeBytes,
      jarCompiledInContainer: false,
      files,
    });
  } catch (err) {
    res.status(500).json({ error: (err as Error).message });
  }
});

app.get('/api/mod/file', async (req, res) => {
  const requested = String(req.query.path || '').trim();
  if (!requested) {
    res.status(400).json({ error: 'Missing path parameter.' });
    return;
  }
  const resolved = path.resolve(MOD_DIR, requested);
  // Strict path traversal protection with trailing separator check
  if (!resolved.startsWith(MOD_DIR + path.sep)) {
    res.status(403).json({ error: 'Access denied.' });
    return;
  }
  try {
    const ext = path.extname(resolved).toLowerCase();
    if (ext === '.png' || ext === '.jpg' || ext === '.jar') {
      res.json({ path: requested, binary: true, content: `[Binary asset: ${path.basename(resolved)}]` });
      return;
    }
    const content = await fs.readFile(resolved, 'utf8');
    res.json({ path: requested, binary: false, content });
  } catch {
    res.status(404).json({ error: 'File not found.' });
  }
});

app.get('/api/mod/download-zip', async (_req, res) => {
  try {
    await fs.access(ZIP_FILE);
    res.download(ZIP_FILE, 'KOMA-CLIENT-SOURCE.zip');
  } catch {
    res.status(404).json({ error: 'Source ZIP not found.' });
  }
});

app.get('/api/mod/download-bat', async (_req, res) => {
  const batFile = path.resolve(ROOT_DIR, 'public', 'BUILD-KOMA-1.8.9.bat');
  try {
    await fs.access(batFile);
    res.download(batFile, 'BUILD-KOMA-1.8.9.bat');
  } catch {
    res.status(404).json({ error: 'BAT builder not found.' });
  }
});

async function start(): Promise<void> {
  if (process.env.NODE_ENV === 'production') {
    const distDir = path.resolve(ROOT_DIR, 'dist');
    app.use(express.static(distDir));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  } else {
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`KOMA CLIENT 1.8.9 Source Inspector ready on http://localhost:${PORT}`);
  });
}

start().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});
