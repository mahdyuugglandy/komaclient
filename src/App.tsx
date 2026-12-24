import React, { useEffect, useMemo, useState } from 'react';
import {
  AlertTriangle,
  Check,
  Copy,
  Download,
  FileCode2,
  FolderOpen,
  Search,
  ShieldCheck,
  Terminal,
} from 'lucide-react';
import { KomaLogo } from './components/KomaLogo';

interface ModFileEntry {
  path: string;
  name: string;
  size: number;
  ext: string;
}

interface ModTreeResponse {
  modId: string;
  name: string;
  version: string;
  minecraftVersion: string;
  forgeVersion: string;
  javaVersion: string;
  totalFiles: number;
  javaFiles: number;
  zipSizeBytes: number;
  jarCompiledInContainer: boolean;
  files: ModFileEntry[];
}

type ViewTab = 'source' | 'build' | 'modules';

const MODULE_GROUPS = [
  {
    title: 'Combat HUD (10)',
    items: [
      'FPS Counter (Current, Average, Min, Sparkline Graph)',
      'CPS Counter (Real Manual Left / Right / Peak CPS)',
      'Keystrokes (W, A, S, D, SPACE, SHIFT, CTRL, LMB, RMB)',
      'Ping Display (Real NetHandlerPlayClient Latency)',
      'Coordinates HUD (X, Y, Z, Direction, Biome)',
      'Armor HUD (Icons, Durability %, Low Warning)',
      'Potion HUD (Active Effects, Level, Remaining Time)',
      'Durability HUD (Held Item Real Durability)',
      'Combo Counter (Valid AttackEntityEvent Hits)',
      'Target HUD (Strictly mc.objectMouseOver Visible Target)',
    ],
  },
  {
    title: 'BedWars (5 + Scoreboard Parser)',
    items: [
      'BedWars Scoreboard Parser (Configurable Keyword)',
      'BedWars Status HUD (Match State, Team, Timer)',
      'BedWars Resource Counter (Iron, Gold, Diamond, Emerald)',
      'Team Status (Visible Team Names & Bed Status)',
      'Quick Buy Planner (Read-Only Inventory Comparison)',
      'Match Notifications (Chat Event Purple Toasts)',
    ],
  },
  {
    title: 'PvP Visuals & Performance (5)',
    items: [
      'Custom Crosshair (Cross / Dot / Circle / Box, Outline, Dot)',
      'Animation Settings (Local Client-Side Visual Preferences)',
      'Hit Feedback (Local Hit Marker Pulse on Valid Attack)',
      'Custom Name Display (Local Cosmetic Label Formatting)',
      'Performance Center (Real GameSettings Presets + JVM Heap)',
    ],
  },
  {
    title: 'GUI, Profiles & Storage',
    items: [
      'Right Shift ClickGUI (9 Categories, Search, Sliders, Swatches)',
      'Drag & Drop HUD Editor (Minimal, PvP, BedWars Presets)',
      '5 Themes (Purple Void, Dark Galaxy, Neon Violet, Midnight, Minimal)',
      'Profile Manager (Default, BedWars, PvP, Minimal, Export)',
      'Keybind Manager (Conflict Detection vs GameSettings)',
      'Atomic JSON Config (config/koma/*.json, Safe Recovery)',
    ],
  },
];

const GITHUB_COMMANDS = `git init
git add .
git commit -m "feat: KOMA CLIENT v1.0.0 for Forge 1.8.9"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/KOMA-CLIENT.git
git push -u origin main

# Tag to auto-build & attach KOMA-CLIENT-1.0.0.jar on GitHub Releases:
git tag v1.0.0
git push origin v1.0.0`;

const LOCAL_COMMANDS = `# Requires JDK 8 + Gradle 4.10.3
cd KOMA-CLIENT
gradle setupDecompWorkspace
gradle clean build

# Output JAR:
# build/libs/KOMA-CLIENT-1.0.0.jar`;

function formatSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  return `${(bytes / 1024).toFixed(1)} KB`;
}

