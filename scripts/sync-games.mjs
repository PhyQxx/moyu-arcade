#!/usr/bin/env node
/**
 * 同步上游开源小游戏元信息（零依赖，需 Node.js 18+）
 * 用法：
 *   node scripts/sync-games.mjs
 *   GITHUB_TOKEN=ghp_xxx node scripts/sync-games.mjs   # 避免匿名限流
 */

import fs from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');
const SOURCES_PATH = path.join(__dirname, 'sources.json');
const OUTPUT_PATH = path.join(ROOT, 'frontend', 'app', 'data', 'games.json');

const token = process.env.GITHUB_TOKEN?.trim();

async function fetchRepoMeta(repo) {
  const headers = {
    Accept: 'application/vnd.github+json',
    'User-Agent': 'moyu-arcade-sync'
  };
  if (token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(`https://api.github.com/repos/${repo}`, { headers });
  if (!res.ok) {
    throw new Error(`HTTP ${res.status} ${res.statusText}`);
  }
  const data = await res.json();
  return {
    author: data.owner?.login || '',
    license: data.license?.spdx_id && data.license.spdx_id !== 'NOASSERTION' ? data.license.spdx_id : '待确认',
    repoStars: data.stargazers_count ?? 0,
    repoUpdatedAt: data.pushed_at || data.updated_at || null,
    upstreamDescription: data.description || ''
  };
}

async function main() {
  const raw = await fs.readFile(SOURCES_PATH, 'utf8');
  const sources = JSON.parse(raw);

  // 校验 slug 唯一性与格式
  const seen = new Set();
  for (const item of sources) {
    if (!/^[a-z0-9-]+$/.test(item.slug)) {
      throw new Error(`非法 slug: ${item.slug}（仅允许小写字母、数字和短横线）`);
    }
    if (seen.has(item.slug)) {
      throw new Error(`重复 slug: ${item.slug}`);
    }
    seen.add(item.slug);
  }

  const results = [];
  for (const item of sources) {
    let meta = {
      author: item.authorOverride || item.repo?.split('/')[0] || '',
      license: item.licenseOverride || '待确认',
      repoStars: 0,
      repoUpdatedAt: null
    };

    try {
      const fetched = item.repo ? await fetchRepoMeta(item.repo) : meta;
      meta = {
        ...fetched,
        license: item.licenseOverride || fetched.license
      };
      console.log(`[OK] ${item.slug} <- ${item.repo} (${meta.license}, ★${meta.repoStars})`);
    } catch (err) {
      console.warn(`[WARN] ${item.slug} 拉取失败，保留本地配置: ${err.message}`);
    }

    // 人工字段优先级高于自动拉取字段
    results.push({
      slug: item.slug,
      name: item.name,
      category: item.category,
      tags: item.tags || [],
      description: item.description || meta.upstreamDescription || '',
      entryUrl: `/play/${item.slug}/index.html`,
      coverUrl: item.coverUrl || null,
      orientation: item.orientation || 'any',
      mobileReady: item.mobileReady ?? true,
      playersMode: item.playersMode || '单人',
      author: item.authorOverride || meta.author,
      sourceUrl: item.sourceUrl || `https://github.com/${item.repo}`,
      license: meta.license,
      licenseStatus: item.licenseStatus || 'pending',
      status: item.status || (item.licenseStatus === 'pending' ? 'draft' : 'published'),
      repoStars: meta.repoStars,
      repoUpdatedAt: meta.repoUpdatedAt,
      sortOrder: item.sortOrder ?? 100
    });
  }

  results.sort((a, b) => a.sortOrder - b.sortOrder);

  await fs.mkdir(path.dirname(OUTPUT_PATH), { recursive: true });
  await fs.writeFile(OUTPUT_PATH, JSON.stringify(results, null, 2) + '\n', 'utf8');
  console.log(`\n已写入 ${results.length} 款游戏元信息 -> ${path.relative(ROOT, OUTPUT_PATH)}`);
}

main().catch(err => {
  console.error('[ERROR]', err.message);
  process.exit(1);
});