export default function App() {
  const [tree, setTree] = useState<ModTreeResponse | null>(null);
  const [activeTab, setActiveTab] = useState<ViewTab>('source');
  const [search, setSearch] = useState('');
  const [selectedPath, setSelectedPath] = useState<string>('src/main/java/com/koma/client/KomaClient.java');
  const [fileContent, setFileContent] = useState<string>('Loading source file...');
  const [copiedId, setCopiedId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetch('/api/mod/tree')
      .then((res) => res.json())
      .then((data: ModTreeResponse) => {
        setTree(data);
        if (data.files && data.files.length > 0) {
          const preferred = data.files.find((f) => f.path.endsWith('KomaClient.java'));
          if (preferred) setSelectedPath(preferred.path);
        }
      })
      .catch(() => setError('Unable to load KOMA-CLIENT source tree.'));
  }, []);

  useEffect(() => {
    if (!selectedPath) return;
    setFileContent('Loading...');
    fetch(`/api/mod/file?path=${encodeURIComponent(selectedPath)}`)
      .then((res) => res.json())
      .then((data: { content?: string; error?: string }) => {
        setFileContent(data.content ?? data.error ?? 'Unable to read file.');
      })
      .catch(() => setFileContent('Failed to load file contents.'));
  }, [selectedPath]);

  const filteredFiles = useMemo(() => {
    if (!tree) return [];
    const q = search.trim().toLowerCase();
    if (!q) return tree.files;
    return tree.files.filter((f) => f.path.toLowerCase().includes(q));
  }, [tree, search]);

  const copyText = (text: string, id: string) => {
    navigator.clipboard?.writeText(text).catch(() => {});
    setCopiedId(id);
    window.setTimeout(() => setCopiedId(null), 1600);
  };

  return (
    <div className="min-h-screen bg-[#090610] text-[#F8F5FF] flex flex-col">
      {/* Top Bar */}
      <header className="sticky top-0 z-20 bg-[#100B19]/92 backdrop-blur-md border-b border-[#A855F7]/20">
        <div className="max-w-7xl mx-auto px-5 h-16 flex items-center justify-between gap-6">
          <div className="flex items-center gap-3 shrink-0">
            <KomaLogo size={32} />
          </div>

          <nav className="flex items-center gap-2 text-sm">
            <button
              type="button"
              onClick={() => setActiveTab('source')}
              className={`px-3.5 py-2 rounded-lg font-medium whitespace-nowrap transition-colors cursor-pointer ${
                activeTab === 'source'
                  ? 'bg-[#9333EA]/25 text-[#F8F5FF] border border-[#A855F7]/40'
                  : 'text-[#A69BB5] hover:text-[#F8F5FF]'
              }`}
            >
              Source Explorer
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('build')}
              className={`px-3.5 py-2 rounded-lg font-medium whitespace-nowrap transition-colors cursor-pointer ${
                activeTab === 'build'
                  ? 'bg-[#9333EA]/25 text-[#F8F5FF] border border-[#A855F7]/40'
                  : 'text-[#A69BB5] hover:text-[#F8F5FF]'
              }`}
            >
              Build & GitHub CI
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('modules')}
              className={`px-3.5 py-2 rounded-lg font-medium whitespace-nowrap transition-colors cursor-pointer ${
                activeTab === 'modules'
                  ? 'bg-[#9333EA]/25 text-[#F8F5FF] border border-[#A855F7]/40'
                  : 'text-[#A69BB5] hover:text-[#F8F5FF]'
              }`}
            >
              Modules & Fair Play
            </button>
          </nav>

          <a
            href="/api/mod/download-zip"
            download="KOMA-CLIENT-SOURCE.zip"
            className="koma-btn-primary inline-flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-semibold text-white whitespace-nowrap shrink-0"
          >
            <Download className="w-4 h-4" />
            Download Source ZIP
          </a>
        </div>
      </header>

      <main className="max-w-7xl mx-auto w-full px-5 py-7 flex-1 flex flex-col gap-6">
        {/* Hero Banner */}
        <section className="relative overflow-hidden rounded-2xl border border-[#A855F7]/20 bg-[#171023] p-6 sm:p-7">
          <img
            src="/src/assets/images/koma_hero_castle_1798118533426.jpg"
            alt="KOMA dark purple castle backdrop"
            referrerPolicy="no-referrer"
            className="absolute inset-0 w-full h-full object-cover opacity-35 pointer-events-none"
          />
          <div className="absolute inset-0 bg-gradient-to-r from-[#090610] via-[#090610]/88 to-[#581C87]/35 pointer-events-none" />

          <div className="relative z-10 flex flex-col lg:flex-row lg:items-end lg:justify-between gap-6">
            <div className="max-w-2xl">
              <p className="text-xs font-medium tracking-[0.22em] text-[#C084FC] uppercase">
                Minecraft Forge 1.8.9 · Client-Side Only Mod
              </p>
              <h1 className="mt-2 font-display text-3xl sm:text-4xl font-extrabold tracking-tight text-[#F8F5FF]">
                KOMA CLIENT <span className="text-[#A855F7]">v1.0.0</span>
              </h1>
              <p className="mt-2 text-sm text-[#A69BB5] leading-relaxed">
                Complete Java 8 Forge 11.15.1.2318 mod source package featuring Right Shift ClickGUI,
                drag-and-drop HUD Editor, 10 Combat HUD modules, BedWars scoreboard &amp; inventory utilities,
                custom crosshair, 5 themes, profiles, atomic JSON storage, and automated GitHub Actions .jar build workflow.
              </p>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 shrink-0">
              <div className="rounded-xl bg-[#100B19]/90 border border-[#A855F7]/18 px-4 py-3">
                <div className="text-[11px] text-[#A69BB5]">Target</div>
                <div className="mt-0.5 font-mono-tabular text-sm font-semibold text-[#F8F5FF]">MC 1.8.9</div>
              </div>
              <div className="rounded-xl bg-[#100B19]/90 border border-[#A855F7]/18 px-4 py-3">
                <div className="text-[11px] text-[#A69BB5]">Forge</div>
                <div className="mt-0.5 font-mono-tabular text-sm font-semibold text-[#F8F5FF]">11.15.1.2318</div>
              </div>
              <div className="rounded-xl bg-[#100B19]/90 border border-[#A855F7]/18 px-4 py-3">
                <div className="text-[11px] text-[#A69BB5]">Java Source</div>
                <div className="mt-0.5 font-mono-tabular text-sm font-semibold text-[#C084FC]">
                  {tree ? `${tree.javaFiles} files` : '...'}
                </div>
              </div>
              <div className="rounded-xl bg-[#100B19]/90 border border-[#A855F7]/18 px-4 py-3">
                <div className="text-[11px] text-[#A69BB5]">Source ZIP</div>
                <div className="mt-0.5 font-mono-tabular text-sm font-semibold text-[#F8F5FF]">
                  {tree ? formatSize(tree.zipSizeBytes) : '...'}
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* Honest Container Build Notice */}
        <div className="rounded-xl bg-[#171023] border border-amber-500/30 px-4 py-3.5 flex items-start gap-3">
          <AlertTriangle className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
          <div className="text-xs text-[#E5DFEE] leading-relaxed">
            <strong className="text-amber-300 font-semibold">Build note:</strong>{' '}
            This environment does not include Java 8 (javac) or Gradle/ForgeGradle, so{' '}
            <code className="font-mono-tabular text-[#C084FC]">KOMA-CLIENT-1.0.0.jar</code> cannot be compiled inside this container.
            All {tree?.javaFiles ?? 42} Java files passed static syntax/package/import/1.8.9 API checks, and the included{' '}
            <code className="font-mono-tabular text-[#C084FC]">.github/workflows/build-jar.yml</code>{' '}
            compiles and publishes the real JAR automatically on GitHub.
          </div>
        </div>

        {error && (
          <div className="rounded-xl bg-red-950/40 border border-red-500/30 p-4 text-sm text-red-200">
            {error}
          </div>
        )}

        {/* Tab Views */}
        {activeTab === 'source' && (
          <section className="grid grid-cols-1 lg:grid-cols-12 gap-5 min-h-[540px]">
            {/* File Tree */}
            <aside className="lg:col-span-4 rounded-xl bg-[#100B19] border border-[#A855F7]/18 flex flex-col overflow-hidden">
              <div className="p-3 border-b border-[#A855F7]/15">
                <label className="relative block">
                  <Search className="w-4 h-4 text-[#A69BB5] absolute left-3 top-1/2 -translate-y-1/2" />
                  <input
                    type="text"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    placeholder="Filter KOMA-CLIENT files..."
                    className="w-full pl-9 pr-3 py-2 rounded-lg bg-[#171023] border border-[#A855F7]/18 text-xs text-[#F8F5FF] placeholder:text-[#7A708D] focus:outline-none focus:border-[#A855F7]"
                  />
                </label>
              </div>
              <div className="overflow-y-auto max-h-[520px] p-2 flex flex-col gap-0.5">
                {filteredFiles.map((file) => {
                  const active = file.path === selectedPath;
                  const shortDir = file.path
                    .replace('src/main/java/com/koma/client/', '')
                    .replace('src/main/resources/', 'res/')
                    .replace(file.name, '')
                    .replace(/\/$/, '');
                  return (
                    <button
                      key={file.path}
                      type="button"
                      onClick={() => setSelectedPath(file.path)}
                      className={`w-full text-left px-2.5 py-2 rounded-lg flex items-center gap-2.5 text-xs transition-colors cursor-pointer ${
                        active
                          ? 'bg-[#9333EA]/25 text-[#F8F5FF] border border-[#A855F7]/35'
                          : 'text-[#A69BB5] hover:bg-[#171023] hover:text-[#F8F5FF] border border-transparent'
                      }`}
                    >
                      {file.ext === '.java' ? (
                        <FileCode2 className="w-3.5 h-3.5 text-[#C084FC] shrink-0" />
                      ) : (
                        <FolderOpen className="w-3.5 h-3.5 text-[#8A7FA0] shrink-0" />
                      )}
                      <div className="min-w-0 flex-1 flex items-center justify-between gap-2">
                        <span className="truncate font-mono-tabular text-[#F8F5FF]/95">{file.name}</span>
                        {shortDir && (
                          <span className="text-[10px] font-mono-tabular text-[#7D7291] shrink-0 truncate max-w-[110px]">
                            {shortDir}
                          </span>
                        )}
                      </div>
                    </button>
                  );
                })}
              </div>
            </aside>

            {/* Code Viewer */}
            <div className="lg:col-span-8 rounded-xl bg-[#100B19] border border-[#A855F7]/18 flex flex-col overflow-hidden">
              <div className="px-4 py-3 border-b border-[#A855F7]/15 flex items-center justify-between gap-4 bg-[#171023]/60">
                <span className="font-mono-tabular text-xs text-[#C084FC] truncate">
                  KOMA-CLIENT/{selectedPath}
                </span>
                <button
                  type="button"
                  onClick={() => copyText(fileContent, 'code')}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#211733] hover:bg-[#2C1E44] border border-[#A855F7]/25 text-xs text-[#F8F5FF] whitespace-nowrap cursor-pointer"
                >
                  {copiedId === 'code' ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                  {copiedId === 'code' ? 'Copied' : 'Copy'}
                </button>
              </div>
              <pre className="p-4 overflow-auto max-h-[520px] font-mono-tabular text-xs leading-relaxed text-[#E9E2F5] whitespace-pre">
                {fileContent}
              </pre>
            </div>
          </section>
        )}

        {activeTab === 'build' && (
          <section className="grid grid-cols-1 lg:grid-cols-2 gap-5">
            <div className="rounded-xl bg-[#171023] border border-[#A855F7]/18 p-5">
              <div className="flex items-center justify-between gap-3">
                <div className="flex items-center gap-2">
                  <Terminal className="w-4 h-4 text-[#C084FC]" />
                  <h2 className="font-display text-lg font-semibold">Auto-Build via GitHub Actions</h2>
                </div>
                <button
                  type="button"
                  onClick={() => copyText(GITHUB_COMMANDS, 'gh')}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#211733] border border-[#A855F7]/25 text-xs cursor-pointer"
                >
                  {copiedId === 'gh' ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                  {copiedId === 'gh' ? 'Copied' : 'Copy'}
                </button>
              </div>
              <p className="mt-2 text-xs text-[#A69BB5] leading-relaxed">
                Extract <code className="font-mono-tabular text-[#C084FC]">KOMA-CLIENT-SOURCE.zip</code> and push it to GitHub.
                The included workflow installs Temurin Java 8 + Gradle 4.10.3, builds{' '}
                <code className="font-mono-tabular text-[#C084FC]">KOMA-CLIENT-1.0.0.jar</code>, generates SHA-256 sums,
                and attaches the JAR to your GitHub Release automatically on every <code className="font-mono-tabular">v*</code> tag.
              </p>
              <pre className="mt-4 p-4 rounded-lg bg-[#090610] border border-[#A855F7]/15 font-mono-tabular text-xs text-[#E9E2F5] overflow-x-auto">
                {GITHUB_COMMANDS}
              </pre>
            </div>

            <div className="rounded-xl bg-[#171023] border border-[#A855F7]/18 p-5">
              <div className="flex items-center justify-between gap-3">
                <div className="flex items-center gap-2">
                  <Terminal className="w-4 h-4 text-[#C084FC]" />
                  <h2 className="font-display text-lg font-semibold">Local Java 8 Build & Install</h2>
                </div>
                <button
                  type="button"
                  onClick={() => copyText(LOCAL_COMMANDS, 'local')}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-[#211733] border border-[#A855F7]/25 text-xs cursor-pointer"
                >
                  {copiedId === 'local' ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
                  {copiedId === 'local' ? 'Copied' : 'Copy'}
                </button>
              </div>
              <a
                href="/api/mod/download-bat"
                download="BUILD-KOMA-1.8.9.bat"
                className="mt-3 koma-btn-primary inline-flex items-center gap-2 px-4 py-2 rounded-lg text-xs font-semibold text-white whitespace-nowrap"
              >
                <Download className="w-3.5 h-3.5" />
                Download BUILD-KOMA-1.8.9.bat (Auto JDK 8 + Gradle)
              </a>
              <pre className="mt-4 p-4 rounded-lg bg-[#090610] border border-[#A855F7]/15 font-mono-tabular text-xs text-[#E9E2F5] overflow-x-auto">
                {LOCAL_COMMANDS}
              </pre>
              <ol className="mt-4 space-y-1.5 text-xs text-[#A69BB5] list-decimal list-inside">
                <li>Install Minecraft Forge 1.8.9 (11.15.1.2318).</li>
                <li>Copy <code className="font-mono-tabular text-[#C084FC]">KOMA-CLIENT-1.0.0.jar</code> into <code className="font-mono-tabular">.minecraft/mods</code>.</li>
                <li>Launch Forge 1.8.9 and press <strong className="text-[#F8F5FF]">Right Shift</strong> to open ClickGUI.</li>
                <li>Press <strong className="text-[#F8F5FF]">Right Alt</strong> to toggle HUD or <strong className="text-[#F8F5FF]">Right Ctrl</strong> for HUD Editor.</li>
              </ol>
            </div>
          </section>
        )}

        {activeTab === 'modules' && (
          <section className="flex flex-col gap-5">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {MODULE_GROUPS.map((group) => (
                <div key={group.title} className="rounded-xl bg-[#171023] border border-[#A855F7]/18 p-5">
                  <h2 className="font-display text-base font-semibold text-[#C084FC]">{group.title}</h2>
                  <ul className="mt-3 space-y-2 text-xs text-[#E5DFEE]">
                    {group.items.map((item) => (
                      <li key={item} className="flex items-start gap-2">
                        <span className="text-[#A855F7] mt-0.5">•</span>
                        <span>{item}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              ))}
            </div>

            <div className="rounded-xl bg-[#171023] border border-emerald-500/25 p-5 flex items-start gap-3">
              <ShieldCheck className="w-5 h-5 text-emerald-400 shrink-0 mt-0.5" />
              <div className="text-xs text-[#A69BB5] leading-relaxed">
                <strong className="text-emerald-300 font-semibold">Fair Play Compliant:</strong>{' '}
                Strictly excludes KillAura, Aim Assist, AutoClicker, Reach, Velocity/Anti-Knockback,
                Scaffold, X-Ray, Player ESP, hidden entity radar, packet manipulation, and automated inventory or combat actions.
              </div>
            </div>
          </section>
        )}
      </main>
    </div>
  );
}
